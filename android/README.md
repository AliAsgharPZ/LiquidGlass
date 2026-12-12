# Liquid Glass — Native Android

This is a standalone native Android application built with Kotlin and Jetpack Compose. It consumes the original LiquidGlass Android renderer from Maven Central:

`dev.shayxo.liquidglass:liquidglass:1.0.0`

It does not embed a WebView, CanvasKit, Skia WASM, SVG displacement approximation, or a blur-only imitation. The Compose UI calls the upstream `LiquidGlassTheme`, `Modifier.glassEffect`, and the original `Glass` presets directly.

## Build

Open the `android/` directory in Android Studio, or from this directory run:

```bash
gradle :app:assembleDebug
```

Install the resulting `app/build/outputs/apk/debug/app-debug.apk` on a device.

## Rendering tiers

The upstream renderer uses its full AGSL shader on Android 13 (API 33) and newer. Earlier Android versions use the upstream documented tinted/rim-lit fallback; the application does not replace that fallback with a fake refraction effect.

## Upstream

- Project: https://github.com/shayann07/liquidglass
- Pinned library artifact: `dev.shayxo.liquidglass:liquidglass:1.0.0`
- License: Apache-2.0; see the upstream LICENSE and NOTICE in the repository root.
