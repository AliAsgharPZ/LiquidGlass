package dev.aliasghar.liquidglass

import android.os.Bundle

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInteropFilter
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
import androidx.compose.foundation.horizontalScroll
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
import com.wexpa.liquidglass.GlassInteraction
import com.wexpa.liquidglass.GlassSquircleShape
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
    var glassStyle by remember { mutableStateOf(GlassStyle.inApp(dark = true).copy(cornerPower = 4f)) }
    var corner by remember { mutableFloatStateOf(56f) }
    var mode by remember { mutableIntStateOf(0) }
    var tintColor by remember { mutableStateOf(Color.White) }
    var profile by remember { mutableStateOf(GlassProfile.Measured) }
    var photo by remember { mutableStateOf<ImageBitmap?>(null) }
    var motion by remember { mutableStateOf(Offset(.5f, .5f)) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            photo = runCatching {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
            }.getOrNull()
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Ground)) {
        val pinnedHeight = maxHeight * (1f / 3f)
        val glassShape = remember(corner, glassStyle.cornerPower) { GlassSquircleShape(corner.dp, glassStyle.cornerPower) }
        Box(Modifier.fillMaxWidth().height(pinnedHeight).align(Alignment.TopCenter)) {
            if (photo != null) Image(photo!!, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            OpticalBackdrop(Modifier.fillMaxSize(), mode, motion, onMotion = { motion = it }, photoMode = photo != null)
            Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 7.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    BasicText("LIQUID GLASS LAB", style = TextStyle(color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp))
                    BasicText("LIVE · TOUCH TO DISTORT", style = TextStyle(color = Color(0xFF83F0C1), fontSize = 9.sp, fontWeight = FontWeight.Bold))
                }
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxWidth(.82f).fillMaxHeight(.94f) .glassEffect(Glass(glassStyle).interactive(response = GlassInteraction.Pullable), glassShape).padding(8.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            BasicText("OPTICAL DISTORTION", style = TextStyle(color = Ink.copy(alpha = .8f), fontSize = 8.sp, letterSpacing = 1.7.sp, fontWeight = FontWeight.Bold))
                            BasicText("Liquid", style = TextStyle(color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-2).sp))
                            BasicText("REFRACTION · DISPERSION · LIGHT", style = TextStyle(color = Ink.copy(alpha = .8f), fontSize = 7.sp, letterSpacing = .7.sp))
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Chip("Regular", profile == GlassProfile.Measured, Modifier.weight(1f)) { glassStyle = GlassStyle.inApp(dark = true).copy(cornerPower = glassStyle.cornerPower); profile = glassStyle.profile }
                    Chip("Clear", profile == GlassProfile.Legacy, Modifier.weight(1f)) { glassStyle = GlassStyle.Clear.copy(cornerPower = glassStyle.cornerPower); profile = glassStyle.profile }
                    Chip("Toolbar", false, Modifier.weight(1f)) { glassStyle = GlassStyle.toolbar(true).copy(cornerPower = glassStyle.cornerPower); profile = glassStyle.profile }
                    Chip("Photo", photo != null, Modifier.weight(1f)) { photoPicker.launch("image/*") }
                    Chip("Reset", false, Modifier.weight(1f)) { photo = null; mode = 0 }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    swatches.take(6).forEach { color ->
                        Box(Modifier.size(19.dp).clip(CircleShape).background(color).clickable {
                            tintColor = color
                            glassStyle = glassStyle.copy(tint = color.copy(alpha = glassStyle.tint.alpha))
                        })
                    }
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Chaos", "Aurora", "Neon", "Sunset", "Candy", "Ocean", "Prism", "Flow", "Grid", "Spectrum").forEachIndexed { index, name ->
                            Chip(name, mode == index, Modifier.width(67.dp)) { mode = index }
                        }
                    }
                }
            }
        }
        Column(
            Modifier.fillMaxWidth().height(maxHeight - pinnedHeight).align(Alignment.BottomCenter)
                .background(Color(0xF20A1020)).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("SHAPE & CORNER CHARACTER")
                    SliderControl("Corner radius", corner, 0f, 120f, "dp") { corner = it }
                    SliderControl("iPhone corner power", glassStyle.cornerPower, 2f, 8f, "x") { glassStyle = glassStyle.copy(cornerPower = it) }
                    BasicText("Corner power changes only the superellipse exponent; the matching clip uses the same exponent. Radius remains an independent dp value.", style = TextStyle(color = Muted, fontSize = 10.sp, lineHeight = 14.sp))
                    SliderControl("Bevel power", glassStyle.bevelPower, 1f, 8f, "x") { glassStyle = glassStyle.copy(bevelPower = it) }
                    SliderControl("Bevel width", glassStyle.bevel.value, 0f, 16f, "dp") { glassStyle = glassStyle.copy(bevel = it.dp) }
                }
            }
            Panel {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Label("MATERIAL PROFILE")
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Chip("Measured", profile == GlassProfile.Measured, Modifier.weight(1f)) {
                            profile = GlassProfile.Measured
                            glassStyle = GlassStyle.inApp(dark = true).copy(cornerPower = glassStyle.cornerPower)
                        }
                        Chip("Legacy", profile == GlassProfile.Legacy, Modifier.weight(1f)) {
                            profile = GlassProfile.Legacy
                            glassStyle = GlassStyle.Clear.copy(cornerPower = glassStyle.cornerPower)
                        }
                        Chip("Held", profile == GlassProfile.Held, Modifier.weight(1f)) {
                            profile = GlassProfile.Held
                            glassStyle = GlassStyle.inApp(dark = true).copy(
                                profile = GlassProfile.Held,
                                heldLens = 1f,
                                heldMagnification = 0.20f,
                                cornerPower = glassStyle.cornerPower
                            )
                        }
                        Chip("Lens", profile == GlassProfile.Lens, Modifier.weight(1f)) {
                            profile = GlassProfile.Lens
                            glassStyle = GlassStyle.clearLens(1.35f).copy(cornerPower = glassStyle.cornerPower)
                        }
                    }
                    SliderControl("Tint opacity", glassStyle.tint.alpha, 0f, 1f, "0.00") { glassStyle = glassStyle.copy(tint = tintColor.copy(alpha = it)) }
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
                    Chip("Reset all settings", true, Modifier.fillMaxWidth()) { glassStyle = GlassStyle.inApp(dark = true).copy(cornerPower = 4f); corner = 56f; profile = GlassProfile.Measured; tintColor = Color.White; mode = 0; photo = null }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun OpticalBackdrop(
    modifier: Modifier,
    mode: Int,
    motion: Offset,
    onMotion: (Offset) -> Unit,
    photoMode: Boolean
) {
    Canvas(
        modifier
            .pointerInput(Unit) {
                detectTapGestures { p ->
                    onMotion(Offset(
                        (p.x / size.width).coerceIn(0f, 1f),
                        (p.y / size.height).coerceIn(0f, 1f)
                    ))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    onMotion(Offset(
                        (change.position.x / size.width).coerceIn(0f, 1f),
                        (change.position.y / size.height).coerceIn(0f, 1f)
                    ))
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val palette = when (mode) {
            1 -> listOf(Color(0xFF062C55), Color(0xFF00A6A6), Color(0xFFB4F1D0), Color(0xFF7146B8))
            2 -> listOf(Color(0xFF09051F), Color(0xFF341078), Color(0xFF00C2FF), Color(0xFFFF3F9B))
            3 -> listOf(Color(0xFF3B1024), Color(0xFFB43F55), Color(0xFFFFA45B), Color(0xFFFFD6A5))
            4 -> listOf(Color(0xFF4A164D), Color(0xFFEB5E9B), Color(0xFFFFB8D2), Color(0xFFFFD6A5))
            5 -> listOf(Color(0xFF031C35), Color(0xFF075985), Color(0xFF0891B2), Color(0xFF67E8F9))
            6 -> listOf(Color(0xFF091D4D), Color(0xFF087F9C), Color(0xFF9B38A7), Color(0xFFFFA64D))
            7 -> listOf(Color(0xFF061C20), Color(0xFF0C625D), Color(0xFF8D315A), Color(0xFF251B52))
            8 -> listOf(Color(0xFF111827), Color(0xFF334155), Color(0xFF0F766E), Color(0xFF7C3AED))
            9 -> listOf(Color(0xFF251044), Color(0xFF2457A7), Color(0xFF11B7A4), Color(0xFFE7A33E))
            else -> listOf(Color(0xFF101A3A), Color(0xFF173F69), Color(0xFF1B746F), Color(0xFF9C4B72), Color(0xFF30265C))
        }

        if (photoMode) {
            drawRect(Color.Black.copy(alpha = 0.035f))
        } else {
            drawRect(
                Brush.linearGradient(
                    colors = palette,
                    start = Offset(motion.x * w * 0.35f, motion.y * h * 0.35f),
                    end = Offset(w * (1f - motion.x * 0.35f), h * (1f - motion.y * 0.35f))
                )
            )
        }

        val shiftX = (motion.x - 0.5f) * w * 0.055f
        val shiftY = (motion.y - 0.5f) * h * 0.08f

        // Hard-edged colour fields make refraction and magnification easy to see.
        for (i in 0 until 18) {
            val left = i * w / 18f + shiftX * (if (i % 2 == 0) 1f else -1f)
            drawRect(
                palette[i % palette.size].copy(alpha = if (photoMode) 0.06f else 0.42f),
                topLeft = Offset(left, 0f),
                size = androidx.compose.ui.geometry.Size(w / 18f + 1f, h)
            )
        }

        // Fine alternating lines reveal the actual displacement field.
        for (i in 0 until 26) {
            val y = i * h / 26f + shiftY * (if (i % 2 == 0) 1f else -1f)
            drawLine(
                if (i % 2 == 0) Color.White.copy(alpha = 0.30f) else Color.Black.copy(alpha = 0.24f),
                Offset(0f, y),
                Offset(w, y),
                if (i % 4 == 0) 2.2f else 0.8f
            )
        }

        // A small calibration grid and checker patch provide crisp high-frequency detail.
        val gridAlpha = if (photoMode) 0.08f else 0.19f
        for (x in 0..(w / 18f).toInt()) {
            val px = x * 18f
            drawLine(Color.White.copy(alpha = gridAlpha), Offset(px, 0f), Offset(px, h), 0.7f)
        }
        for (y in 0..(h / 18f).toInt()) {
            val py = y * 18f
            drawLine(Color.White.copy(alpha = gridAlpha), Offset(0f, py), Offset(w, py), 0.7f)
        }

        val patch = androidx.compose.ui.geometry.Size(w * 0.19f, h * 0.32f)
        val patchLeft = w * 0.04f + shiftX * 0.35f
        val patchTop = h * 0.10f + shiftY * 0.25f
        val cell = 7f
        for (row in 0 until (patch.height / cell).toInt()) {
            for (column in 0 until (patch.width / cell).toInt()) {
                val light = (row + column) % 2 == 0
                drawRect(
                    if (light) Color.White.copy(alpha = 0.92f) else Color.Black.copy(alpha = 0.92f),
                    topLeft = Offset(patchLeft + column * cell, patchTop + row * cell),
                    size = androidx.compose.ui.geometry.Size(cell, cell)
                )
            }
        }

        // Distinct silhouettes: circles, bars and rounded geometry show lensing without blur.
        drawCircle(
            palette[1].copy(alpha = if (photoMode) 0.30f else 0.95f),
            radius = h * 0.31f,
            center = Offset(w * 0.72f - shiftX * 0.45f, h * 0.48f - shiftY * 0.35f)
        )
        drawCircle(
            Color(0xFFFFD66B).copy(alpha = if (photoMode) 0.22f else 0.95f),
            radius = h * 0.19f,
            center = Offset(w * 0.80f - shiftX * 0.65f, h * 0.52f - shiftY * 0.5f)
        )
        drawCircle(
            Color(0xFF10131F).copy(alpha = 0.88f),
            radius = h * 0.105f,
            center = Offset(w * 0.80f - shiftX * 0.65f, h * 0.52f - shiftY * 0.5f)
        )
        drawRoundRect(
            Color(0xFFF4F7FF).copy(alpha = if (photoMode) 0.28f else 0.88f),
            topLeft = Offset(w * 0.39f + shiftX * 0.3f, h * 0.13f + shiftY * 0.2f),
            size = androidx.compose.ui.geometry.Size(w * 0.11f, h * 0.66f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
        )
        drawRoundRect(
            Color(0xFF111827).copy(alpha = if (photoMode) 0.24f else 0.88f),
            topLeft = Offset(w * 0.53f - shiftX * 0.25f, h * 0.20f - shiftY * 0.2f),
            size = androidx.compose.ui.geometry.Size(w * 0.055f, h * 0.54f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
        )

        // A moving focal point changes the backdrop underneath the interactive material.
        val cx = motion.x * w
        val cy = motion.y * h
        for (ring in 0..3) {
            drawCircle(
                Color.White.copy(alpha = if (photoMode) 0.05f else 0.24f - ring * 0.045f),
                radius = h * (0.055f + ring * 0.035f),
                center = Offset(cx, cy),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f + ring * 0.35f)
            )
        }
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().glassEffect(Glass(GlassStyle.inApp(dark = true)), RoundedCornerShape(24.dp)).padding(17.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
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
