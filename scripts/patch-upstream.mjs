import {readFile, writeFile} from 'node:fs/promises';

const materialPath = 'upstream/ports/skia/material.mjs';
const shaderPath = 'upstream/ports/skia/shaders.mjs';

let material = await readFile(materialPath, 'utf8');
const oldBlur = 'uBlur:LAB_DETAIL_REACH*density,uDetailCross:1,';
const newBlur = 'uBlur:2.4*density,uDetailCross:1,';
if (material.includes(oldBlur)) {
  material = material.replace(oldBlur, newBlur);
} else if (!material.includes(newBlur)) {
  throw new Error('LiquidGlass patch: expected material blur setting was not found.');
}
const oldBand = 'uRadii:r,uRefractBand:.6*Math.max(...r),uRefractDepth:14*density,';
const newBand = 'uRadii:r,uRefractBand:.6*limit,uRefractDepth:14*density,';
if (material.includes(oldBand)) {
  material = material.replace(oldBand, newBand);
} else if (!material.includes(newBand)) {
  throw new Error('LiquidGlass patch: expected refraction band setting was not found.');
}
await writeFile(materialPath, material);

let shaders = await readFile(shaderPath, 'utf8');
const oldRest = 'float restW = (uBodyKind < 0.5 && uShapeKind < 0.5) ? restCorner(corner, halfSize, uRadii) : corner;';
const newRest = 'float restW = (uBodyKind < 0.5 && uShapeKind < 0.5) ? 1.0 : corner;';
if (shaders.includes(oldRest)) {
  shaders = shaders.replace(oldRest, newRest);
} else if (!shaders.includes(newRest)) {
  throw new Error('LiquidGlass patch: expected resting refraction mask was not found.');
}
await writeFile(shaderPath, shaders);
console.log('LiquidGlass material patch applied: soft interior scatter + full-perimeter refraction.');
