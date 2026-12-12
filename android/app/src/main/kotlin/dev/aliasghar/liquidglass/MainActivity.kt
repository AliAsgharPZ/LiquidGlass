package dev.aliasghar.liquidglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicText
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassProfile
import com.wexpa.liquidglass.GlassStyle
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect
import kotlin.math.roundToInt

private val Ground = Color(0xFF080B16)
private val Ink = Color(0xFFF7F8FF)
private val Muted = Color(0xFFADB8D0)
private val Accent = Color(0xFF9DC7FF)
private val swatches = listOf(Color.White, Color(0xFF8BE9FF), Color(0xFF64E6C2), Color(0xFFFFB66E), Color(0xFFFF7EA8), Color(0xFFB69AFF), Color(0xFF8CA8FF), Color(0xFFFFE58B), Color(0xFF111827))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LiquidGlassTheme(dark = true, background = Ground) { Playground() } }
    }
}

@Composable
private fun Playground() {
    var glassStyle by remember { mutableStateOf(GlassStyle.Regular) }
    var corner by remember { mutableFloatStateOf(42f) }
    var mode by remember { mutableIntStateOf(0) }
    var tintColor by remember { mutableStateOf(Color.White) }
    var profile by remember { mutableStateOf(GlassProfile.Measured) }

    Box(Modifier.fillMaxSize().background(Ground)) {
        OpticalBackdrop(Modifier.fillMaxSize(), mode)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 34.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Label("NATIVE OPTICAL WORKBENCH")
                BasicText("Liquid Glass Lab", style = TextStyle(color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold))
                BasicText("A live material editor. Every optical control updates the real glass surface.", style = TextStyle(color = Muted, fontSize = 13.sp, lineHeight = 19.sp))
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Label("LIVE PREVIEW / CENTER LENS")
                        BasicText("LIVE", style = TextStyle(color = Color(0xFF83F0C1), fontSize = 10.sp, fontWeight = FontWeight.Bold))
                    }
                    Box(Modifier.fillMaxWidth().height(246.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.fillMaxWidth(.96f).height(218.dp).glassEffect(Glass(glassStyle), RoundedCornerShape(corner.dp)).padding(18.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BasicText("OPTICAL DISTORTION", style = TextStyle(color = Ink.copy(alpha = .8f), fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold))
                                BasicText("Liquid", style = TextStyle(color = Ink, fontSize = 48.sp, fontWeight = FontWeight.Bold, letterSpacing = (-2).sp))
                                BasicText("REFRACTION · DISPERSION · LIGHT", style = TextStyle(color = Ink.copy(alpha = .78f), fontSize = 9.sp, letterSpacing = 1.sp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { repeat(3) { Box(Modifier.size(32.dp).clip(CircleShape).background(swatches[(it + 1) * 2])) } }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Chip("Chaos", mode == 0, Modifier.weight(1f)) { mode = 0 }
                        Chip("Spectrum", mode == 1, Modifier.weight(1f)) { mode = 1 }
                        Chip("Grid", mode == 2, Modifier.weight(1f)) { mode = 2 }
                    }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label("MATERIAL & PROFILE")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Chip("Regular", false, Modifier.weight(1f)) { glassStyle = GlassStyle.Regular; profile = glassStyle.profile }
                        Chip("Clear", false, Modifier.weight(1f)) { glassStyle = GlassStyle.Clear; profile = glassStyle.profile }
                        Chip("Toolbar", false, Modifier.weight(1f)) { glassStyle = GlassStyle.toolbar(true); profile = glassStyle.profile }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Chip("Measured", profile == GlassProfile.Measured, Modifier.weight(1f)) { profile = GlassProfile.Measured; glassStyle = glassStyle.copy(profile = profile) }
                        Chip("Legacy", profile == GlassProfile.Legacy, Modifier.weight(1f)) { profile = GlassProfile.Legacy; glassStyle = glassStyle.copy(profile = profile) }
                        Chip("Held", profile == GlassProfile.Held, Modifier.weight(1f)) { profile = GlassProfile.Held; glassStyle = glassStyle.copy(profile = profile) }
                        Chip("Lens", profile == GlassProfile.Lens, Modifier.weight(1f)) { profile = GlassProfile.Lens; glassStyle = glassStyle.copy(profile = profile) }
                    }
                    Label("TINT COLOUR")
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        swatches.forEach { color ->
                            Box(Modifier.weight(1f).height(27.dp).clip(CircleShape).background(color).clickable {
                                tintColor = color; glassStyle = glassStyle.copy(tint = color.copy(alpha = glassStyle.tint.alpha))
                            })
                        }
                    }
                    SliderControl("Tint opacity", glassStyle.tint.alpha, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(tint = tintColor.copy(alpha = it)) }
                    SliderControl("Corner radius", corner, 0f, 110f, "dp") { corner = it }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("REFRACTION & BACKDROP")
                    SliderControl("Refraction depth", glassStyle.refractionDepth.value, 0f, 48f, "dp") { glassStyle = glassStyle.copy(refractionDepth = it.dp) }
                    SliderControl("Refraction band", glassStyle.refractionBand.value.takeIf { it.isFinite() } ?: 0f, 0f, 80f, "dp") { glassStyle = glassStyle.copy(refractionBand = it.dp) }
                    SliderControl("Index of refraction", glassStyle.indexOfRefraction, 1f, 2.4f, "x") { glassStyle = glassStyle.copy(indexOfRefraction = it) }
                    SliderControl("Chromatic dispersion", glassStyle.dispersion, 0f, .8f, "0.00") { glassStyle = glassStyle.copy(dispersion = it) }
                    SliderControl("Interior blur", glassStyle.blurRadius.value, 0f, 24f, "dp") { glassStyle = glassStyle.copy(blurRadius = it.dp) }
                    SliderControl("Backdrop blur", glassStyle.backdropBlur.value, 0f, 36f, "dp") { glassStyle = glassStyle.copy(backdropBlur = it.dp, backdropSigma = androidx.compose.ui.unit.Dp.Unspecified) }
                    SliderControl("Backdrop sigma", glassStyle.backdropSigma.value.takeIf { it.isFinite() } ?: 0f, 0f, 36f, "dp") { glassStyle = glassStyle.copy(backdropSigma = it.dp) }
                    SliderControl("Wide kernel", glassStyle.wideKernel.value, 0f, 40f, "dp") { glassStyle = glassStyle.copy(wideKernel = it.dp) }
                    SliderControl("Fine detail share", glassStyle.fineShare, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(fineShare = it) }
                    SliderControl("Soft detail", glassStyle.softDetail, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(softDetail = it) }
                    SliderControl("Raw backdrop share", glassStyle.rawShare, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(rawShare = it) }
                    SliderControl("Raw backdrop blur", glassStyle.rawBlur.value, 0f, 24f, "dp") { glassStyle = glassStyle.copy(rawBlur = it.dp) }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("BEVEL, RIM & LIGHT")
                    SliderControl("Bevel width", glassStyle.bevel.value, 0f, 16f, "dp") { glassStyle = glassStyle.copy(bevel = it.dp) }
                    SliderControl("Bevel power", glassStyle.bevelPower, 1f, 8f, "x") { glassStyle = glassStyle.copy(bevelPower = it) }
                    SliderControl("Corner power", glassStyle.cornerPower, 1f, 8f, "x") { glassStyle = glassStyle.copy(cornerPower = it) }
                    SliderControl("Bevel peak", glassStyle.bevelPeak, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(bevelPeak = it) }
                    SliderControl("Specular intensity", glassStyle.specular, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(specular = it) }
                    SliderControl("Specular sharpness", glassStyle.specularPower, 1f, 24f, "x") { glassStyle = glassStyle.copy(specularPower = it) }
                    SliderControl("Counter light", glassStyle.counterLight, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(counterLight = it) }
                    SliderControl("Edge light", glassStyle.edgeLight, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(edgeLight = it) }
                    SliderControl("Fresnel", glassStyle.fresnel, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(fresnel = it) }
                    SliderControl("Mirror echo", glassStyle.mirror, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(mirror = it) }
                    SliderControl("Rim mirror", glassStyle.rimMirror, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(rimMirror = it) }
                    SliderControl("Rim mirror gain", glassStyle.rimMirrorGain, 0f, 3f, "x") { glassStyle = glassStyle.copy(rimMirrorGain = it) }
                    SliderControl("Rim softness", glassStyle.rimSoftness.value, 0f, 12f, "dp") { glassStyle = glassStyle.copy(rimSoftness = it.dp) }
                    SliderControl("Inner shadow", glassStyle.innerShadow, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(innerShadow = it) }
                    SliderControl("Edge shadow", glassStyle.edgeShadow, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(edgeShadow = it) }
                    SliderControl("Cap edge shadow", glassStyle.capEdgeShadow, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(capEdgeShadow = it) }
                    SliderControl("Outer contour", glassStyle.outerContour, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(outerContour = it) }
                    SliderControl("Contour floor", glassStyle.outerContourFloor, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(outerContourFloor = it) }
                    SliderControl("Highlight chroma", glassStyle.highlightChroma, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(highlightChroma = it) }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("TINT, ADAPTATION & SHADOWS")
                    SliderControl("Tint lift", glassStyle.tintLift, -1f, 1f, "0.00") { glassStyle = glassStyle.copy(tintLift = it) }
                    SliderControl("Lift adaptivity", glassStyle.liftAdaptivity, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(liftAdaptivity = it) }
                    SliderControl("Adaptivity", glassStyle.adaptivity, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(adaptivity = it) }
                    SliderControl("Legibility", glassStyle.legibility, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(legibility = it) }
                    SliderControl("Tint absorption", glassStyle.tintAbsorption, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(tintAbsorption = it) }
                    SliderControl("Dimming layer", glassStyle.dimmingLayer, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(dimmingLayer = it) }
                    SliderControl("Contact shadow", glassStyle.contactShadow, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(contactShadow = it) }
                    SliderControl("Shadow inside", glassStyle.contactShadowInside, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(contactShadowInside = it) }
                    SliderControl("Shadow blur", glassStyle.contactShadowBlur.value.takeIf { it.isFinite() } ?: 0f, 0f, 30f, "dp") { glassStyle = glassStyle.copy(contactShadowBlur = it.dp) }
                    SliderControl("Shadow offset", glassStyle.contactShadowOffset.value.takeIf { it.isFinite() } ?: 0f, 0f, 30f, "dp") { glassStyle = glassStyle.copy(contactShadowOffset = it.dp) }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("HELD LENS / ADVANCED")
                    SliderControl("Held lens formation", glassStyle.heldLens, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(heldLens = it) }
                    SliderControl("Held magnification", glassStyle.heldMagnification, 0f, .8f, "0.00") { glassStyle = glassStyle.copy(heldMagnification = it) }
                    SliderControl("Held glow", glassStyle.heldGlow, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(heldGlow = it) }
                    SliderControl("Held edge recovery", glassStyle.heldEdgeRecovery.value, 0f, 24f, "dp") { glassStyle = glassStyle.copy(heldEdgeRecovery = it.dp) }
                    SliderControl("Held edge tone", glassStyle.heldEdgeTone, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(heldEdgeTone = it) }
                    SliderControl("Held glow floor", glassStyle.heldGlowFloor, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(heldGlowFloor = it) }
                    SliderControl("Held glow reach", glassStyle.heldGlowReach.value, 0f, 32f, "dp") { glassStyle = glassStyle.copy(heldGlowReach = it.dp) }
                    SliderControl("Edge fold", glassStyle.edgeFold, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(edgeFold = it) }
                    SliderControl("Fold at corners", glassStyle.foldAtCorners, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(foldAtCorners = it) }
                    SliderControl("Cap fold", glassStyle.capFold, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(capFold = it) }
                    SliderControl("Ink dispersion", glassStyle.inkDispersion.takeIf { it.isFinite() } ?: 0f, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(inkDispersion = it) }
                    SliderControl("Body band scale", glassStyle.bodyBandScale, 0f, 2f, "0.00") { glassStyle = glassStyle.copy(bodyBandScale = it) }
                    Toggle("Invert with backdrop", glassStyle.invertsWithBackdrop) { glassStyle = glassStyle.copy(invertsWithBackdrop = it) }
                    Toggle("Continuous held ink", glassStyle.heldInkContinuous) { glassStyle = glassStyle.copy(heldInkContinuous = it) }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("RESET")
                    BasicText("Restore the original material and every default value.", style = TextStyle(color = Muted, fontSize = 12.sp))
                    Chip("Reset all settings", true, Modifier.fillMaxWidth()) { glassStyle = GlassStyle.Regular; corner = 42f; profile = GlassProfile.Measured; tintColor = Color.White }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OpticalBackdrop(modifier: Modifier, mode: Int) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        drawRect(Brush.linearGradient(listOf(Color(0xFF101A3A), Color(0xFF173F69), Color(0xFF1B746F), Color(0xFF9C4B72), Color(0xFF30265C)), Offset.Zero, Offset(w, h)))
        val palette = listOf(Color(0xFF28D7D0), Color(0xFFFFB34F), Color(0xFFFF4E91), Color(0xFF8E6CFF), Color(0xFFB9F36A), Color(0xFF56A7FF))
        for (i in 0 until 54) {
            val x = ((i * 197 + 73) % 997) / 997f * w
            val y = ((i * 317 + 29) % 991) / 991f * h
            val r = (14 + (i * 23 % 92)).toFloat()
            val c = palette[i % palette.size].copy(alpha = if (mode == 0) .28f else .17f)
            drawCircle(Brush.radialGradient(listOf(c, c.copy(alpha = 0f)), Offset(x, y), r * 2.5f), r * 2.5f, Offset(x, y))
            if (i % 3 == 0) drawCircle(c.copy(alpha = .8f), 2.5f + (i % 5), Offset(x, y))
        }
        if (mode == 2) {
            for (x in 0..(w / 18).toInt()) drawLine(Color.White.copy(alpha = .18f), Offset(x * 18f, 0f), Offset(x * 18f, h), 1f)
            for (y in 0..(h / 18).toInt()) drawLine(Color.White.copy(alpha = .18f), Offset(0f, y * 18f), Offset(w, y * 18f), 1f)
        } else {
            for (i in 0 until 38) {
                val x = i / 38f * w
                val ex = (x + (i % 5 - 2) * 45f).coerceIn(0f, w)
                drawLine(palette[i % palette.size].copy(alpha = .58f), Offset(x, 0f), Offset(ex, h), if (i % 4 == 0) 3f else 1f, cap = StrokeCap.Round)
            }
        }
        drawCircle(Color(0xFFFC5D9C).copy(alpha = .22f), w * .32f, Offset(w * .5f, h * .49f))
        drawCircle(Color(0xFF48D8E9).copy(alpha = .16f), w * .22f, Offset(w * .48f, h * .52f))
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().glassEffect(Glass(GlassStyle.Regular), RoundedCornerShape(24.dp)).padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
}

@Composable
private fun SliderControl(label: String, value: Float, min: Float, max: Float, unit: String, onChange: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            BasicText(label, style = TextStyle(color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium))
            BasicText(format(value) + " " + unit, style = TextStyle(color = Accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold))
        }
        Canvas(Modifier.fillMaxWidth().height(29.dp)
            .pointerInput(min, max) { detectTapGestures { p -> onChange(min + (max - min) * (p.x / size.width).coerceIn(0f, 1f)) } }
            .pointerInput(min, max) { detectDragGestures { change, _ -> change.consume(); onChange(min + (max - min) * (change.position.x / size.width).coerceIn(0f, 1f)) } }) {
            val f = ((value - min) / (max - min)).coerceIn(0f, 1f)
            val cy = size.height / 2f; val left = 7f; val right = size.width - 7f
            drawLine(Color.White.copy(alpha = .2f), Offset(left, cy), Offset(right, cy), 4f, StrokeCap.Round)
            drawLine(Accent, Offset(left, cy), Offset(left + (right - left) * f, cy), 4f, StrokeCap.Round)
            drawCircle(Color.White, 7f, Offset(left + (right - left) * f, cy))
        }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = .06f)).clickable { onChange(!checked) }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        BasicText(label, style = TextStyle(color = Ink, fontSize = 12.sp))
        BasicText(if (checked) "ON" else "OFF", style = TextStyle(color = if (checked) Accent else Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
private fun Chip(label: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.clip(CircleShape).background(if (active) Color.White.copy(alpha = .22f) else Color.White.copy(alpha = .07f)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        BasicText(label, style = TextStyle(color = if (active) Ink else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
private fun Label(value: String) {
    BasicText(value, style = TextStyle(color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp))
}

private fun format(v: Float): String = if (v >= 10f || v <= -10f) v.roundToInt().toString() else "%.2f".format(v)
