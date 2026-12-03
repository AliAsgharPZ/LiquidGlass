import { execFileSync } from 'node:child_process';
import { existsSync, mkdirSync } from 'node:fs';

if (existsSync('upstream/ports/npm/vendor/skia/painter.mjs')) {
  console.log('Upstream liquidglass source is already prepared.');
  process.exit(0);
}
mkdirSync('upstream', { recursive: true });
execFileSync('git', ['clone', '--depth', '1', 'https://github.com/shayann07/liquidglass.git', 'upstream'], { stdio: 'inherit' });
execFileSync('npm', ['--prefix', 'upstream/ports/npm', 'run', 'vendor'], { stdio: 'inherit' });
console.log('Upstream CanvasKit adapter and production Skia sources are ready.');
