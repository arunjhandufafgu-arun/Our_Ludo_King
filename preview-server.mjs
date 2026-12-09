import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT_APP || 3000);
const HOST = '0.0.0.0';
const MIPMAP_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'mipmap-xxxhdpi');

const ALLOWED_ASSETS = new Map([
  ['icon.png', path.join(MIPMAP_DIR, 'ic_launcher_round.png')],
]);

function getApkInfo() {
  const candidates = [
    path.join(__dirname, '.build-outputs', 'LudoKing-release.apk'),
    path.join(__dirname, 'app', 'build', 'outputs', 'apk', 'release', 'app-release.apk'),
    path.join(__dirname, '.build-outputs', 'app-debug.apk'),
    path.join(__dirname, 'app', 'build', 'outputs', 'apk', 'debug', 'app-debug.apk'),
  ];
  for (const candidate of candidates) {
    try {
      const stat = fs.statSync(candidate);
      if (stat.isFile() && stat.size > 0) {
        return {
          exists: true,
          path: candidate,
          sizeBytes: stat.size,
          sizeMb: (stat.size / (1024 * 1024)).toFixed(2),
          updatedAt: stat.mtime.toISOString(),
        };
      }
    } catch {
      // try next path
    }
  }
  return { exists: false, path: null, sizeBytes: 0, sizeMb: '0.00', updatedAt: null };
}

function renderHtml(apk) {
  const downloadBtn = apk.exists
    ? `<a class="btn-primary" href="/download/LudoKing.apk" download="LudoKing.apk">Download Android APK (${apk.sizeMb} MB)</a>`
    : `<span class="btn-disabled">APK Not Built Yet</span>`;

  const updatedLabel = apk.updatedAt
    ? `Updated ${apk.updatedAt.replace('T', ' ').slice(0, 19)} UTC`
    : 'Build pending';

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Ludo King — Android APK</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      min-height: 100vh;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      color: #f8fafc;
      background: linear-gradient(160deg, #0a2a66 0%, #071b45 55%, #05112c 100%);
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 24px 16px;
    }
    .card {
      width: 100%;
      max-width: 420px;
      background: rgba(8, 28, 72, 0.86);
      border: 1px solid rgba(250, 204, 21, 0.35);
      border-radius: 20px;
      padding: 28px 22px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 18px;
      text-align: center;
      box-shadow: 0 18px 42px rgba(0, 0, 0, 0.45);
    }
    .icon {
      width: 76px;
      height: 76px;
      border-radius: 18px;
      box-shadow: 0 8px 20px rgba(0, 0, 0, 0.42);
    }
    h1 {
      font-size: 22px;
      font-weight: 800;
      color: #ffe066;
      letter-spacing: 0.2px;
    }
    .meta {
      font-size: 13px;
      color: #cbd5e1;
      line-height: 1.5;
    }
    .btn-primary {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      padding: 14px 18px;
      border-radius: 14px;
      background: linear-gradient(180deg, #ffd84d 0%, #f59e0b 100%);
      color: #1e1b05;
      font-weight: 800;
      font-size: 15px;
      text-decoration: none;
      box-shadow: 0 6px 20px rgba(245, 158, 11, 0.38), inset 0 1px 0 rgba(255, 255, 255, 0.6);
      transition: transform 0.14s ease, filter 0.14s ease;
    }
    .btn-primary:hover { filter: brightness(1.06); transform: translateY(-1px); }
    .btn-primary:active { transform: translateY(1px); }
    .btn-disabled {
      display: inline-flex;
      justify-content: center;
      width: 100%;
      padding: 13px;
      border-radius: 12px;
      background: rgba(148, 163, 184, 0.2);
      color: #94a3b8;
      font-weight: 600;
    }
    .note {
      font-size: 12px;
      color: #93c5fd;
    }
  </style>
</head>
<body>
  <main class="card">
    <img class="icon" src="/assets/icon.png" alt="Ludo King Icon" />
    <div>
      <h1>Ludo King (Android)</h1>
      <p class="meta">Signed Release APK &bull; v8.0.0.281<br />${updatedLabel}</p>
    </div>
    ${downloadBtn}
    <p class="note">Signed non-debuggable release APK ready for direct Android installation.</p>
  </main>
</body>
</html>`;
}

const server = http.createServer((req, res) => {
  const urlPath = (req.url || '/').split('?')[0];

  if (urlPath === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8' });
    res.end(JSON.stringify({ status: 'ok', port: PORT }));
    return;
  }

  if (urlPath === '/download/LudoKing.apk' || urlPath === '/download/app-debug.apk') {
    const apk = getApkInfo();
    if (!apk.exists || !apk.path) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('APK not found');
      return;
    }
    const baseHeaders = {
      'Content-Type': 'application/vnd.android.package-archive',
      'Content-Disposition': 'attachment; filename="LudoKing.apk"',
      'Accept-Ranges': 'bytes',
      'Cache-Control': 'no-cache',
    };
    const range = req.headers.range;
    if (range) {
      const m = /^bytes=(\d*)-(\d*)$/.exec(range);
      if (m) {
        const start = m[1] ? Number(m[1]) : 0;
        const end = m[2] ? Math.min(Number(m[2]), apk.sizeBytes - 1) : apk.sizeBytes - 1;
        if (start <= end && start < apk.sizeBytes) {
          res.writeHead(206, {
            ...baseHeaders,
            'Content-Range': `bytes ${start}-${end}/${apk.sizeBytes}`,
            'Content-Length': end - start + 1,
          });
          if (req.method === 'HEAD') {
            res.end();
            return;
          }
          fs.createReadStream(apk.path, { start, end }).pipe(res);
          return;
        }
      }
    }
    res.writeHead(200, {
      ...baseHeaders,
      'Content-Length': apk.sizeBytes,
    });
    if (req.method === 'HEAD') {
      res.end();
      return;
    }
    fs.createReadStream(apk.path).pipe(res);
    return;
  }

  if (urlPath.startsWith('/assets/')) {
    const name = urlPath.slice('/assets/'.length);
    const filePath = ALLOWED_ASSETS.get(name);
    if (filePath && fs.existsSync(filePath)) {
      res.writeHead(200, {
        'Content-Type': 'image/png',
        'Cache-Control': 'no-cache',
      });
      fs.createReadStream(filePath).pipe(res);
      return;
    }
    res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
    res.end('Asset not found');
    return;
  }

  const html = renderHtml(getApkInfo());
  res.writeHead(200, {
    'Content-Type': 'text/html; charset=utf-8',
    'Cache-Control': 'no-cache, no-store, must-revalidate',
  });
  res.end(html);
});

server.listen(PORT, HOST, () => {
  console.log(`Ludo King Android APK server listening on http://${HOST}:${PORT}`);
});
