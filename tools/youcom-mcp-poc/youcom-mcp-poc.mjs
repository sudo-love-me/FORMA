import { pathToFileURL } from 'node:url';

export const MCP_ENDPOINT = 'https://api.you.com/mcp/free';
export const MCP_PROTOCOL_VERSION = '2026-07-28';
export const SYNTHETIC_QUERY = 'site:gov.ph Who is the current President of the Philippines? Identify the current office holder and provide the official source publication or update date.';

const CLIENT_INFO = Object.freeze({ name: 'forma-synthetic-poc', version: '0.1.0' });
const MAX_RESPONSE_BYTES = 512 * 1024;
const REQUEST_TIMEOUT_MS = 15_000;
const MAX_SEARCH_RESULTS = 5;
const EXPECTED_OFFICEHOLDER_TERMS = ['president', 'ferdinand', 'marcos'];
const EXCLUDED_METADATA_KEYS = new Set(['type', 'url', 'title', 'source', 'id', 'domain', 'date', 'published_at', 'updated_at', 'metadata', 'query', 'score', 'rank', 'favicon', 'image', 'thumbnail', 'author', 'language', 'country', 'content_type', 'mime_type', 'status', 'name', 'description', 'summary']);

export class McpPocError extends Error {
  constructor(code) {
    super(code);
    this.name = 'McpPocError';
    this.code = code;
  }
}

export function buildRequest(id, method, params = {}) {
  if (!Number.isSafeInteger(id) || id < 1) throw new McpPocError('invalid_request_id');
  if (!['tools/list', 'tools/call'].includes(method)) throw new McpPocError('unsupported_method');
  if (!params || typeof params !== 'object' || Array.isArray(params)) throw new McpPocError('invalid_request_params');
  const suppliedMeta = params._meta && typeof params._meta === 'object' && !Array.isArray(params._meta)
    ? params._meta
    : {};
  return {
    jsonrpc: '2.0',
    id,
    method,
    params: {
      ...params,
      _meta: {
        ...suppliedMeta,
        'io.modelcontextprotocol/protocolVersion': MCP_PROTOCOL_VERSION,
        'io.modelcontextprotocol/clientInfo': CLIENT_INFO,
        'io.modelcontextprotocol/clientCapabilities': {},
      },
    },
  };
}

async function readBodyBounded(response) {
  if (!response.body) return '';
  const reader = response.body.getReader();
  const chunks = [];
  let total = 0;
  try {
    while (true) {
      const { done, value } = await reader.read();
      if (done) break;
      total += value.byteLength;
      if (total > MAX_RESPONSE_BYTES) {
        await reader.cancel().catch(() => {});
        throw new McpPocError('response_too_large');
      }
      chunks.push(value);
    }
  } catch (error) {
    if (error instanceof McpPocError) throw error;
    throw new McpPocError('response_read_failed');
  }
  const bytes = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    bytes.set(chunk, offset);
    offset += chunk.byteLength;
  }
  try {
    return new TextDecoder('utf-8', { fatal: true }).decode(bytes);
  } catch {
    throw new McpPocError('response_not_utf8');
  }
}

function parseSseMessages(body) {
  const messages = [];
  let data = [];
  for (const line of body.split(/\r?\n/)) {
    if (line === '') {
      if (data.length) messages.push(data.join('\n'));
      data = [];
    } else if (line.startsWith('data:')) {
      let value = line.slice(5);
      if (value.startsWith(' ')) value = value.slice(1);
      data.push(value);
    }
  }
  if (data.length) messages.push(data.join('\n'));
  return messages;
}

export function parseRpcResponse(body, contentType, expectedId) {
  if (typeof body !== 'string' || body.length === 0) throw new McpPocError('empty_response');
  if (!Number.isSafeInteger(expectedId)) throw new McpPocError('invalid_expected_id');
  let messages;
  if (contentType.includes('application/json')) {
    try {
      messages = [JSON.parse(body)];
    } catch {
      throw new McpPocError('invalid_json_response');
    }
  } else if (contentType.includes('text/event-stream')) {
    messages = parseSseMessages(body).map((data) => {
      try {
        return JSON.parse(data);
      } catch {
        throw new McpPocError('invalid_sse_json');
      }
    });
  } else {
    throw new McpPocError('unsupported_content_type');
  }
  const match = messages.find((item) => item && item.jsonrpc === '2.0' && item.id === expectedId);
  if (!match) throw new McpPocError('matching_rpc_response_missing');
  if (match.error) {
    const code = Number.isInteger(match.error.code) ? String(match.error.code) : 'unknown';
    throw new McpPocError('remote_rpc_error_' + code);
  }
  if (!Object.hasOwn(match, 'result') || !match.result || typeof match.result !== 'object' || Array.isArray(match.result)) {
    throw new McpPocError('invalid_rpc_result');
  }
  return match.result;
}

export async function postMcpRequest({
  fetchImpl = globalThis.fetch,
  id,
  method,
  params = {},
  toolName,
  endpoint = MCP_ENDPOINT,
}) {
  if (typeof fetchImpl !== 'function') throw new McpPocError('fetch_unavailable');
  if (endpoint !== MCP_ENDPOINT) throw new McpPocError('endpoint_not_allowlisted');
  if (method === 'tools/call' &&
      (typeof toolName !== 'string' || !/^[a-z][a-z0-9-]{0,63}$/.test(toolName) || params.name !== toolName)) {
    throw new McpPocError('invalid_tool_name');
  }
  const headers = {
    'Content-Type': 'application/json',
    Accept: 'application/json, text/event-stream',
    'MCP-Protocol-Version': MCP_PROTOCOL_VERSION,
    'Mcp-Method': method,
  };
  if (method === 'tools/call') headers['Mcp-Name'] = toolName;

  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), REQUEST_TIMEOUT_MS);
  try {
    const response = await fetchImpl(endpoint, {
      method: 'POST',
      headers,
      body: JSON.stringify(buildRequest(id, method, params)),
      redirect: 'error',
      credentials: 'omit',
      cache: 'no-store',
      signal: controller.signal,
    });
    if (!response || !response.ok) {
      throw new McpPocError('http_status_' + String(response?.status ?? 'unknown'));
    }
    const type = response.headers.get('content-type')?.toLowerCase() ?? '';
    return parseRpcResponse(await readBodyBounded(response), type, id);
  } catch (error) {
    if (controller.signal.aborted) throw new McpPocError('request_timeout');
    if (error instanceof McpPocError) throw error;
    throw new McpPocError('network_request_failed');
  } finally {
    clearTimeout(timeout);
  }
}

function requireTool(tools, name) {
  const tool = tools.find((candidate) => candidate && candidate.name === name);
  if (!tool || !tool.inputSchema || typeof tool.inputSchema !== 'object') {
    throw new McpPocError('required_tool_missing_' + name);
  }
  return tool;
}

function getOfficialGovPhUrl(results) {
  const officialUrls = [];
  for (const item of results) {
    if (typeof item?.url !== 'string') continue;
    let url;
    try {
      url = new URL(item.url);
    } catch {
      continue;
    }
    if (url.protocol !== 'https:' || url.username || url.password || url.port || url.search || url.hash) continue;
    const host = url.hostname.toLowerCase();
    if (host === 'pco.gov.ph') return url.href;
    if (host === 'gov.ph' || host.endsWith('.gov.ph')) officialUrls.push(url.href);
  }
  if (officialUrls.length > 0) return officialUrls[0];
  throw new McpPocError('official_gov_ph_source_not_found');
}

function collectTextValues(value, output, depth = 0, keyName = '') {
  if (depth > 8 || output.length >= 64) return;
  if (typeof value === 'string') {
    if (EXCLUDED_METADATA_KEYS.has(keyName.toLowerCase())) return;
    const candidate = value.trim();
    if (!candidate) return;
    if (candidate.startsWith('{') || candidate.startsWith('[')) {
      try {
        collectTextValues(JSON.parse(candidate), output, depth + 1, keyName);
        return;
      } catch {
        // Treat non-JSON text as extracted content.
      }
    }
    output.push(candidate);
    return;
  }
  if (Array.isArray(value)) {
    for (const item of value) collectTextValues(item, output, depth + 1, keyName);
    return;
  }
  if (value && typeof value === 'object') {
    for (const [key, child] of Object.entries(value)) {
      if (!EXCLUDED_METADATA_KEYS.has(key.toLowerCase())) collectTextValues(child, output, depth + 1, key);
    }
  }
}

function getExtractedText(extractResult) {
  const collected = [];
  const structured = extractResult?.structuredContent;
  if (structured && typeof structured === 'object') {
    collectTextValues(structured.contents ?? structured, collected);
  }
  const blocks = Array.isArray(extractResult?.content) ? extractResult.content : [];
  for (const block of blocks) {
    if (block?.type === 'text' && typeof block.text === 'string') {
      collectTextValues(block.text, collected);
    }
  }
  return collected.join('\\n').slice(0, MAX_RESPONSE_BYTES + 1);
}

export async function runSyntheticPoc(fetchImpl = globalThis.fetch) {
  const listed = await postMcpRequest({ fetchImpl, id: 1, method: 'tools/list' });
  const tools = Array.isArray(listed.tools) ? listed.tools : [];
  const searchTool = requireTool(tools, 'you-search');
  const extractTool = requireTool(tools, 'you-extract');
  if (searchTool.inputSchema.properties?.query?.type !== 'string' ||
      !Array.isArray(searchTool.inputSchema.required) || !searchTool.inputSchema.required.includes('query')) {
    throw new McpPocError('search_schema_unexpected');
  }

  const search = await postMcpRequest({
    fetchImpl,
    id: 2,
    method: 'tools/call',
    toolName: 'you-search',
    params: {
      name: 'you-search',
      arguments: { query: SYNTHETIC_QUERY },
      _meta: {
        'com.you.com/search': {
          count: MAX_SEARCH_RESULTS,
          country: 'PH',
          language: 'EN',
          safesearch: 'strict',
        },
      },
    },
  });
  const resultSet = search?.structuredContent?.results;
  const results = [
    ...(Array.isArray(resultSet?.web) ? resultSet.web : []),
    ...(Array.isArray(resultSet?.news) ? resultSet.news : []),
  ].slice(0, MAX_SEARCH_RESULTS);
  if (results.length === 0) throw new McpPocError('search_returned_no_web_or_news_results');
  const url = getOfficialGovPhUrl(results);

  if (extractTool.inputSchema.properties?.url?.type !== 'string' ||
      !Array.isArray(extractTool.inputSchema.required) || !extractTool.inputSchema.required.includes('url')) {
    throw new McpPocError('extract_schema_unexpected');
  }
  const extracted = await postMcpRequest({
    fetchImpl,
    id: 3,
    method: 'tools/call',
    toolName: 'you-extract',
    params: { name: 'you-extract', arguments: { url } },
  });
  const extractedText = getExtractedText(extracted);
  const extractedCharacters = extractedText.length;
  if (extractedCharacters <= 0 || extractedCharacters > MAX_RESPONSE_BYTES) {
    throw new McpPocError('extraction_content_missing_or_oversized');
  }
  const normalizedText = extractedText.toLowerCase();
  if (!EXPECTED_OFFICEHOLDER_TERMS.every((term) => normalizedText.includes(term))) {
    throw new McpPocError('extracted_source_does_not_support_current_officeholder');
  }

  // Never log or persist search results or extracted page content.
  return Object.freeze({
    discoveredTools: tools.length,
    searchResults: results.length,
    officialSourceDomain: new URL(url).hostname,
    extractedCharacters,
    officeholderEvidenceMatched: true,
    extractionSucceeded: true,
  });
}

async function main() {
  try {
    const result = await runSyntheticPoc();
    console.log('You.com MCP synthetic POC passed: ' + JSON.stringify(result));
  } catch (error) {
    const code = error instanceof McpPocError ? error.code : 'unexpected_failure';
    console.error('You.com MCP synthetic POC failed: ' + code);
    process.exitCode = 1;
  }
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  await main();
}
