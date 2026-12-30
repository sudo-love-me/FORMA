import test from 'node:test';
import assert from 'node:assert/strict';
import {
  MCP_ENDPOINT,
  MCP_PROTOCOL_VERSION,
  buildRequest,
  parseRpcResponse,
  postMcpRequest,
  runSyntheticPoc,
} from './youcom-mcp-poc.mjs';

function jsonResponse(payload, status = 200) {
  return new Response(JSON.stringify(payload), {
    status,
    headers: { 'content-type': 'application/json' },
  });
}

function searchTool() {
  return {
    name: 'you-search',
    inputSchema: { type: 'object', properties: { query: { type: 'string' } }, required: ['query'] },
    _meta: {
      'com.you.com/search': {
        description: 'Host-supplied search overrides include include_domains.',
        schema: { properties: { count: { type: 'integer' }, country: { type: 'string' } } },
      },
    },
  };
}

function extractTool() {
  return {
    name: 'you-extract',
    inputSchema: { type: 'object', properties: { url: { type: 'string' } }, required: ['url'] },
  };
}

test('request metadata and input validation', () => {
  const request = buildRequest(7, 'tools/list');
  assert.equal(request.jsonrpc, '2.0');
  assert.equal(request.params._meta['io.modelcontextprotocol/protocolVersion'], MCP_PROTOCOL_VERSION);
  assert.throws(() => buildRequest(0, 'tools/list'), /invalid_request_id/);
  assert.throws(() => buildRequest(1, 'initialize'), /unsupported_method/);
  assert.throws(() => buildRequest(1, 'tools/list', null), /invalid_request_params/);
});

test('JSON response is matched by request ID', () => {
  assert.deepEqual(
    parseRpcResponse('{"jsonrpc":"2.0","id":4,"result":{"tools":[]}}', 'application/json', 4),
    { tools: [] },
  );
  assert.throws(() => parseRpcResponse('{bad', 'application/json', 4), /invalid_json_response/);
  assert.throws(() => parseRpcResponse('{"jsonrpc":"2.0","id":5,"result":{}}', 'application/json', 4), /matching_rpc_response_missing/);
});

test('SSE parser ignores notifications and selects the matching response', () => {
  const body = [
    'event: message',
    'data: {"jsonrpc":"2.0","method":"notifications/progress","params":{"progress":1}}',
    '',
    'event: message',
    'data: {"jsonrpc":"2.0","id":9,"result":{"ok":true}}',
    '',
  ].join('\n');
  assert.deepEqual(parseRpcResponse(body, 'text/event-stream', 9), { ok: true });
});

test('remote JSON-RPC errors and unsupported content types fail closed', () => {
  assert.throws(
    () => parseRpcResponse('{"jsonrpc":"2.0","id":2,"error":{"code":-32601,"message":"private detail"}}', 'application/json', 2),
    /remote_rpc_error_-32601/,
  );
  assert.throws(() => parseRpcResponse('body', 'text/plain', 2), /unsupported_content_type/);
});

test('request pins host, protocol headers, no credentials, no cache and no redirects', async () => {
  let observed;
  const fetchImpl = async (url, options) => {
    observed = { url: String(url), options };
    return jsonResponse({ jsonrpc: '2.0', id: 1, result: { tools: [] } });
  };
  await postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' });
  assert.equal(observed.url, MCP_ENDPOINT);
  assert.equal(observed.options.method, 'POST');
  assert.equal(observed.options.redirect, 'error');
  assert.equal(observed.options.credentials, 'omit');
  assert.equal(observed.options.cache, 'no-store');
  assert.equal(observed.options.headers['MCP-Protocol-Version'], MCP_PROTOCOL_VERSION);
  assert.equal(observed.options.headers['Mcp-Method'], 'tools/list');
  await assert.rejects(
    postMcpRequest({ fetchImpl, id: 1, method: 'tools/list', endpoint: 'http://127.0.0.1/mcp' }),
    /endpoint_not_allowlisted/,
  );
});

test('live-call contract uses provider metadata for exact-domain filtering and URL-only extraction', async () => {
  const calls = [];
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    calls.push(request);
    if (request.method === 'tools/call') {
      assert.equal(options.headers['Mcp-Name'], request.params.name);
      assert.equal(Object.hasOwn(options.headers, 'Authorization'), false);
    }
    if (request.method === 'tools/list') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { tools: [searchTool(), extractTool()] } });
    }
    if (request.params.name === 'you-search') {
      return jsonResponse({
        jsonrpc: '2.0',
        id: request.id,
        result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/news/', title: 'Synthetic fixture' }] } } },
      });
    }
    assert.equal(request.params.name, 'you-extract');
    assert.deepEqual(request.params.arguments, { url: 'https://pco.gov.ph/news/' });
    return jsonResponse({
      jsonrpc: '2.0',
      id: request.id,
      result: { structuredContent: { contents: { full_page: { markdown: 'President Ferdinand R. Marcos Jr. is the current President of the Philippines.' } } } },
    });
  };

  const summary = await runSyntheticPoc(fetchImpl);
  assert.equal(summary.extractionSucceeded, true);
  assert.equal(summary.officeholderEvidenceMatched, true);
  assert.equal(summary.officialSourceDomain, 'pco.gov.ph');
  assert.equal(summary.extractedCharacters, 'President Ferdinand R. Marcos Jr. is the current President of the Philippines.'.length);
  assert.equal(calls.length, 3);
  assert.deepEqual(calls[1].params.arguments, {
    query: 'site:pco.gov.ph Who is the current President of the Philippines? Identify the current office holder and provide the official source publication or update date.',
  });
  assert.deepEqual(calls[1].params._meta['com.you.com/search'], {
    count: 5,
    country: 'PH',
    language: 'EN',
    safesearch: 'strict',
    include_domains: ['pco.gov.ph'],
  });
});

test('non-PCO, insecure and lookalike URLs are rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { tools: [searchTool(), extractTool()] } });
    }
    return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [
      { url: 'http://127.0.0.1/private' },
      { url: 'https://gov.ph.attacker.example/path' },
      { url: 'https://tokyope.dfa.gov.ph/news/' },
      { url: 'https://example.com/not-official' },
    ] } } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /official_pco_source_not_found/);
});

test('empty extraction is rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { tools: [searchTool(), extractTool()] } });
    }
    if (request.params.name === 'you-search') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/' }] } } } });
    }
    return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { contents: { full_page: { markdown: '' } } } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /extraction_content_missing_or_oversized/);
});

test('search domain filtering is mandatory and fails closed when unavailable', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { tools: [
        { name: 'you-search', inputSchema: { type: 'object', properties: { query: { type: 'string' } }, required: ['query'] } },
        extractTool(),
      ] } });
    }
    throw new Error('Search must not run without provider domain filtering.');
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /search_domain_override_unavailable/);
});

test('extracted page without the expected current officeholder evidence is rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { tools: [searchTool(), extractTool()] } });
    }
    if (request.params.name === 'you-search') {
      return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/' }] } } } });
    }
    return jsonResponse({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { contents: { full_page: { markdown: 'An unrelated government notice.' } } } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /extracted_source_does_not_support_current_officeholder/);
});

test('oversized response is rejected before JSON parsing', async () => {
  const fetchImpl = async () => new Response('x'.repeat(512 * 1024 + 1), {
    headers: { 'content-type': 'application/json' },
  });
  await assert.rejects(postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' }), /response_too_large/);
});

test('network failures return a safe error without exposing transport details', async () => {
  const fetchImpl = async () => { throw new Error('synthetic internal transport detail'); };
  await assert.rejects(postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' }), (error) => {
    assert.equal(error.code, 'network_request_failed');
    assert.equal(error.message.includes('synthetic internal transport detail'), false);
    return true;
  });
});
