package com.example.beannbite.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import com.example.beannbite.ui.theme.Espresso
import com.example.beannbite.ui.theme.Milk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class CupMood { Watching, EyesClosed, Peeking, Happy }

private val Coffee = Color(0xFFB87440)
private val Foam = Color(0xFFF3D9BD)

/**
 * A cup that fills with coffee as [fill] goes from 0 to 1 and follows typing with its eyes.
 * [lookX] and [lookY] run from -1 to 1. Purely decorative, so it is invisible to screen readers.
 */
@Composable
fun CupBuddy(fill: Float, lookX: Float, lookY: Float, mood: CupMood, modifier: Modifier = Modifier) {
    val gentle = spring<Float>(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow)
    val level by animateFloatAsState(fill, gentle, label = "level")
    val eyeX by animateFloatAsState(lookX, spring(stiffness = Spring.StiffnessMediumLow), label = "eyeX")
    val eyeY by animateFloatAsState(lookY, spring(stiffness = Spring.StiffnessMediumLow), label = "eyeY")
    val steam by animateFloatAsState(if (fill >= 1f) 1f else 0f, tween(600), label = "steam")
    val leftOpen by animateFloatAsState(
        if (mood == CupMood.EyesClosed || mood == CupMood.Peeking) 0f else 1f, tween(160), label = "left"
    )
    val rightOpen by animateFloatAsState(if (mood == CupMood.EyesClosed) 0f else 1f, tween(160), label = "right")

    val loop = rememberInfiniteTransition(label = "cup")
    val wave by loop.animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(2600, easing = LinearEasing)), "wave")
    val blinkClock by loop.animateFloat(0f, 1f, infiniteRepeatable(tween(4200, easing = LinearEasing)), "blink")
    val blink = if (blinkClock > 0.965f) 0.1f else 1f

    val hop = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    fun jump() = scope.launch {
        hop.animateTo(1f, tween(130))
        hop.animateTo(0f, spring(Spring.DampingRatioHighBouncy, Spring.StiffnessMedium))
    }
    LaunchedEffect(mood) {
        if (mood == CupMood.Happy) repeat(2) { jump(); delay(260) }
    }

    Canvas(
        modifier
            .pointerInput(Unit) { detectTapGestures { jump() } }
            .graphicsLayer {
                translationY = -hop.value * size.height * 0.1f
                rotationZ = hop.value * 5f
            }
    ) {
        val s = size.minDimension
        val line = s * 0.032f
        val body = Rect(s * 0.17f, s * 0.29f, s * 0.75f, s * 0.84f)
        val cup = Path().apply {
            addRoundRect(
                RoundRect(
                    body,
                    topLeft = CornerRadius(s * 0.05f), topRight = CornerRadius(s * 0.05f),
                    bottomLeft = CornerRadius(s * 0.2f), bottomRight = CornerRadius(s * 0.2f)
                )
            )
        }

        if (steam > 0f) drawSteam(s, body, wave, steam)

        // Handle and saucer
        drawArc(
            Milk, startAngle = -90f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(body.right - s * 0.09f, s * 0.38f), size = Size(s * 0.2f, s * 0.24f),
            style = Stroke(line * 1.3f, cap = StrokeCap.Round)
        )
        drawLine(Milk, Offset(s * 0.12f, s * 0.93f), Offset(s * 0.8f, s * 0.93f), line * 1.3f, StrokeCap.Round)

        // Glass, coffee and foam
        drawPath(cup, Espresso)
        drawPath(cup, Milk.copy(alpha = 0.14f))
        clipPath(cup) {
            val shown = level.coerceIn(0f, 1.1f)
            if (shown > 0.01f) {
                val top = body.bottom - shown * body.height * 0.86f
                drawPath(liquid(body, top - s * 0.035f, wave, s * 0.014f), Foam)
                drawPath(liquid(body, top + s * 0.025f, wave + 1f, s * 0.014f), Coffee)
            }
        }
        drawPath(cup, Milk, style = Stroke(line))

        // Face
        val eyeRow = s * 0.57f
        val happy = mood == CupMood.Happy
        drawEye(Offset(s * 0.36f, eyeRow), s, eyeX, eyeY, leftOpen * blink, happy)
        drawEye(Offset(s * 0.56f, eyeRow), s, eyeX, eyeY, rightOpen * blink, happy)
        val smile = s * if (happy) 0.14f else 0.09f
        drawArc(
            Milk, startAngle = 20f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(s * 0.46f - smile / 2, s * 0.64f), size = Size(smile, smile * 0.75f),
            style = Stroke(line * 0.8f, cap = StrokeCap.Round)
        )
    }
}

private fun liquid(body: Rect, top: Float, phase: Float, height: Float) = Path().apply {
    moveTo(body.left, body.bottom)
    val steps = 24
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        lineTo(body.left + body.width * t, top + sin(phase + t * 2 * PI.toFloat()) * height)
    }
    lineTo(body.right, body.bottom)
    close()
}

private fun DrawScope.drawEye(center: Offset, s: Float, lookX: Float, lookY: Float, open: Float, happy: Boolean) {
    val r = s * 0.068f
    if (happy || open < 0.25f) {
        // Closed eyes curve down; happy eyes curve up
        drawArc(
            Milk, startAngle = if (happy) 200f else 20f, sweepAngle = 140f, useCenter = false,
            topLeft = center - Offset(r, r * 0.7f), size = Size(r * 2, r * 1.5f),
            style = Stroke(s * 0.026f, cap = StrokeCap.Round)
        )
        return
    }
    drawOval(Milk, center - Offset(r, r * open), Size(r * 2, r * 2 * open))
    val pupil = r * 0.52f
    drawOval(
        Espresso,
        center + Offset(lookX * r * 0.42f - pupil, lookY * r * 0.42f * open - pupil * open),
        Size(pupil * 2, pupil * 2 * open)
    )
}

private fun DrawScope.drawSteam(s: Float, body: Rect, phase: Float, amount: Float) {
    listOf(0.3f, 0.5f, 0.7f).forEachIndexed { index, at ->
        val x = body.left + body.width * at
        val path = Path()
        for (i in 0..12) {
            val t = i / 12f
            val px = x + sin(phase + index + t * 5f) * s * 0.018f
            val py = body.top - s * 0.05f - t * s * 0.17f * amount
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, Milk.copy(alpha = 0.55f * amount), style = Stroke(s * 0.022f, cap = StrokeCap.Round))
    }
}
