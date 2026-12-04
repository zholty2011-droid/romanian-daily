package com.aistudio.romaniandaily.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aistudio.romaniandaily.data.model.PetAccessory
import com.aistudio.romaniandaily.data.model.PetMood
import com.aistudio.romaniandaily.data.model.PetSpecies
import com.aistudio.romaniandaily.data.model.PetStage
import com.aistudio.romaniandaily.ui.theme.FlagBlue
import com.aistudio.romaniandaily.ui.theme.FlagRed
import com.aistudio.romaniandaily.ui.theme.FlagYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PetArtwork(
    species: PetSpecies,
    stage: PetStage,
    mood: PetMood,
    accessory: PetAccessory = PetAccessory.NONE,
    isSleeping: Boolean = false,
    reactionTrigger: Int = 0,
    onTapPet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pet_idle")
    val breath by infiniteTransition.animateFloat(
        initialValue = -0.025f,
        targetValue = 0.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSleeping) 2100 else 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val sparklePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle"
    )
    val blinkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    val bounceAnim = remember { Animatable(0f) }
    val heartProgress = remember { Animatable(1f) }
    LaunchedEffect(reactionTrigger) {
        if (reactionTrigger > 0) {
            bounceAnim.snapTo(0f)
            heartProgress.snapTo(0f)
            bounceAnim.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 520
                    0f at 0
                    -1f at 160
                    0.35f at 330
                    0f at 520
                }
            )
            heartProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
        }
    }

    val isBlinking = isSleeping || mood == PetMood.SLEEPY || (blinkCycle > 0.92f)

    val baseMod = if (onTapPet != null) {
        modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onTapPet
        )
    } else {
        modifier
    }

    Box(modifier = baseMod, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val minDim = minOf(w, h)
            val s = minDim * 0.34f * stage.scaleFactor

            val bobOffset = breath * minDim * 0.4f + bounceAnim.value * minDim * 0.09f
            val cx = w * 0.5f
            val cy = h * 0.55f + bobOffset

            // Legendary / Master aura
            if (stage.minLevel >= PetStage.MASTER.minLevel) {
                val auraAlpha = if (stage == PetStage.LEGEND) 0.24f else 0.14f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlagYellow.copy(alpha = auraAlpha), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = s * 1.95f
                    ),
                    center = Offset(cx, cy),
                    radius = s * 1.95f
                )
            }

            // Ground shadow
            drawOval(
                color = Color.Black.copy(alpha = 0.11f),
                topLeft = Offset(cx - s * 0.85f, h * 0.84f),
                size = Size(s * 1.7f, s * 0.26f)
            )

            // Draw chosen species
            when (species) {
                PetSpecies.URSULET -> drawBear(cx, cy, s, mood, isBlinking, breath, stage)
                PetSpecies.VULPITA -> drawFox(cx, cy, s, mood, isBlinking, breath, sparklePhase)
                PetSpecies.PISICUTA -> drawCat(cx, cy, s, mood, isBlinking, breath, sparklePhase)
                PetSpecies.LUPUSOR -> drawWolf(cx, cy, s, mood, isBlinking, breath, sparklePhase)
            }

            // Draw accessory
            drawAccessory(accessory, cx, cy, s)

            // Floating sparkles for Legend/Ecstatic
            if (stage == PetStage.LEGEND || mood == PetMood.ECSTATIC) {
                for (i in 0 until 4) {
                    val ang = sparklePhase + i * (PI.toFloat() / 2f)
                    val sx = cx + cos(ang) * s * 1.38f
                    val sy = cy - s * 0.25f + sin(ang * 1.5f) * s * 0.35f
                    drawSparkle(Offset(sx, sy), s * 0.13f, FlagYellow)
                }
            }

            // Reaction hearts when tapped/fed/petted
            if (reactionTrigger > 0 && heartProgress.value < 1f) {
                val p = heartProgress.value
                val alpha = (1f - p).coerceIn(0f, 1f)
                val rise = p * s * 1.25f
                drawHeart(Offset(cx - s * 0.65f, cy - s * 0.9f - rise), s * 0.22f, Color(0xFFE53935).copy(alpha = alpha))
                drawHeart(Offset(cx + s * 0.72f, cy - s * 1.05f - rise * 1.15f), s * 0.18f, Color(0xFFFF6F91).copy(alpha = alpha))
                drawHeart(Offset(cx, cy - s * 1.3f - rise * 0.9f), s * 0.20f, FlagYellow.copy(alpha = alpha))
            }

            // Sleeping Zzz
            if (isSleeping) {
                val zOffset = ((sparklePhase / (2f * PI.toFloat())) * s * 0.55f)
                val zAlpha = (1f - (sparklePhase / (2f * PI.toFloat()))).coerceIn(0.2f, 1f)
                drawZMark(Offset(cx + s * 0.85f, cy - s * 0.95f - zOffset), s * 0.18f, Color(0xFF5C6BC0).copy(alpha = zAlpha))
                drawZMark(Offset(cx + s * 1.12f, cy - s * 1.25f - zOffset), s * 0.13f, Color(0xFF5C6BC0).copy(alpha = zAlpha * 0.8f))
            }
        }
    }
}

@Composable
fun PetMiniAvatar(
    species: PetSpecies,
    stage: PetStage,
    mood: PetMood,
    accessory: PetAccessory = PetAccessory.NONE,
    size: Dp = 68.dp,
    modifier: Modifier = Modifier
) {
    PetArtwork(
        species = species,
        stage = stage,
        mood = mood,
        accessory = accessory,
        modifier = modifier.size(size)
    )
}

private fun DrawScope.drawBear(
    cx: Float,
    cy: Float,
    s: Float,
    mood: PetMood,
    isBlinking: Boolean,
    breath: Float,
    stage: PetStage
) {
    val furMain = Color(0xFF9C6644)
    val furDark = Color(0xFF7F5539)
    val furLight = Color(0xFFE6CCB2)

    // Ears
    drawCircle(furDark, radius = s * 0.34f, center = Offset(cx - s * 0.68f, cy - s * 0.84f))
    drawCircle(furLight, radius = s * 0.19f, center = Offset(cx - s * 0.68f, cy - s * 0.84f))
    drawCircle(furDark, radius = s * 0.34f, center = Offset(cx + s * 0.68f, cy - s * 0.84f))
    drawCircle(furLight, radius = s * 0.19f, center = Offset(cx + s * 0.68f, cy - s * 0.84f))

    // Chubby body
    drawOval(
        color = furDark,
        topLeft = Offset(cx - s * 0.72f, cy + s * 0.15f),
        size = Size(s * 1.44f, s * 1.05f * (1f + breath * 0.5f))
    )
    drawOval(
        color = furLight,
        topLeft = Offset(cx - s * 0.44f, cy + s * 0.34f),
        size = Size(s * 0.88f, s * 0.70f)
    )

    // Paws
    drawCircle(furDark, radius = s * 0.22f, center = Offset(cx - s * 0.72f, cy + s * 0.54f))
    drawCircle(furDark, radius = s * 0.22f, center = Offset(cx + s * 0.72f, cy + s * 0.54f))
    drawCircle(furDark, radius = s * 0.24f, center = Offset(cx - s * 0.38f, cy + s * 1.08f))
    drawCircle(furDark, radius = s * 0.24f, center = Offset(cx + s * 0.38f, cy + s * 1.08f))

    // Head
    drawCircle(furMain, radius = s * 0.86f, center = Offset(cx, cy - s * 0.22f))

    // Snout
    drawOval(
        color = furLight,
        topLeft = Offset(cx - s * 0.36f, cy - s * 0.18f),
        size = Size(s * 0.72f, s * 0.50f)
    )

    // Eyes, cheeks, nose & mouth
    drawFaceDetails(cx, cy - s * 0.22f, s, mood, isBlinking, noseColor = Color(0xFF2D1E17), cheekColor = Color(0xFFFF8A80))

    // Tiny cub bow on higher stages if no medal
    if (stage.minLevel >= 3) {
        drawCircle(FlagYellow, radius = s * 0.08f, center = Offset(cx, cy + s * 0.58f))
    }
}

private fun DrawScope.drawFox(
    cx: Float,
    cy: Float,
    s: Float,
    mood: PetMood,
    isBlinking: Boolean,
    breath: Float,
    phase: Float
) {
    val orange = Color(0xFFE06D2B)
    val orangeDark = Color(0xFFB84C14)
    val cream = Color(0xFFFFF3E0)

    // Fluffy tail waving
    val tailSwing = sin(phase) * s * 0.10f
    val tailPath = Path().apply {
        moveTo(cx + s * 0.45f, cy + s * 0.85f)
        cubicTo(
            cx + s * 1.35f + tailSwing, cy + s * 0.65f,
            cx + s * 1.45f + tailSwing, cy - s * 0.05f,
            cx + s * 0.90f + tailSwing, cy + s * 0.15f
        )
        cubicTo(
            cx + s * 0.65f, cy + s * 0.35f,
            cx + s * 0.55f, cy + s * 0.65f,
            cx + s * 0.45f, cy + s * 0.85f
        )
        close()
    }
    drawPath(tailPath, orange)
    drawCircle(cream, radius = s * 0.22f, center = Offset(cx + s * 1.04f + tailSwing, cy + s * 0.16f))

    // Pointy Ears
    val leftEar = Path().apply {
        moveTo(cx - s * 0.78f, cy - s * 0.45f)
        lineTo(cx - s * 0.66f, cy - s * 1.24f)
        lineTo(cx - s * 0.18f, cy - s * 0.78f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + s * 0.78f, cy - s * 0.45f)
        lineTo(cx + s * 0.66f, cy - s * 1.24f)
        lineTo(cx + s * 0.18f, cy - s * 0.78f)
        close()
    }
    drawPath(leftEar, orangeDark)
    drawPath(rightEar, orangeDark)

    val leftInner = Path().apply {
        moveTo(cx - s * 0.66f, cy - s * 0.56f)
        lineTo(cx - s * 0.60f, cy - s * 1.05f)
        lineTo(cx - s * 0.30f, cy - s * 0.76f)
        close()
    }
    val rightInner = Path().apply {
        moveTo(cx + s * 0.66f, cy - s * 0.56f)
        lineTo(cx + s * 0.60f, cy - s * 1.05f)
        lineTo(cx + s * 0.30f, cy - s * 0.76f)
        close()
    }
    drawPath(leftInner, cream)
    drawPath(rightInner, cream)

    // Body
    drawOval(
        color = orange,
        topLeft = Offset(cx - s * 0.64f, cy + s * 0.16f),
        size = Size(s * 1.28f, s * 1.02f * (1f + breath * 0.4f))
    )
    drawOval(
        color = cream,
        topLeft = Offset(cx - s * 0.36f, cy + s * 0.32f),
        size = Size(s * 0.72f, s * 0.70f)
    )
    drawCircle(orangeDark, radius = s * 0.20f, center = Offset(cx - s * 0.36f, cy + s * 1.08f))
    drawCircle(orangeDark, radius = s * 0.20f, center = Offset(cx + s * 0.36f, cy + s * 1.08f))

    // Head
    drawOval(
        color = orange,
        topLeft = Offset(cx - s * 0.88f, cy - s * 0.98f),
        size = Size(s * 1.76f, s * 1.48f)
    )
    // White cheeks
    drawOval(
        color = cream,
        topLeft = Offset(cx - s * 0.84f, cy - s * 0.34f),
        size = Size(s * 0.88f, s * 0.76f)
    )
    drawOval(
        color = cream,
        topLeft = Offset(cx - s * 0.04f, cy - s * 0.34f),
        size = Size(s * 0.88f, s * 0.76f)
    )

    drawFaceDetails(cx, cy - s * 0.24f, s, mood, isBlinking, noseColor = Color(0xFF212121), cheekColor = Color(0xFFFF8A65))
}

private fun DrawScope.drawCat(
    cx: Float,
    cy: Float,
    s: Float,
    mood: PetMood,
    isBlinking: Boolean,
    breath: Float,
    phase: Float
) {
    val creamBody = Color(0xFFF6E7D8)
    val stripeColor = Color(0xFFD9B89C)
    val pinkInner = Color(0xFFFFB3C6)

    // Curled tail
    val tailTipX = cx + s * 0.96f + cos(phase) * s * 0.08f
    val tailTipY = cy + s * 0.26f + sin(phase) * s * 0.08f
    drawLine(
        color = stripeColor,
        start = Offset(cx + s * 0.54f, cy + s * 0.88f),
        end = Offset(tailTipX, tailTipY),
        strokeWidth = s * 0.22f,
        cap = StrokeCap.Round
    )

    // Ears
    val leftEar = Path().apply {
        moveTo(cx - s * 0.76f, cy - s * 0.44f)
        lineTo(cx - s * 0.64f, cy - s * 1.18f)
        lineTo(cx - s * 0.16f, cy - s * 0.78f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + s * 0.76f, cy - s * 0.44f)
        lineTo(cx + s * 0.64f, cy - s * 1.18f)
        lineTo(cx + s * 0.16f, cy - s * 0.78f)
        close()
    }
    drawPath(leftEar, creamBody)
    drawPath(rightEar, creamBody)

    val leftPink = Path().apply {
        moveTo(cx - s * 0.65f, cy - s * 0.56f)
        lineTo(cx - s * 0.58f, cy - s * 1.00f)
        lineTo(cx - s * 0.28f, cy - s * 0.74f)
        close()
    }
    val rightPink = Path().apply {
        moveTo(cx + s * 0.65f, cy - s * 0.56f)
        lineTo(cx + s * 0.58f, cy - s * 1.00f)
        lineTo(cx + s * 0.28f, cy - s * 0.74f)
        close()
    }
    drawPath(leftPink, pinkInner)
    drawPath(rightPink, pinkInner)

    // Body
    drawOval(
        color = creamBody,
        topLeft = Offset(cx - s * 0.64f, cy + s * 0.18f),
        size = Size(s * 1.28f, s * 0.98f * (1f + breath * 0.4f))
    )
    drawCircle(stripeColor, radius = s * 0.20f, center = Offset(cx - s * 0.34f, cy + s * 1.06f))
    drawCircle(stripeColor, radius = s * 0.20f, center = Offset(cx + s * 0.34f, cy + s * 1.06f))

    // Head
    drawCircle(creamBody, radius = s * 0.84f, center = Offset(cx, cy - s * 0.22f))

    // Forehead tabby stripes
    for (dx in listOf(-0.16f, 0f, 0.16f)) {
        drawLine(
            color = stripeColor,
            start = Offset(cx + s * dx, cy - s * 0.96f),
            end = Offset(cx + s * dx, cy - s * 0.72f),
            strokeWidth = s * 0.08f,
            cap = StrokeCap.Round
        )
    }

    drawFaceDetails(cx, cy - s * 0.22f, s, mood, isBlinking, noseColor = Color(0xFFFF758F), cheekColor = Color(0xFFFFB3C6))

    // Whiskers
    val whiskerColor = Color(0xFF7D6E63)
    for (dy in listOf(-0.02f, 0.10f)) {
        drawLine(whiskerColor, Offset(cx - s * 0.44f, cy - s * (0.08f - dy)), Offset(cx - s * 0.94f, cy - s * (0.14f - dy * 1.4f)), s * 0.03f, StrokeCap.Round)
        drawLine(whiskerColor, Offset(cx + s * 0.44f, cy - s * (0.08f - dy)), Offset(cx + s * 0.94f, cy - s * (0.14f - dy * 1.4f)), s * 0.03f, StrokeCap.Round)
    }
}

private fun DrawScope.drawWolf(
    cx: Float,
    cy: Float,
    s: Float,
    mood: PetMood,
    isBlinking: Boolean,
    breath: Float,
    phase: Float
) {
    val slate = Color(0xFF738290)
    val slateDark = Color(0xFF4A5764)
    val silver = Color(0xFFE4E9EF)

    // Bushy wolf tail
    val wag = sin(phase) * s * 0.08f
    drawOval(
        color = slateDark,
        topLeft = Offset(cx + s * 0.48f + wag, cy + s * 0.30f),
        size = Size(s * 0.85f, s * 0.56f)
    )
    drawCircle(silver, radius = s * 0.18f, center = Offset(cx + s * 1.22f + wag, cy + s * 0.56f))

    // Tall Ears
    val leftEar = Path().apply {
        moveTo(cx - s * 0.76f, cy - s * 0.42f)
        lineTo(cx - s * 0.62f, cy - s * 1.28f)
        lineTo(cx - s * 0.14f, cy - s * 0.78f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + s * 0.76f, cy - s * 0.42f)
        lineTo(cx + s * 0.62f, cy - s * 1.28f)
        lineTo(cx + s * 0.14f, cy - s * 0.78f)
        close()
    }
    drawPath(leftEar, slateDark)
    drawPath(rightEar, slateDark)

    // Body + chest ruff
    drawOval(
        color = slate,
        topLeft = Offset(cx - s * 0.68f, cy + s * 0.15f),
        size = Size(s * 1.36f, s * 1.04f * (1f + breath * 0.4f))
    )
    drawOval(
        color = silver,
        topLeft = Offset(cx - s * 0.42f, cy + s * 0.32f),
        size = Size(s * 0.84f, s * 0.68f)
    )
    drawCircle(slateDark, radius = s * 0.22f, center = Offset(cx - s * 0.36f, cy + s * 1.08f))
    drawCircle(slateDark, radius = s * 0.22f, center = Offset(cx + s * 0.36f, cy + s * 1.08f))

    // Head
    drawCircle(slate, radius = s * 0.84f, center = Offset(cx, cy - s * 0.22f))
    // Silver mask/muzzle
    drawOval(
        color = silver,
        topLeft = Offset(cx - s * 0.56f, cy - s * 0.24f),
        size = Size(s * 1.12f, s * 0.68f)
    )

    drawFaceDetails(cx, cy - s * 0.22f, s, mood, isBlinking, noseColor = Color(0xFF1F2937), cheekColor = Color(0xFFFF8A80))
}

private fun DrawScope.drawFaceDetails(
    cx: Float,
    headCy: Float,
    s: Float,
    mood: PetMood,
    isBlinking: Boolean,
    noseColor: Color,
    cheekColor: Color
) {
    val eyeY = headCy - s * 0.08f
    val eyeOffsetX = s * 0.32f
    val eyeRadius = s * 0.12f

    // Cheeks
    drawOval(
        color = cheekColor.copy(alpha = 0.42f),
        topLeft = Offset(cx - s * 0.60f, headCy + s * 0.06f),
        size = Size(s * 0.26f, s * 0.16f)
    )
    drawOval(
        color = cheekColor.copy(alpha = 0.42f),
        topLeft = Offset(cx + s * 0.34f, headCy + s * 0.06f),
        size = Size(s * 0.26f, s * 0.16f)
    )

    // Eyes
    if (isBlinking) {
        drawArc(
            color = Color(0xFF1E1E24),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.4f),
            size = Size(eyeRadius * 2f, eyeRadius * 1.2f),
            style = Stroke(width = s * 0.06f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF1E1E24),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.4f),
            size = Size(eyeRadius * 2f, eyeRadius * 1.2f),
            style = Stroke(width = s * 0.06f, cap = StrokeCap.Round)
        )
    } else if (mood == PetMood.ECSTATIC) {
        // Happy inverted arcs
        drawArc(
            color = Color(0xFF1E1E24),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.5f),
            size = Size(eyeRadius * 2f, eyeRadius * 1.4f),
            style = Stroke(width = s * 0.07f, cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF1E1E24),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx + eyeOffsetX - eyeRadius, eyeY - eyeRadius * 0.5f),
            size = Size(eyeRadius * 2f, eyeRadius * 1.4f),
            style = Stroke(width = s * 0.07f, cap = StrokeCap.Round)
        )
    } else {
        drawCircle(Color(0xFF1A1A22), radius = eyeRadius, center = Offset(cx - eyeOffsetX, eyeY))
        drawCircle(Color(0xFF1A1A22), radius = eyeRadius, center = Offset(cx + eyeOffsetX, eyeY))
        // Eye highlights
        drawCircle(Color.White, radius = eyeRadius * 0.36f, center = Offset(cx - eyeOffsetX - eyeRadius * 0.28f, eyeY - eyeRadius * 0.3f))
        drawCircle(Color.White, radius = eyeRadius * 0.36f, center = Offset(cx + eyeOffsetX - eyeRadius * 0.28f, eyeY - eyeRadius * 0.3f))
    }

    // Nose
    drawOval(
        color = noseColor,
        topLeft = Offset(cx - s * 0.11f, headCy + s * 0.06f),
        size = Size(s * 0.22f, s * 0.15f)
    )

    // Mouth based on mood
    val mouthY = headCy + s * 0.22f
    when (mood) {
        PetMood.HUNGRY, PetMood.SAD -> {
            drawArc(
                color = Color(0xFF2B211B),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.16f, mouthY),
                size = Size(s * 0.32f, s * 0.18f),
                style = Stroke(width = s * 0.055f, cap = StrokeCap.Round)
            )
        }
        PetMood.SLEEPY -> {
            drawCircle(
                color = Color(0xFF2B211B),
                radius = s * 0.06f,
                center = Offset(cx, mouthY + s * 0.08f)
            )
        }
        PetMood.ECSTATIC -> {
            drawArc(
                color = Color(0xFFD84357),
                startAngle = 10f,
                sweepAngle = 160f,
                useCenter = true,
                topLeft = Offset(cx - s * 0.20f, mouthY - s * 0.02f),
                size = Size(s * 0.40f, s * 0.26f)
            )
        }
        PetMood.HAPPY -> {
            drawArc(
                color = Color(0xFF2B211B),
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(cx - s * 0.18f, mouthY - s * 0.04f),
                size = Size(s * 0.36f, s * 0.20f),
                style = Stroke(width = s * 0.055f, cap = StrokeCap.Round)
            )
        }
    }
}

private fun DrawScope.drawAccessory(accessory: PetAccessory, cx: Float, cy: Float, s: Float) {
    when (accessory) {
        PetAccessory.NONE -> Unit
        PetAccessory.SCARF -> {
            // Tricolor Romanian scarf around neck
            val neckY = cy + s * 0.42f
            drawRoundRect(
                color = FlagBlue,
                topLeft = Offset(cx - s * 0.56f, neckY),
                size = Size(s * 0.38f, s * 0.22f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
            drawRoundRect(
                color = FlagYellow,
                topLeft = Offset(cx - s * 0.20f, neckY),
                size = Size(s * 0.40f, s * 0.22f),
                cornerRadius = CornerRadius(s * 0.04f)
            )
            drawRoundRect(
                color = FlagRed,
                topLeft = Offset(cx + s * 0.18f, neckY),
                size = Size(s * 0.38f, s * 0.22f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
            // Hanging scarf tail
            drawRoundRect(
                color = FlagRed,
                topLeft = Offset(cx + s * 0.22f, neckY + s * 0.14f),
                size = Size(s * 0.22f, s * 0.38f),
                cornerRadius = CornerRadius(s * 0.08f)
            )
        }
        PetAccessory.HAT -> {
            // Traditional Carpathian clop hat
            val hatY = cy - s * 1.02f
            drawOval(
                color = Color(0xFF2B2623),
                topLeft = Offset(cx - s * 0.68f, hatY),
                size = Size(s * 1.36f, s * 0.28f)
            )
            drawRoundRect(
                color = Color(0xFF3E3733),
                topLeft = Offset(cx - s * 0.40f, hatY - s * 0.38f),
                size = Size(s * 0.80f, s * 0.46f),
                cornerRadius = CornerRadius(s * 0.16f)
            )
            drawRoundRect(
                color = FlagYellow,
                topLeft = Offset(cx - s * 0.40f, hatY - s * 0.06f),
                size = Size(s * 0.80f, s * 0.10f),
                cornerRadius = CornerRadius(s * 0.04f)
            )
        }
        PetAccessory.MEDAL -> {
            val neckY = cy + s * 0.48f
            drawLine(
                color = FlagBlue,
                start = Offset(cx - s * 0.36f, neckY - s * 0.08f),
                end = Offset(cx, neckY + s * 0.24f),
                strokeWidth = s * 0.08f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = FlagRed,
                start = Offset(cx + s * 0.36f, neckY - s * 0.08f),
                end = Offset(cx, neckY + s * 0.24f),
                strokeWidth = s * 0.08f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = FlagYellow,
                radius = s * 0.18f,
                center = Offset(cx, neckY + s * 0.30f)
            )
            drawCircle(
                color = Color(0xFFB7791F),
                radius = s * 0.18f,
                center = Offset(cx, neckY + s * 0.30f),
                style = Stroke(width = s * 0.03f)
            )
        }
        PetAccessory.CROWN -> {
            val topY = cy - s * 1.02f
            val crownPath = Path().apply {
                moveTo(cx - s * 0.44f, topY)
                lineTo(cx - s * 0.50f, topY - s * 0.44f)
                lineTo(cx - s * 0.20f, topY - s * 0.18f)
                lineTo(cx, topY - s * 0.54f)
                lineTo(cx + s * 0.20f, topY - s * 0.18f)
                lineTo(cx + s * 0.50f, topY - s * 0.44f)
                lineTo(cx + s * 0.44f, topY)
                close()
            }
            drawPath(crownPath, FlagYellow)
            drawCircle(FlagRed, radius = s * 0.07f, center = Offset(cx, topY - s * 0.22f))
            drawCircle(FlagBlue, radius = s * 0.055f, center = Offset(cx - s * 0.26f, topY - s * 0.12f))
            drawCircle(FlagBlue, radius = s * 0.055f, center = Offset(cx + s * 0.26f, topY - s * 0.12f))
        }
    }
}

private fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.45f)
        cubicTo(
            center.x - size * 0.9f, center.y - size * 0.15f,
            center.x - size * 0.45f, center.y - size * 0.85f,
            center.x, center.y - size * 0.25f
        )
        cubicTo(
            center.x + size * 0.45f, center.y - size * 0.85f,
            center.x + size * 0.9f, center.y - size * 0.15f,
            center.x, center.y + size * 0.45f
        )
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    drawLine(color, Offset(center.x - r, center.y), Offset(center.x + r, center.y), r * 0.28f, StrokeCap.Round)
    drawLine(color, Offset(center.x, center.y - r), Offset(center.x, center.y + r), r * 0.28f, StrokeCap.Round)
}

private fun DrawScope.drawZMark(topLeft: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(topLeft.x, topLeft.y)
        lineTo(topLeft.x + size, topLeft.y)
        lineTo(topLeft.x, topLeft.y + size)
        lineTo(topLeft.x + size, topLeft.y + size)
    }
    drawPath(path, color, style = Stroke(width = size * 0.22f, cap = StrokeCap.Round))
}
