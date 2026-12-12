package dev.aliasghar.liquidglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicText
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassStyle
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect

private val Ground = Color(0xFF090D19)
private val Ink = Color(0xFFF5F7FF)
private val Muted = Color(0xFFB7C0D7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { LiquidGlassTheme(dark = true, background = Ground) { LiquidGlassPlayground() } }
    }
}

@Composable
private fun LiquidGlassPlayground() {
    var selected by remember { mutableIntStateOf(0) }
    val lensScale by animateFloatAsState(
        targetValue = if (selected == 1) 1.04f else 1f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "lens-scale",
    )

    Box(Modifier.fillMaxSize().background(Ground)) {
        OpticalBackdrop(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 38.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Label("NATIVE ANDROID / AGSL")
                BasicText("Liquid Glass", style = TextStyle(color = Ink, fontSize = 38.sp, fontWeight = FontWeight.SemiBold))
                BasicText(
                    "Real-time refraction, chromatic dispersion and touch-responsive glass.",
                    style = TextStyle(color = Muted, fontSize = 14.sp, lineHeight = 21.sp),
                )
            }

            GlassPanel(GlassStyle.Thick, Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Label("LIVE MATERIAL")
                    BasicText("Not a blur overlay.", style = TextStyle(color = Ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold))
                    BasicText(
                        "The native shader bends the content behind this surface. Move through the page and watch the optical field update live.",
                        style = TextStyle(color = Muted, fontSize = 13.sp, lineHeight = 20.sp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) { index ->
                            Box(
                                Modifier.weight(1f).height(62.dp).clip(RoundedCornerShape(15.dp))
                                    .background(
                                        listOf(
                                            Brush.linearGradient(listOf(Color(0xFF4D8DFF), Color(0xFF8A65D8))),
                                            Brush.linearGradient(listOf(Color(0xFF38BDA5), Color(0xFF286B8C))),
                                            Brush.linearGradient(listOf(Color(0xFFFFB45C), Color(0xFFDD668D))),
                                        )[index],
                                    ),
                            )
                        }
                    }
                }
            }

            Label("MATERIAL PRESETS")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PresetChip("Regular", selected == 0) { selected = 0 }
                PresetChip("Clear", selected == 1) { selected = 1 }
                PresetChip("Toolbar", selected == 2) { selected = 2 }
            }

            Box(
                Modifier.fillMaxWidth().height(170.dp * lensScale)
                    .glassEffect(
                        when (selected) {
                            1 -> Glass.Clear.interactive()
                            2 -> Glass.Toolbar.interactive()
                            else -> Glass.Regular.interactive()
                        },
                        RoundedCornerShape(30.dp),
                    ).padding(22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Label("INTERACTIVE LENS")
                    BasicText("Touch-responsive", style = TextStyle(color = Ink, fontSize = 24.sp, fontWeight = FontWeight.SemiBold))
                    BasicText("Press and hold this glass surface", style = TextStyle(color = Muted, fontSize = 12.sp))
                }
            }

            GlassPanel(GlassStyle.Regular, Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Label("OPTICAL STACK")
                    FeatureRow("01", "Backdrop sampling", "Live content capture")
                    FeatureRow("02", "SDF edge lensing", "Convex refraction at the rim")
                    FeatureRow("03", "Chromatic dispersion", "Per-channel colour separation")
                    FeatureRow("04", "Specular response", "Angle-aware reflective edge")
                    FeatureRow("05", "Gel interaction", "Spring-driven press response")
                }
            }

            GlassPanel(GlassStyle.Chrome, Modifier.fillMaxWidth()) {
                BasicText(
                    "Powered by the original LiquidGlass Compose renderer. Android 13+ enables the full AGSL shader path.",
                    style = TextStyle(color = Ink, fontSize = 12.sp, lineHeight = 19.sp),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OpticalBackdrop(modifier: Modifier = Modifier) {
    Box(
        modifier.background(
            Brush.linearGradient(
                listOf(
                    Color(0xFF101A3C), Color(0xFF2356A2), Color(0xFF237F78),
                    Color(0xFFD49B42), Color(0xFFB64F65), Color(0xFF4B347E),
                ),
            ),
        ),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(17.dp)) {
            repeat(44) { index ->
                Box(
                    Modifier.fillMaxWidth().height(if (index % 2 == 0) 2.dp else 1.dp)
                        .background(if (index % 2 == 0) Color.White.copy(alpha = .8f) else Color.Black.copy(alpha = .55f)),
                )
                BasicText(
                    "0123456789  OPTICAL FIELD  0123456789",
                    modifier = Modifier.padding(start = (index % 4 * 13).dp),
                    style = TextStyle(color = Color.White.copy(alpha = .78f), fontSize = 11.sp, letterSpacing = 2.sp),
                )
            }
        }
    }
}

@Composable
private fun GlassPanel(style: GlassStyle, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier.glassEffect(Glass(style), RoundedCornerShape(26.dp)).padding(19.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = { content() },
    )
}

@Composable
private fun PresetChip(label: String, active: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.clip(CircleShape)
            .glassEffect(if (active) Glass.Regular.interactive() else Glass(GlassStyle.Chrome), CircleShape)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, style = TextStyle(color = if (active) Ink else Muted, fontSize = 12.sp, fontWeight = FontWeight.Medium))
    }
}

@Composable
private fun Label(value: String) {
    BasicText(value, style = TextStyle(color = Color(0xFFB5C9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp))
}

@Composable
private fun FeatureRow(number: String, title: String, detail: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BasicText(number, style = TextStyle(color = Color(0xFFB5C9FF), fontSize = 11.sp, fontWeight = FontWeight.Bold))
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            BasicText(title, style = TextStyle(color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium))
            BasicText(detail, style = TextStyle(color = Muted, fontSize = 11.sp))
        }
    }
}
