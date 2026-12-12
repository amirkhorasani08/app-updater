// App Updater helper: reads a Google Play listing and returns {v, u} (version, last update unix seconds)
function bracket(s, i) {
  while (i < s.length && s[i] !== '[') i++;
  let d = 0, st = false;
  for (let j = i; j < s.length; j++) {
    const c = s[j];
    if (st) { if (c === '\\') j++; else if (c === '"') st = false; continue; }
    if (c === '"') st = true;
    else if (c === '[') d++;
    else if (c === ']') { d--; if (d === 0) return s.slice(i, j + 1); }
  }
  return null;
}
export default {
  async fetch(req, env, ctx) {
    const url = new URL(req.url);
    const id = url.searchParams.get('id') || '';
    const h = { 'content-type': 'application/json', 'access-control-allow-origin': '*' };
    if (!/^[A-Za-z0-9_.]{3,200}$/.test(id)) return new Response('{"e":"bad id"}', { status: 400, headers: h });
    const cache = caches.default;
    const key = new Request('https://cache.local/play/' + id);
    let hit = await cache.match(key);
    if (hit) return hit;
    const r = await fetch('https://play.google.com/store/apps/details?id=' + id + '&hl=en&gl=US', {
      headers: { 'user-agent': 'Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124 Mobile Safari/537.36', 'accept-language': 'en-US,en;q=0.8' } });
    let out = { s: r.status };
    if (r.status === 200) {
      const t = await r.text();
      const k = t.indexOf("key: 'ds:5'");
      if (k >= 0) {
        try {
          const d = JSON.parse(bracket(t, t.indexOf('data:', k) + 5));
          const info = d[1][2];
          try { out.v = info[140][0][0][0]; } catch (e) {}
          try { out.u = info[145][0][1][0]; } catch (e) {}
        } catch (e) { out.e = 'parse'; }
      } else out.e = 'nods5';
    }
    const resp = new Response(JSON.stringify(out), { headers: { ...h, 'cache-control': 'public, max-age=3600' } });
    if (r.status === 200 || r.status === 404) ctx.waitUntil(cache.put(key, resp.clone()));
    return resp;
  }
};
