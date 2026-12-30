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

function response(value, status = 200) {
  return new Response(JSON.stringify(value), { status, headers: { 'content-type': 'application/json' } });
}
function tools() {
  return [
    { name: 'you-search', inputSchema: { type: 'object', properties: { query: { type: 'string' } }, required: ['query'] } },
    { name: 'you-extract', inputSchema: { type: 'object', properties: { url: { type: 'string' } }, required: ['url'] } },
  ];
}

test('buildRequest validates IDs and preserves provider metadata beside MCP metadata', () => {
  assert.throws(() => buildRequest(0, 'tools/list'), /invalid_request_id/);
  assert.throws(() => buildRequest(1, 'initialize'), /unsupported_method/);
  assert.throws(() => buildRequest(1, 'tools/list', null), /invalid_request_params/);
  const request = buildRequest(2, 'tools/call', {
    name: 'you-search',
    arguments: { query: 'synthetic' },
    _meta: { 'com.you.com/search': { count: 5 } },
  });
  assert.equal(request.params._meta['io.modelcontextprotocol/protocolVersion'], MCP_PROTOCOL_VERSION);
  assert.deepEqual(request.params._meta['com.you.com/search'], { count: 5 });
});

test('JSON-RPC response is parsed only when its ID matches', () => {
  assert.deepEqual(parseRpcResponse('{"jsonrpc":"2.0","id":4,"result":{"ok":true}}', 'application/json', 4), { ok: true });
  assert.throws(() => parseRpcResponse('{bad', 'application/json', 4), /invalid_json_response/);
  assert.throws(() => parseRpcResponse('{"jsonrpc":"2.0","id":5,"result":{}}', 'application/json', 4), /matching_rpc_response_missing/);
});

test('SSE notifications are ignored until the matching response arrives', () => {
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

test('remote errors and unsupported response types fail closed', () => {
  assert.throws(() => parseRpcResponse('{"jsonrpc":"2.0","id":2,"error":{"code":-32601,"message":"hidden"}}', 'application/json', 2), /remote_rpc_error_-32601/);
  assert.throws(() => parseRpcResponse('body', 'text/plain', 2), /unsupported_content_type/);
});

test('MCP requests pin the endpoint and omit credentials, redirects and cache', async () => {
  let observed;
  const fetchImpl = async (url, options) => {
    observed = { url: String(url), options };
    return response({ jsonrpc: '2.0', id: 1, result: { tools: [] } });
  };
  await postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' });
  assert.equal(observed.url, MCP_ENDPOINT);
  assert.equal(observed.options.redirect, 'error');
  assert.equal(observed.options.credentials, 'omit');
  assert.equal(observed.options.cache, 'no-store');
  assert.equal(observed.options.headers['MCP-Protocol-Version'], MCP_PROTOCOL_VERSION);
  assert.equal(observed.options.headers['Mcp-Method'], 'tools/list');
  await assert.rejects(postMcpRequest({ fetchImpl, id: 1, method: 'tools/list', endpoint: 'http://127.0.0.1/mcp' }), /endpoint_not_allowlisted/);
});

test('synthetic POC discovers tools, searches, extracts and validates officeholder evidence', async () => {
  const requests = [];
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    requests.push(request);
    if (request.method === 'tools/list') {
      return response({ jsonrpc: '2.0', id: request.id, result: { tools: tools() } });
    }
    if (request.params.name === 'you-search') {
      return response({
        jsonrpc: '2.0',
        id: request.id,
        result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/news/', title: 'Synthetic fixture' }] } } },
      });
    }
    assert.equal(request.params.name, 'you-extract');
    assert.deepEqual(request.params.arguments, { url: 'https://pco.gov.ph/news/' });
    return response({
      jsonrpc: '2.0',
      id: request.id,
      result: { structuredContent: { contents: [{ type: 'markdown', text: 'President Ferdinand R. Marcos Jr. is the current President of the Philippines.' }] } },
    });
  };
  const summary = await runSyntheticPoc(fetchImpl);
  assert.equal(requests.length, 3);
  assert.equal(summary.officialSourceDomain, 'tokyope.dfa.gov.ph');
  assert.equal(summary.officeholderEvidenceMatched, true);
  assert.equal(summary.extractionSucceeded, true);
  assert.equal(summary.extractedCharacters, 'President Ferdinand R. Marcos Jr. is the current President of the Philippines.'.length);
  assert.deepEqual(requests[1].params.arguments, {
    query: 'site:pco.gov.ph Who is the current President of the Philippines? Identify the current office holder and provide the official source publication or update date.',
  });
  assert.deepEqual(requests[1].params._meta['com.you.com/search'], {
    count: 5, country: 'PH', language: 'EN', safesearch: 'strict',
  });
});

test('non-PCO government, insecure and lookalike URLs are rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') return response({ jsonrpc: '2.0', id: request.id, result: { tools: tools() } });
    return response({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [
      { url: 'http://127.0.0.1/private' },
      { url: 'https://gov.ph.attacker.example/path' },
      { url: 'https://tokyope.dfa.gov.ph/news/' },
      { url: 'https://example.com/not-official' },
    ] } } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /authoritative_pco_source_not_found/);
});

test('empty extracted content is rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') return response({ jsonrpc: '2.0', id: request.id, result: { tools: tools() } });
    if (request.params.name === 'you-search') {
      return response({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/' }] } } } });
    }
    return response({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { contents: [] } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /extraction_content_missing_or_oversized/);
});

test('extracted page without expected current officeholder terms is rejected', async () => {
  const fetchImpl = async (_url, options) => {
    const request = JSON.parse(options.body);
    if (request.method === 'tools/list') return response({ jsonrpc: '2.0', id: request.id, result: { tools: tools() } });
    if (request.params.name === 'you-search') {
      return response({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { results: { web: [{ url: 'https://pco.gov.ph/' }] } } } });
    }
    return response({ jsonrpc: '2.0', id: request.id, result: { structuredContent: { contents: [{ text: 'An unrelated government notice.' }] } } });
  };
  await assert.rejects(runSyntheticPoc(fetchImpl), /extracted_source_does_not_support_current_officeholder/);
});

test('oversized responses are rejected before parsing', async () => {
  const fetchImpl = async () => new Response('x'.repeat(512 * 1024 + 1), { headers: { 'content-type': 'application/json' } });
  await assert.rejects(postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' }), /response_too_large/);
});

test('network errors are mapped to a safe code without exposing transport details', async () => {
  const fetchImpl = async () => { throw new Error('synthetic private transport detail'); };
  await assert.rejects(postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' }), (error) => {
    assert.equal(error.code, 'network_request_failed');
    assert.equal(error.message.includes('synthetic private transport detail'), false);
    return true;
  });
});
