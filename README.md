# LiquidGlass — real CanvasKit shader demo

A focused browser demo built on the **production Skia/CanvasKit shader path** from [shayann07/liquidglass](https://github.com/shayann07/liquidglass). It does not imitate refraction with CSS blur, SVG displacement, or a hand-written canvas filter.

## What it uses

- `<liquid-glass engine="canvas">` from the upstream web component.
- The upstream CanvasKit painter and production shader bundle, generated into `upstream/ports/npm/vendor/skia`.
- A locally bundled CanvasKit JavaScript/WASM runtime. Once built, the page makes no runtime CDN requests.
- A canvas backdrop that is the explicit refracting source. DOM text and controls remain real, accessible HTML above the shader.

**Important:** this is a browser port of the upstream production shader, not Apple's private iOS implementation. The upstream project documents known platform and rendering differences.

## Run locally

Requirements: Node.js 20+ and Git.

```bash
npm run setup:upstream
npm install
npm run dev
```

Open the local URL printed by Vite. The first setup needs internet access to clone the upstream source and install CanvasKit. The running demo itself uses bundled local assets.

To rebuild after changing the upstream checkout:

```bash
npm run sync:shaders
npm run build
```

## Build

```bash
npm run build
npm run preview
```

The static output is written to `dist/`. GitHub Actions builds it on pushes and pull requests and uploads it as a workflow artifact.

## Attribution and licensing

The web component and vendored Skia adapter are sourced from Shayan's `liquidglass` project and retain its Apache-2.0 license and NOTICE. CanvasKit is separately distributed under its own license; its npm package and WASM are bundled by the build. See upstream NOTICE for additional attributions.

- Upstream source: https://github.com/shayann07/liquidglass
- Upstream web-component documentation: https://github.com/shayann07/liquidglass/tree/main/ports/npm
- CanvasKit: https://github.com/google/skia/tree/main/modules/canvaskit

This project is not affiliated with or endorsed by Apple Inc.
