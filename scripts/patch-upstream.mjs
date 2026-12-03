import {readFile, writeFile} from 'node:fs/promises';

const materialPath = 'upstream/ports/skia/material.mjs';
const shaderPath = 'upstream/ports/skia/shaders.mjs';
const enginePath = 'upstream/ports/npm/engine.mjs';
const elementPath = 'upstream/ports/npm/element.mjs';
const canvasEnginePath = 'upstream/ports/npm/canvas-engine.mjs';

let material = await readFile(materialPath, 'utf8');
material = material.replace('dark=false,tintAmount=50,materialize=1,reducedTransparency=0,increasedContrast=0,tint=null,', 'dark=false,tintAmount=50,materialize=1,reducedTransparency=0,increasedContrast=0,tint=null,\n  liquidStrength=1,centerBlur=.08,edgeThickness=1,shine=1,variant=\'regular\',');
const oldBlur = 'uBlur:LAB_DETAIL_REACH*density,uDetailCross:1,';
const newBlur = 'uBlur:Math.max(0,centerBlur)*2.0*density,uDetailCross:1,';
if (material.includes(oldBlur)) {
  material = material.replace(oldBlur, newBlur);
} else if (!material.includes(newBlur)) {
  throw new Error('LiquidGlass patch: expected material blur setting was not found.');
}
material = material.replace('uSpecular:.25,uSpecularPow:6,', 'uSpecular:.25*shine,uSpecularPow:6,');
material = material.replace('  const chroma=chromaOf(values.uDetailLift??0);', "  if(dark){ values.uTint[3]*=.86; values.uLift*=.65; values.uDetailLift*=.55; values.uToneCurve*=.55; values.uFineShare=Math.max(values.uFineShare,.62); }\n  if(variant==='clear'){ values.uTint=[1,1,1,.035]; values.uLift=0; values.uDetailLift=0; values.uToneCurve=0; values.uFineShare=1; }\n  const chroma=chromaOf(values.uDetailLift??0);");
const oldBand = 'uRadii:r,uRefractBand:.6*Math.max(...r),uRefractDepth:14*density,';
const newBand = 'uRadii:r,uRefractBand:.6*limit*edgeThickness,uRefractDepth:14*density*liquidStrength,';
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

let engine = await readFile(enginePath, 'utf8');
const variantGate = "  if (variant !== 'regular') return html('canvas-variant');";
if (engine.includes(variantGate)) engine = engine.replace(variantGate, '');
else if (!engine.includes("if (canvasFailed) return html('canvas-unavailable');")) throw new Error('LiquidGlass patch: engine variant gate not found.');
await writeFile(enginePath, engine);

let element = await readFile(elementPath, 'utf8');
const drawCall = "ground: getComputedStyle(this).getPropertyValue('--liquid-glass-ground').trim() || '#000'});";
const drawCallNew = "ground: getComputedStyle(this).getPropertyValue('--liquid-glass-ground').trim() || '#000',\n          liquidStrength: Number.parseFloat(getComputedStyle(this).getPropertyValue('--liquid-strength')) || 0,\n          centerBlur: Number.parseFloat(getComputedStyle(this).getPropertyValue('--liquid-blur')) || 0,\n          edgeThickness: Number.parseFloat(getComputedStyle(this).getPropertyValue('--liquid-edge')) || 0,\n          shine: Number.parseFloat(getComputedStyle(this).getPropertyValue('--liquid-shine')) || 0, variant: attrs.variant});";
if (element.includes(drawCall)) element = element.replace(drawCall, drawCallNew);
else if (!element.includes('centerBlur: Number.parseFloat')) throw new Error('LiquidGlass patch: element draw call not found.');
await writeFile(elementPath, element);

let canvasEngine = await readFile(canvasEnginePath, 'utf8');
const oldDrawSignature = "reducedTransparency = 0, increasedContrast = 0, ground = '#000'}) {";
const newDrawSignature = "reducedTransparency = 0, increasedContrast = 0, ground = '#000', liquidStrength = 1, centerBlur = .08, edgeThickness = 1, shine = 1, variant = 'regular'}) {";
if (canvasEngine.includes(oldDrawSignature)) canvasEngine = canvasEngine.replace(oldDrawSignature, newDrawSignature);
else if (!canvasEngine.includes("liquidStrength = 1, centerBlur = .08")) throw new Error('LiquidGlass patch: canvas renderer draw signature not found.');
const oldPainterCall = "radius: radius * dpr}, {dark, density: dpr, tintAmount: 50, tint, reducedTransparency, increasedContrast});";
const newPainterCall = "radius: radius * dpr}, {dark, density: dpr, tintAmount: 50, tint, reducedTransparency, increasedContrast, liquidStrength, centerBlur, edgeThickness, shine, variant});";
if (canvasEngine.includes(oldPainterCall)) canvasEngine = canvasEngine.replace(oldPainterCall, newPainterCall);
else if (!canvasEngine.includes("increasedContrast, liquidStrength, centerBlur, edgeThickness, shine, variant")) throw new Error('LiquidGlass patch: CanvasKit painter call not found.');
await writeFile(canvasEnginePath, canvasEngine);
console.log('LiquidGlass patch applied: shared shader optics, adjustable iOS-style controls, and subtle inner softness.');
