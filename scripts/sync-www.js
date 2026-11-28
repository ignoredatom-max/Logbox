const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const WWW = path.join(ROOT, 'www');
const FILES = ['index.html', 'manifest.json', 'sw.js', 'icon-192.png', 'icon-512.png', 'logo.png'];

fs.mkdirSync(WWW, { recursive: true });
for (const file of FILES) {
  const src = path.join(ROOT, file);
  const dest = path.join(WWW, file);
  if (fs.existsSync(src)) {
    fs.copyFileSync(src, dest);
  }
}
console.log('Synced web assets to www/:', FILES.filter(f => fs.existsSync(path.join(WWW, f))).join(', '));
