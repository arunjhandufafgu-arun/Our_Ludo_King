import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT_APP || 3000);
const HOST = '0.0.0.0';
const DRAWABLE_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'drawable');
const DRAWABLE_NODPI_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'drawable-nodpi');
const MIPMAP_DIR = path.join(__dirname, 'app', 'src', 'main', 'res', 'mipmap-xxxhdpi');

const ALLOWED_ASSETS = new Map([
  ['icon.png', path.join(MIPMAP_DIR, 'ic_launcher_round.png')],
  ['redpiece.png', path.join(DRAWABLE_DIR, 'redpiece.png')],
  ['greenpiece.png', path.join(DRAWABLE_DIR, 'greenpiece.png')],
  ['bluepiece.png', path.join(DRAWABLE_DIR, 'bluepiece.png')],
  ['yellowpiece.png', path.join(DRAWABLE_NODPI_DIR, 'yellowpiece.png')],
  ['outercircle.png', path.join(DRAWABLE_DIR, 'outercircle.png')],
  ['dice1.png', path.join(DRAWABLE_DIR, 'dice1.png')],
  ['dice2.png', path.join(DRAWABLE_DIR, 'dice2.png')],
  ['dice3.png', path.join(DRAWABLE_DIR, 'dice3.png')],
  ['dice4.png', path.join(DRAWABLE_DIR, 'dice4.png')],
  ['dice5.png', path.join(DRAWABLE_DIR, 'dice5.png')],
  ['dice6.png', path.join(DRAWABLE_DIR, 'dice6.png')],
  ['dice_pad_left.png', path.join(DRAWABLE_NODPI_DIR, 'dice_pad_left.png')],
  ['dice_pad_right.png', path.join(DRAWABLE_NODPI_DIR, 'dice_pad_right.png')],
  ['arrow_dice_hint_right.png', path.join(DRAWABLE_DIR, 'arrow_dice_hint_right.png')],
  ['ingamemenubtn.png', path.join(DRAWABLE_NODPI_DIR, 'ingamemenubtn.png')],
]);

function getApkInfo() {
  const candidates = [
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
    ? `<a class="btn-primary" href="/download/app-debug.apk" download="LudoKing-debug.apk">Download Android APK (${apk.sizeMb} MB)</a>`
    : `<span class="btn-disabled">APK Not Built Yet</span>`;

  return `<!doctype html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Ludo King — Android App Preview</title>
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      min-height: 100vh;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      color: #f8fafc;
      background:
        radial-gradient(circle at 20% 15%, rgba(29, 114, 214, 0.45), transparent 45%),
        radial-gradient(circle at 80% 85%, rgba(11, 59, 134, 0.55), transparent 50%),
        linear-gradient(160deg, #0a2a66 0%, #071b45 55%, #05112c 100%);
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 20px 14px;
      gap: 18px;
    }
    .shell {
      width: 100%;
      max-width: 440px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 14px;
    }
    .header {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      background: rgba(8, 28, 72, 0.78);
      border: 1px solid rgba(250, 204, 21, 0.35);
      border-radius: 16px;
      padding: 12px 14px;
      box-shadow: 0 12px 32px rgba(0, 0, 0, 0.35);
    }
    .brand {
      display: flex;
      align-items: center;
      gap: 12px;
    }
    .brand img {
      width: 46px;
      height: 46px;
      border-radius: 12px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.4);
    }
    .brand h1 {
      font-size: 18px;
      font-weight: 800;
      letter-spacing: 0.2px;
      color: #ffe066;
    }
    .brand p {
      font-size: 12px;
      color: #cbd5e1;
      margin-top: 2px;
    }
    .btn-primary {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: 100%;
      padding: 13px 18px;
      border-radius: 14px;
      background: linear-gradient(180deg, #ffd84d 0%, #f59e0b 100%);
      color: #1e1b05;
      font-weight: 800;
      font-size: 15px;
      text-decoration: none;
      box-shadow: 0 6px 20px rgba(245, 158, 11, 0.38), inset 0 1px 0 rgba(255,255,255,0.6);
      transition: transform 0.14s ease, filter 0.14s ease;
    }
    .btn-primary:hover { filter: brightness(1.06); transform: translateY(-1px); }
    .btn-primary:active { transform: translateY(1px); }
    .btn-disabled {
      display: inline-flex;
      justify-content: center;
      width: 100%;
      padding: 12px;
      border-radius: 12px;
      background: rgba(148, 163, 184, 0.2);
      color: #94a3b8;
      font-weight: 600;
    }
    .stage {
      width: 100%;
      background: rgba(6, 20, 56, 0.72);
      border: 1px solid rgba(148, 197, 255, 0.22);
      border-radius: 20px;
      padding: 14px;
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 10px;
      box-shadow: 0 20px 44px rgba(0, 0, 0, 0.45);
    }
    .pad-row {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 4px;
    }
    .dice-pad {
      position: relative;
      width: 112px;
      height: 50px;
      display: flex;
      align-items: center;
      justify-content: center;
      cursor: pointer;
      user-select: none;
    }
    .dice-pad img.pad-bg {
      position: absolute;
      inset: 0;
      width: 100%;
      height: 100%;
      object-fit: contain;
    }
    .dice-pad img.pad-token {
      position: absolute;
      width: 22px;
      height: 28px;
      object-fit: contain;
      z-index: 2;
    }
    .dice-pad.left img.pad-token { left: 10px; }
    .dice-pad.right img.pad-token { right: 10px; }
    .dice-pad img.pad-dice {
      position: relative;
      width: 34px;
      height: 34px;
      object-fit: contain;
      z-index: 3;
      transition: transform 0.18s ease;
    }
    .dice-pad.left img.pad-dice { margin-left: 24px; }
    .dice-pad.right img.pad-dice { margin-right: 24px; }
    .dice-pad.rolling img.pad-dice {
      animation: diceRoll 0.28s linear infinite;
    }
    @keyframes diceRoll {
      0% { transform: rotate(0deg) scale(1.06); }
      50% { transform: rotate(180deg) scale(0.92); }
      100% { transform: rotate(360deg) scale(1.06); }
    }
    .arrow-hint {
      width: 30px;
      height: 24px;
      object-fit: contain;
      transform: scaleX(-1);
      animation: nudge 0.9s ease-in-out infinite;
    }
    @keyframes nudge {
      0%, 100% { transform: scaleX(-1) translateX(0); }
      50% { transform: scaleX(-1) translateX(5px); }
    }
    .board {
      position: relative;
      width: 100%;
      aspect-ratio: 1 / 1;
      background: #ffffff;
      border: 3px solid #0d3274;
      border-radius: 6px;
      display: grid;
      grid-template-columns: repeat(15, 1fr);
      grid-template-rows: repeat(15, 1fr);
      overflow: hidden;
      box-shadow: 0 10px 26px rgba(0, 0, 0, 0.45);
    }
    .cell {
      border: 0.5px solid #cbd5e1;
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 11px;
    }
    .yard {
      position: relative;
      display: flex;
      align-items: center;
      justify-content: center;
      padding: 13%;
    }
    .yard-red { grid-column: 1 / 7; grid-row: 1 / 7; background: #e52026; }
    .yard-green { grid-column: 10 / 16; grid-row: 1 / 7; background: #009c41; }
    .yard-blue { grid-column: 1 / 7; grid-row: 10 / 16; background: #0b92e5; }
    .yard-yellow { grid-column: 10 / 16; grid-row: 10 / 16; background: #f9d108; }
    .yard-inner {
      width: 100%;
      height: 100%;
      background: #ffffff;
      border-radius: 4px;
      display: grid;
      grid-template-columns: 1fr 1fr;
      grid-template-rows: 1fr 1fr;
      place-items: center;
      padding: 10%;
      gap: 10%;
    }
    .home-slot {
      position: relative;
      width: 82%;
      height: 82%;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .home-slot.red { background: #e52026; box-shadow: inset 0 0 0 2px #b71c1c; }
    .home-slot.green { background: #009c41; box-shadow: inset 0 0 0 2px #00702e; }
    .home-slot.blue { background: #0b92e5; box-shadow: inset 0 0 0 2px #066ba8; }
    .home-slot.yellow { background: #f9d108; box-shadow: inset 0 0 0 2px #c7a000; }
    .center-home {
      grid-column: 7 / 10;
      grid-row: 7 / 10;
      background:
        conic-gradient(from -45deg, #009c41 0deg 90deg, #f9d108 90deg 180deg, #0b92e5 180deg 270deg, #e52026 270deg 360deg);
      border: 1px solid #334155;
    }
    .token-wrap {
      position: relative;
      width: 100%;
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    .token-ring-lower {
      position: absolute;
      width: 68%;
      height: 68%;
      border-radius: 50%;
      border: 3px solid #762d30;
      bottom: 8%;
      z-index: 1;
    }
    .token-ring-outer {
      position: absolute;
      width: 112%;
      height: 112%;
      bottom: -14%;
      z-index: 2;
      animation: spinRing 3.6s linear infinite;
      pointer-events: none;
    }
    @keyframes spinRing {
      from { transform: rotate(0deg); }
      to { transform: rotate(360deg); }
    }
    .token-pin {
      position: relative;
      width: 82%;
      height: 112%;
      object-fit: contain;
      transform: translateY(-20%);
      z-index: 3;
      filter: drop-shadow(0 3px 3px rgba(0, 0, 0, 0.35));
    }
    .bottom-bar {
      width: 100%;
      display: flex;
      align-items: center;
      justify-content: space-between;
      font-size: 12px;
      color: #cbd5e1;
      padding: 0 2px;
    }
    .bottom-bar img {
      width: 34px;
      height: 34px;
      object-fit: contain;
    }
    .hint-text {
      text-align: center;
      font-size: 12px;
      color: #93c5fd;
    }
  </style>
</head>
<body>
  <div class="shell">
    <div class="header">
      <div class="brand">
        <img src="/assets/icon.png" alt="Ludo King Icon" />
        <div>
          <h1>Ludo King (Android)</h1>
          <p>v8.0.0.278 &bull; Signed Debug APK Ready</p>
        </div>
      </div>
    </div>

    ${downloadBtn}

    <div class="stage">
      <div class="pad-row">
        <div class="dice-pad left" title="Player 2 (Red)">
          <img class="pad-bg" src="/assets/dice_pad_left.png" alt="" />
          <img class="pad-token" src="/assets/redpiece.png" alt="Red" />
          <img class="pad-dice" src="/assets/dice6.png" alt="Dice 6" />
        </div>
        <div class="dice-pad right" title="Player 3 (Green)">
          <img class="pad-bg" src="/assets/dice_pad_right.png" alt="" />
          <img class="pad-token" src="/assets/greenpiece.png" alt="Green" />
        </div>
      </div>

      <div class="board" id="board">
        <div class="yard yard-red"><div class="yard-inner" data-yard="red"></div></div>
        <div class="yard yard-green"><div class="yard-inner" data-yard="green"></div></div>
        <div class="yard yard-blue"><div class="yard-inner" data-yard="blue"></div></div>
        <div class="yard yard-yellow"><div class="yard-inner" data-yard="yellow"></div></div>
        <div class="center-home"></div>
      </div>

      <div class="pad-row">
        <div style="display:flex;align-items:center;gap:8px;">
          <div class="dice-pad left" id="player1Pad" title="Tap to roll dice">
            <img class="pad-bg" src="/assets/dice_pad_left.png" alt="" />
            <img class="pad-token" src="/assets/bluepiece.png" alt="Blue" />
            <img class="pad-dice" id="player1Dice" src="/assets/dice1.png" alt="Dice" />
          </div>
          <img class="arrow-hint" src="/assets/arrow_dice_hint_right.png" alt="Roll" />
        </div>
        <div class="dice-pad right" title="Player 4 (Yellow)">
          <img class="pad-bg" src="/assets/dice_pad_right.png" alt="" />
          <img class="pad-token" src="/assets/yellowpiece.png" alt="Yellow" />
        </div>
      </div>

      <div class="bottom-bar">
        <img src="/assets/ingamemenubtn.png" alt="Menu" />
        <span class="hint-text" id="rollStatus">Tap Blue's dice pad to preview HD dice &amp; rings</span>
      </div>
    </div>
  </div>

  <script>
    const board = document.getElementById('board');
    const coloredCells = {
      '2,7': '#e52026', '2,8': '#e52026', '3,8': '#e52026', '4,8': '#e52026', '5,8': '#e52026', '6,8': '#e52026',
      '9,2': '#009c41', '8,2': '#009c41', '8,3': '#009c41', '8,4': '#009c41', '8,5': '#009c41', '8,6': '#009c41',
      '14,9': '#f9d108', '14,8': '#f9d108', '13,8': '#f9d108', '12,8': '#f9d108', '11,8': '#f9d108', '10,8': '#f9d108',
      '7,14': '#0b92e5', '8,14': '#0b92e5', '8,13': '#0b92e5', '8,12': '#0b92e5', '8,11': '#0b92e5', '8,10': '#0b92e5',
    };
    const stars = new Set(['3,9', '7,3', '13,7', '9,13']);

    for (let r = 1; r <= 15; r++) {
      for (let c = 1; c <= 15; c++) {
        const inRed = c <= 6 && r <= 6;
        const inGreen = c >= 10 && r <= 6;
        const inBlue = c <= 6 && r >= 10;
        const inYellow = c >= 10 && r >= 10;
        const inCenter = c >= 7 && c <= 9 && r >= 7 && r <= 9;
        if (inRed || inGreen || inBlue || inYellow || inCenter) continue;

        const cell = document.createElement('div');
        cell.className = 'cell';
        cell.style.gridColumn = String(c);
        cell.style.gridRow = String(r);
        const key = c + ',' + r;
        if (coloredCells[key]) cell.style.background = coloredCells[key];
        if (stars.has(key)) {
          cell.textContent = '★';
          cell.style.color = '#64748b';
        }
        board.appendChild(cell);
      }
    }

    const pieces = { red: '/assets/redpiece.png', green: '/assets/greenpiece.png', blue: '/assets/bluepiece.png', yellow: '/assets/yellowpiece.png' };
    document.querySelectorAll('[data-yard]').forEach((yard) => {
      const color = yard.getAttribute('data-yard');
      for (let i = 0; i < 4; i++) {
        const slot = document.createElement('div');
        slot.className = 'home-slot ' + color;
        const wrap = document.createElement('div');
        wrap.className = 'token-wrap';
        const lower = document.createElement('div');
        lower.className = 'token-ring-lower';
        wrap.appendChild(lower);
        if (color === 'red') {
          const outer = document.createElement('img');
          outer.className = 'token-ring-outer';
          outer.src = '/assets/outercircle.png';
          outer.alt = '';
          wrap.appendChild(outer);
        }
        const pin = document.createElement('img');
        pin.className = 'token-pin';
        pin.src = pieces[color];
        pin.alt = color + ' token';
        wrap.appendChild(pin);
        slot.appendChild(wrap);
        yard.appendChild(slot);
      }
    });

    const pad = document.getElementById('player1Pad');
    const diceImg = document.getElementById('player1Dice');
    const rollStatus = document.getElementById('rollStatus');
    let rolling = false;
    pad.addEventListener('click', () => {
      if (rolling) return;
      rolling = true;
      pad.classList.add('rolling');
      let ticks = 0;
      const timer = setInterval(() => {
        const face = Math.floor(Math.random() * 6) + 1;
        diceImg.src = '/assets/dice' + face + '.png';
        ticks++;
        if (ticks >= 8) {
          clearInterval(timer);
          pad.classList.remove('rolling');
          rolling = false;
          rollStatus.textContent = face === 6
            ? 'Rolled a 6! Token ready to unlock in APK'
            : 'Rolled ' + face + ' — tap again or download the Android APK';
        }
      }, 65);
    });
  </script>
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

  if (urlPath === '/download/app-debug.apk') {
    const apk = getApkInfo();
    if (!apk.exists || !apk.path) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('APK not found');
      return;
    }
    res.writeHead(200, {
      'Content-Type': 'application/vnd.android.package-archive',
      'Content-Length': apk.sizeBytes,
      'Content-Disposition': 'attachment; filename="LudoKing-debug.apk"',
      'Cache-Control': 'no-cache',
    });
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
  console.log(`Ludo King Android preview server listening on http://${HOST}:${PORT}`);
});
