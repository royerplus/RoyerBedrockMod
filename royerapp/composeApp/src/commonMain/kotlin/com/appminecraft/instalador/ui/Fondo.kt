package com.appminecraft.instalador.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.appminecraft.instalador.res.Res
import com.appminecraft.instalador.res.fondo_poly
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin

private data class NodoFondo(
    val x0: Float,
    val y0: Float,
    val ampX: Float,
    val ampY: Float,
    val freqX: Float,
    val freqY: Float,
    val fase: Float,
    val radio: Float,
    val rombo: Boolean,
)

private val NODOS_FONDO = listOf(
    NodoFondo(0.10f, 0.14f, 0.030f, 0.022f, 1f, 2f, 0.2f, 1.8f, true),
    NodoFondo(0.32f, 0.09f, 0.024f, 0.028f, 2f, 1f, 1.1f, 1.3f, false),
    NodoFondo(0.58f, 0.16f, 0.032f, 0.020f, 1f, 1f, 2.3f, 2.0f, true),
    NodoFondo(0.84f, 0.11f, 0.026f, 0.026f, 2f, 2f, 3.0f, 1.6f, false),
    NodoFondo(0.18f, 0.34f, 0.028f, 0.025f, 1f, 2f, 4.1f, 1.4f, false),
    NodoFondo(0.46f, 0.31f, 0.034f, 0.022f, 2f, 1f, 0.8f, 1.9f, true),
    NodoFondo(0.76f, 0.36f, 0.025f, 0.030f, 1f, 1f, 5.2f, 1.5f, false),
    NodoFondo(0.92f, 0.28f, 0.022f, 0.024f, 2f, 2f, 1.7f, 1.3f, false),
    NodoFondo(0.12f, 0.56f, 0.030f, 0.026f, 1f, 1f, 2.9f, 1.7f, true),
    NodoFondo(0.38f, 0.58f, 0.026f, 0.028f, 2f, 1f, 4.6f, 1.4f, false),
    NodoFondo(0.68f, 0.54f, 0.032f, 0.024f, 1f, 2f, 0.5f, 2.1f, true),
    NodoFondo(0.88f, 0.62f, 0.024f, 0.022f, 2f, 1f, 3.8f, 1.3f, false),
    NodoFondo(0.20f, 0.78f, 0.028f, 0.024f, 1f, 2f, 1.4f, 1.6f, false),
    NodoFondo(0.50f, 0.82f, 0.030f, 0.020f, 2f, 1f, 5.5f, 1.9f, true),
    NodoFondo(0.78f, 0.79f, 0.026f, 0.026f, 1f, 1f, 2.1f, 1.4f, false),
    NodoFondo(0.90f, 0.90f, 0.022f, 0.020f, 1f, 2f, 4.9f, 1.5f, true),
)

private val EASE_APERTURA_FONDO = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

@Composable
fun Fondo(modifier: Modifier = Modifier) {
    // Entrada cinemática del fondo: surge desde negro con un leve zoom-out (1.13 -> 1.03)
    // mientras los elementos de la UI entran al revés (0.90 -> 1.00), creando profundidad.
    val apertura = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        apertura.animateTo(1f, tween(1350, easing = EASE_APERTURA_FONDO))
    }

    val ciclo = rememberInfiniteTransition("fondo_vivo")
    val faseNodos by ciclo.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "nodos",
    )
    val respiro by ciclo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9_500, easing = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "respiro",
    )
    val destello by ciclo.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(11_000, easing = CubicBezierEasing(0.4f, 0f, 0.6f, 1f)),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "destello",
    )

    val ap = apertura.value
    val escalaFondo = 1.13f - 0.09f * ap + 0.018f * respiro
    val desplazamientoY = (-10f + 20f * respiro) * ap

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030508)),
    ) {
        Image(
            painter = painterResource(Res.drawable.fondo_poly),
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = escalaFondo
                    scaleY = escalaFondo
                    translationY = desplazamientoY
                    alpha = 0.54f * ap
                },
            contentScale = ContentScale.Crop,
        )

        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1) Haz de luz fría suave que respira sobre las facetas low-poly
            val luzX = w * (0.78f - 0.42f * destello)
            val luzY = h * (0.14f + 0.18f * respiro)
            drawRect(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFA8CBFF).copy(alpha = 0.095f * ap),
                        Color(0xFF5D88B8).copy(alpha = 0.035f * ap),
                        Color.Transparent,
                    ),
                    center = Offset(luzX, luzY),
                    radius = w * (0.85f + 0.15f * respiro),
                ),
            )

            // 2) Segundo reflejo sutil en la esquina inferior izquierda
            drawRect(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF7CA6D8).copy(alpha = 0.055f * ap),
                        Color.Transparent,
                    ),
                    center = Offset(w * (0.18f + 0.14f * destello), h * (0.84f - 0.10f * respiro)),
                    radius = w * 0.72f,
                ),
            )

            // 3) Constelación geométrica minimalista (nodos y aristas finas origami)
            val pts = Array(NODOS_FONDO.size) { i ->
                val n = NODOS_FONDO[i]
                val px = (n.x0 + n.ampX * sin(faseNodos * n.freqX + n.fase)) * w
                val py = (n.y0 + n.ampY * cos(faseNodos * n.freqY + n.fase * 0.8f)) * h
                Offset(px, py)
            }

            val maxDist = hypot(w, h) * 0.28f
            val lineaW = 0.75.dp.toPx()
            for (i in pts.indices) {
                val a = pts[i]
                for (j in i + 1 until pts.size) {
                    val b = pts[j]
                    val d = hypot(a.x - b.x, a.y - b.y)
                    if (d < maxDist) {
                        val fuerza = (1f - d / maxDist).pow(1.4f)
                        drawLine(
                            color = Color(0xFFDCEBFF).copy(alpha = fuerza * 0.18f * ap),
                            start = a,
                            end = b,
                            strokeWidth = lineaW,
                        )
                    }
                }
            }

            for (i in pts.indices) {
                val n = NODOS_FONDO[i]
                val p = pts[i]
                val pulso = 0.5f + 0.5f * sin(faseNodos * 2f + n.fase * 1.7f)
                val alfaNodo = (0.16f + 0.24f * pulso) * ap
                val rPx = n.radio.dp.toPx()
                if (n.rombo) {
                    val path = Path().apply {
                        moveTo(p.x, p.y - rPx * 1.35f)
                        lineTo(p.x + rPx * 1.35f, p.y)
                        lineTo(p.x, p.y + rPx * 1.35f)
                        lineTo(p.x - rPx * 1.35f, p.y)
                        close()
                    }
                    drawPath(path, Color(0xFFE8F2FF).copy(alpha = alfaNodo))
                } else {
                    drawCircle(
                        color = Color.White.copy(alpha = alfaNodo),
                        radius = rPx,
                        center = p,
                    )
                }
            }

            // 4) Viñeta suave arriba y abajo para mantener contraste perfecto del texto
            drawRect(
                Brush.verticalGradient(
                    0.0f to Color.Black.copy(alpha = 0.28f),
                    0.42f to Color.Transparent,
                    1.0f to Color.Black.copy(alpha = 0.42f),
                ),
            )
        }
    }
}
