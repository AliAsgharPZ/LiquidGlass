# Liquid Glass Lab — Offline

A self-contained browser demo based on the upstream `@shayxo.dev/liquidglass` implementation, vendored at commit `9effb52bcb9d36e8048666b935f9d4ac46b99b47`.

## Offline operation

- No runtime CDN, external JavaScript module, remote font, CanvasKit download or WebAssembly request.
- All JavaScript dependencies used by the demo are stored in `vendor/liquidglass/ports/npm/`.
- The page uses the upstream HTML engine. In supported Chromium browsers, it generates an SVG displacement map from the upstream optical geometry and refracts the live page behind each glass surface. Other browsers use the documented frosted-glass fallback.
- A service worker caches the page and its runtime modules. Open the hosted page once while online, wait for **OFFLINE READY**, then disconnect and reopen it. For an app-like shortcut, install it from the browser menu.
- Service workers require HTTPS or localhost. Opening `index.html` directly as a `file://` URL is not supported for ES modules; use GitHub Pages or a local static server.

## Rendering accuracy

The upstream project provides two rendering paths. CanvasKit runs its production SkSL shaders unchanged, but requires CanvasKit JavaScript and a 7.3 MB WebAssembly runtime. This offline demo deliberately uses the self-contained HTML engine: Chromium gets live SVG displacement based on the production geometry, while browsers without the Chromium lens path get frosted optics. This is the upstream documented trade-off; the demo does not falsely label the HTML path as the exact CanvasKit shader renderer.

## Attribution

The vendored browser modules, LICENSE and NOTICE come from [shayann07/liquidglass](https://github.com/shayann07/liquidglass) and retain their upstream licensing. Source pin: `9effb52bcb9d36e8048666b935f9d4ac46b99b47`.
