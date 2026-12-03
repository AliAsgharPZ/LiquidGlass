import '@shayxo.dev/liquidglass';
import { configureCanvasKit } from '@shayxo.dev/liquidglass';
import CanvasKitInit from 'canvaskit-wasm';
import wasmUrl from 'canvaskit-wasm/bin/canvaskit.wasm?url';
import './style.css';

configureCanvasKit({
  init: CanvasKitInit,
  locateFile: () => wasmUrl,
});

const backdrop = document.querySelector('#backdrop');
const ctx = backdrop.getContext('2d', { alpha: false });
const glassElements = [...document.querySelectorAll('liquid-glass')];
const status = document.querySelector('#render-status');
const statusDot = document.querySelector('#status-indicator');

function paintBackdrop() {
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const width = window.innerWidth;
  const height = window.innerHeight;
  backdrop.width = Math.round(width * dpr);
  backdrop.height = Math.round(height * dpr);
  backdrop.style.width = width + 'px';
  backdrop.style.height = height + 'px';
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

  const base = ctx.createLinearGradient(0, 0, width, height);
  base.addColorStop(0, '#111827');
  base.addColorStop(.48, '#24243b');
  base.addColorStop(1, '#10131d');
  ctx.fillStyle = base;
  ctx.fillRect(0, 0, width, height);

  const glow = (x, y, radius, color) => {
    const g = ctx.createRadialGradient(x, y, 0, x, y, radius);
    g.addColorStop(0, color);
    g.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = g;
    ctx.fillRect(x - radius, y - radius, radius * 2, radius * 2);
  };
  glow(width * .73, height * .29, Math.min(width, height) * .55, 'rgba(93,119,255,.62)');
  glow(width * .18, height * .66, Math.min(width, height) * .46, 'rgba(198,88,174,.48)');
  glow(width * .82, height * .84, Math.min(width, height) * .36, 'rgba(49,193,194,.28)');

  ctx.save();
  ctx.translate(width * .69, height * .35);
  ctx.rotate(-.43);
  const stripe = ctx.createLinearGradient(-width, 0, width, 0);
  stripe.addColorStop(0, 'rgba(255,255,255,0)');
  stripe.addColorStop(.48, 'rgba(255,255,255,.09)');
  stripe.addColorStop(.52, 'rgba(255,255,255,.015)');
  stripe.addColorStop(1, 'rgba(255,255,255,0)');
  ctx.fillStyle = stripe;
  ctx.fillRect(-width, -height * .08, width * 2, height * .16);
  ctx.restore();

  // Fine, deterministic linework gives the refraction something legible to bend.
  ctx.save();
  ctx.globalAlpha = .15;
  ctx.lineWidth = 1;
  for (let i = 0; i < 18; i++) {
    const x = (i / 18) * width;
    ctx.strokeStyle = i % 3 === 0 ? '#d9d9ff' : '#8794d4';
    ctx.beginPath();
    ctx.moveTo(x, 0);
    ctx.bezierCurveTo(x + width * .12, height * .28, x - width * .12, height * .68, x + width * .05, height);
    ctx.stroke();
  }
  ctx.restore();
}

function attachSource() {
  for (const element of glassElements) element.source = backdrop;
}

function reportState() {
  const states = glassElements.map(element => element.renderState);
  const ready = states.some(state => state.engine === 'canvas' && state.optics === 'shader');
  const failed = states.some(state => state.reason === 'canvas-unavailable');
  if (ready) {
    status.textContent = 'PRODUCTION SHADER ACTIVE';
    statusDot.classList.add('ready');
  } else if (failed) {
    status.textContent = 'SHADER UNAVAILABLE — CHECK CONSOLE';
    statusDot.classList.remove('ready');
  } else {
    status.textContent = 'INITIALIZING CANVASKIT';
    statusDot.classList.remove('ready');
  }
  
}

paintBackdrop();
attachSource();
window.addEventListener('resize', () => {
  paintBackdrop();
  for (const element of glassElements) element.refresh();
});
document.querySelector('#explore').addEventListener('click', () => {
  document.querySelector('#primary-glass').scrollIntoView({ behavior: 'smooth', block: 'center' });
});


const stateTimer = window.setInterval(() => {
  const active = glassElements.some(element => element.renderState.engine === 'canvas' && element.renderState.optics === 'shader');
  const failed = glassElements.every(element => element.renderState.reason === 'canvas-unavailable');
  if (active || failed) window.clearInterval(stateTimer);
  reportState();
}, 300);
