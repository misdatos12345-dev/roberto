package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.data.BlackHoleVisualType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private data class StarDot(val xFrac: Float, val yFrac: Float, val radiusPx: Float, val alpha: Float)

private val BackgroundStars = listOf(
    StarDot(0.08f, 0.16f, 2.2f, 0.55f),
    StarDot(0.19f, 0.78f, 1.8f, 0.40f),
    StarDot(0.28f, 0.22f, 1.5f, 0.35f),
    StarDot(0.74f, 0.14f, 2.4f, 0.60f),
    StarDot(0.86f, 0.28f, 1.7f, 0.42f),
    StarDot(0.91f, 0.74f, 2.1f, 0.50f),
    StarDot(0.14f, 0.48f, 1.4f, 0.30f),
    StarDot(0.66f, 0.85f, 1.9f, 0.45f),
    StarDot(0.41f, 0.11f, 1.6f, 0.38f),
    StarDot(0.82f, 0.56f, 1.5f, 0.35f),
    StarDot(0.32f, 0.88f, 2.0f, 0.48f),
    StarDot(0.57f, 0.19f, 1.4f, 0.32f)
)

@Composable
fun BlackHoleCanvas(
    visualType: BlackHoleVisualType,
    compressionProgress: Float,
    proximityToHorizon: Float,
    description: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "black_hole_motion")
    val orbitPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_phase"
    )
    val pulsePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_phase"
    )
    val clockPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "clock_phase"
    )

    val gold = MaterialTheme.colorScheme.primary
    val orange = MaterialTheme.colorScheme.secondary
    val starBlue = MaterialTheme.colorScheme.tertiary
    val starWhite = MaterialTheme.colorScheme.onSurface
    val voidCore = MaterialTheme.colorScheme.background
    val ringLine = MaterialTheme.colorScheme.outline

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = description }
    ) {
        drawBackdrop(voidCore, gold, starWhite)

        when (visualType) {
            BlackHoleVisualType.GRAVITY_AND_LIGHT -> {
                drawGravityAndLight(orbitPhase, voidCore, gold, orange, starWhite)
            }
            BlackHoleVisualType.SINGULARITY_AND_MASS -> {
                drawSingularityAndMass(pulsePhase, voidCore, gold, orange, starWhite)
            }
            BlackHoleVisualType.EVENT_HORIZON -> {
                drawEventHorizon(orbitPhase, voidCore, gold, starBlue, starWhite)
            }
            BlackHoleVisualType.STELLAR_COMPRESSION -> {
                drawStellarCompression(compressionProgress, pulsePhase, voidCore, gold, orange, starBlue, starWhite)
            }
            BlackHoleVisualType.ACCRETION_DISK -> {
                drawAccretionDisk(orbitPhase, voidCore, gold, orange, starWhite)
            }
            BlackHoleVisualType.TIDAL_STRETCHING -> {
                drawTidalStretching(proximityToHorizon, voidCore, gold, orange, starBlue, starWhite)
            }
            BlackHoleVisualType.TIME_DILATION -> {
                drawTimeDilation(proximityToHorizon, clockPhase, voidCore, gold, starBlue, starWhite, ringLine)
            }
            BlackHoleVisualType.SCIENTIFIC_DETECTION -> {
                drawScientificDetection(orbitPhase, voidCore, gold, orange, starBlue, starWhite)
            }
        }
    }
}

private fun DrawScope.drawBackdrop(voidCore: Color, gold: Color, starWhite: Color) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val maxDim = min(size.width, size.height)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(gold.copy(alpha = 0.09f), voidCore),
            center = center,
            radius = maxDim * 0.85f
        )
    )
    BackgroundStars.forEach { star ->
        drawCircle(
            color = starWhite.copy(alpha = star.alpha),
            radius = star.radiusPx,
            center = Offset(size.width * star.xFrac, size.height * star.yFrac)
        )
    }
}

private fun DrawScope.drawGravityAndLight(
    phase: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)
    val horizonRadius = minDim * 0.22f

    // Subtle gravitational wells
    for (i in 1..3) {
        val r = horizonRadius * (1f + i * 0.55f)
        drawCircle(
            color = gold.copy(alpha = 0.16f / i),
            radius = r,
            center = center,
            style = Stroke(width = 1.5f)
        )
    }

    // Animated inward light rays curving into the horizon
    val rayCount = 8
    for (i in 0 until rayCount) {
        val baseAngle = (i * 2.0 * PI / rayCount)
        val progress = (phase + i * 0.125f) % 1f
        val startR = minDim * 0.48f
        val endR = horizonRadius * 1.02f
        val currentR = startR - (startR - endR) * progress

        val angleShift = progress * 0.45
        val px = center.x + (currentR * cos(baseAngle + angleShift)).toFloat()
        val py = center.y + (currentR * sin(baseAngle + angleShift)).toFloat()

        val tailR = (currentR + minDim * 0.08f).coerceAtMost(startR)
        val tailAngle = baseAngle + (progress - 0.12f).coerceAtLeast(0f) * 0.45
        val tx = center.x + (tailR * cos(tailAngle)).toFloat()
        val ty = center.y + (tailR * sin(tailAngle)).toFloat()

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(gold.copy(alpha = 0f), starWhite.copy(alpha = 0.9f)),
                start = Offset(tx, ty),
                end = Offset(px, py)
            ),
            start = Offset(tx, ty),
            end = Offset(px, py),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = starWhite,
            radius = 3.5f,
            center = Offset(px, py)
        )
    }

    drawCoreWithHalo(center, horizonRadius, voidCore, gold, orange)
}

private fun DrawScope.drawSingularityAndMass(
    pulse: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)
    val outerRadius = minDim * 0.34f

    // Transparent cutaway of the black hole showing the central singularity
    drawCircle(
        color = voidCore.copy(alpha = 0.88f),
        radius = outerRadius,
        center = center
    )
    drawCircle(
        color = gold.copy(alpha = 0.45f),
        radius = outerRadius,
        center = center,
        style = Stroke(
            width = 2.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )
    )

    // Concentric mass compression rings converging on center
    for (i in 1..4) {
        val ratio = (i / 4f) * (0.95f - pulse * 0.12f)
        drawCircle(
            color = orange.copy(alpha = 0.15f + (4 - i) * 0.12f),
            radius = outerRadius * ratio,
            center = center,
            style = Stroke(width = 2f)
        )
    }

    // Inward arrows pointing to singularity
    for (k in 0 until 6) {
        val angle = k * PI / 3.0
        val outerPt = Offset(
            center.x + (outerRadius * 0.82f * cos(angle)).toFloat(),
            center.y + (outerRadius * 0.82f * sin(angle)).toFloat()
        )
        val innerPt = Offset(
            center.x + (outerRadius * 0.25f * cos(angle)).toFloat(),
            center.y + (outerRadius * 0.25f * sin(angle)).toFloat()
        )
        drawLine(
            color = gold.copy(alpha = 0.6f),
            start = outerPt,
            end = innerPt,
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
    }

    // Central glowing singularity point
    val glowRadius = minDim * (0.06f + pulse * 0.025f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(starWhite, gold, orange.copy(alpha = 0f)),
            center = center,
            radius = glowRadius * 2.2f
        ),
        radius = glowRadius * 2.2f,
        center = center
    )
    drawCircle(
        color = starWhite,
        radius = minDim * 0.026f,
        center = center
    )
}

private fun DrawScope.drawEventHorizon(
    phase: Float,
    voidCore: Color,
    gold: Color,
    starBlue: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)
    val horizonRadius = minDim * 0.25f

    // Event horizon shaded zone
    drawCircle(color = voidCore, radius = horizonRadius, center = center)
    drawCircle(
        color = gold,
        radius = horizonRadius,
        center = center,
        style = Stroke(
            width = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), phase * 52f)
        )
    )

    // Central singularity dot
    drawCircle(color = gold.copy(alpha = 0.7f), radius = 5f, center = center)

    // Safe passing trajectory outside the horizon
    val safePath = Path().apply {
        moveTo(size.width * 0.08f, size.height * 0.22f)
        quadraticTo(
            size.width * 0.5f,
            size.height * 0.14f,
            size.width * 0.92f,
            size.height * 0.26f
        )
    }
    drawPath(
        path = safePath,
        color = starBlue.copy(alpha = 0.65f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
    // Moving dot along safe path
    val t = phase
    val safeX = (1 - t) * (1 - t) * (size.width * 0.08f) +
        2 * (1 - t) * t * (size.width * 0.5f) +
        t * t * (size.width * 0.92f)
    val safeY = (1 - t) * (1 - t) * (size.height * 0.22f) +
        2 * (1 - t) * t * (size.height * 0.14f) +
        t * t * (size.height * 0.26f)
    drawCircle(color = starBlue, radius = 6f, center = Offset(safeX, safeY))

    // Captured trajectory crossing horizon and staying trapped inside
    val trapPath = Path().apply {
        moveTo(size.width * 0.10f, size.height * 0.74f)
        quadraticTo(
            size.width * 0.34f,
            size.height * 0.68f,
            center.x,
            center.y
        )
    }
    drawPath(
        path = trapPath,
        color = gold.copy(alpha = 0.75f),
        style = Stroke(width = 3f, cap = StrokeCap.Round)
    )
    val trapX = (1 - t) * (1 - t) * (size.width * 0.10f) +
        2 * (1 - t) * t * (size.width * 0.34f) +
        t * t * center.x
    val trapY = (1 - t) * (1 - t) * (size.height * 0.74f) +
        2 * (1 - t) * t * (size.height * 0.68f) +
        t * t * center.y
    drawCircle(color = starWhite, radius = 5.5f * (1f - t * 0.55f), center = Offset(trapX, trapY))
}

private fun DrawScope.drawStellarCompression(
    compression: Float,
    pulse: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starBlue: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)

    // Star radius shrinks smoothly as compression goes from 0f (giant star) to 1f (black hole)
    val maxStarRadius = minDim * 0.38f
    val minHoleRadius = minDim * 0.15f
    val currentRadius = maxStarRadius - (maxStarRadius - minHoleRadius) * compression

    // Inward gravitational compression rings
    val arrowCount = 8
    for (i in 0 until arrowCount) {
        val angle = i * 2.0 * PI / arrowCount
        val outerR = maxStarRadius * 1.12f
        val innerR = (currentRadius + minDim * 0.04f).coerceAtMost(outerR)
        drawLine(
            color = gold.copy(alpha = 0.25f + compression * 0.55f),
            start = Offset(center.x + (outerR * cos(angle)).toFloat(), center.y + (outerR * sin(angle)).toFloat()),
            end = Offset(center.x + (innerR * cos(angle)).toFloat(), center.y + (innerR * sin(angle)).toFloat()),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
    }

    if (compression < 0.82f) {
        // Luminous massive star losing energy and shrinking
        val starFactor = 1f - (compression / 0.82f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    starWhite,
                    lerpColor(orange, starBlue, starFactor * 0.6f),
                    orange.copy(alpha = 0.0f)
                ),
                center = center,
                radius = currentRadius * (1.35f + pulse * 0.06f)
            ),
            radius = currentRadius * (1.35f + pulse * 0.06f),
            center = center
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(starWhite, gold, orange),
                center = center,
                radius = currentRadius
            ),
            radius = currentRadius,
            center = center
        )
    } else {
        // Compressed into a black hole
        drawCoreWithHalo(center, currentRadius, voidCore, gold, orange)
    }
}

private fun DrawScope.drawAccretionDisk(
    phase: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)
    val holeRadius = minDim * 0.19f

    // Tilted luminous accretion disk behind and around the core
    rotate(degrees = -18f, pivot = center) {
        val diskW = minDim * 0.82f
        val diskH = minDim * 0.24f
        val topLeft = Offset(center.x - diskW / 2f, center.y - diskH / 2f)

        // Outer glowing halo
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(orange.copy(alpha = 0.55f), gold.copy(alpha = 0.18f), Color.Transparent),
                center = center,
                radius = diskW * 0.56f
            ),
            topLeft = Offset(center.x - diskW * 0.56f, center.y - diskH * 0.72f),
            size = Size(diskW * 1.12f, diskH * 1.44f)
        )

        // Concentric hot orbits
        for (i in 0 until 4) {
            val scale = 1f - i * 0.13f
            val w = diskW * scale
            val h = diskH * scale
            drawOval(
                color = if (i % 2 == 0) gold.copy(alpha = 0.75f - i * 0.12f) else orange.copy(alpha = 0.7f - i * 0.1f),
                topLeft = Offset(center.x - w / 2f, center.y - h / 2f),
                size = Size(w, h),
                style = Stroke(width = 5f - i * 0.7f)
            )
        }

        // Orbiting bright hot matter particles
        for (p in 0 until 14) {
            val speed = 1f + (p % 3) * 0.5f
            val angle = (phase * 2.0 * PI * speed) + (p * 0.45)
            val rx = (diskW * 0.46f) * (0.62f + (p % 4) * 0.11f)
            val ry = (diskH * 0.46f) * (0.62f + (p % 4) * 0.11f)
            val px = center.x + (rx * cos(angle)).toFloat()
            val py = center.y + (ry * sin(angle)).toFloat()
            drawCircle(
                color = if (sin(angle) > 0) starWhite else gold,
                radius = if (sin(angle) > 0) 4.2f else 3f,
                center = Offset(px, py)
            )
        }

        // Central shadow of the black hole
        drawCircle(color = voidCore, radius = holeRadius, center = center)
        drawCircle(
            color = gold.copy(alpha = 0.85f),
            radius = holeRadius,
            center = center,
            style = Stroke(width = 3f)
        )

        // Front bright arc passing in front of the event horizon
        drawArc(
            color = starWhite.copy(alpha = 0.88f),
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = topLeft,
            size = Size(diskW, diskH),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawTidalStretching(
    proximity: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starBlue: Color,
    starWhite: Color
) {
    val minDim = min(size.width, size.height)
    val holeCenter = Offset(size.width * 0.22f, size.height * 0.5f)
    val holeRadius = minDim * 0.22f

    drawCoreWithHalo(holeCenter, holeRadius, voidCore, gold, orange)

    // Object position moves closer to the event horizon as proximity increases
    val farX = size.width * 0.82f
    val nearX = size.width * 0.53f
    val objCenterX = farX - (farX - nearX) * proximity
    val objCenterY = size.height * 0.5f

    // Tidal stretch factor increases steeply near the horizon
    val stretchFactor = 1f + proximity * proximity * 2.1f
    val baseRadius = minDim * 0.085f
    val rx = baseRadius * stretchFactor
    val ry = baseRadius / (1f + proximity * 0.55f)

    // Draw stretched object
    drawOval(
        brush = Brush.horizontalGradient(
            colors = listOf(orange, starBlue),
            startX = objCenterX - rx,
            endX = objCenterX + rx
        ),
        topLeft = Offset(objCenterX - rx, objCenterY - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = starWhite.copy(alpha = 0.85f),
        topLeft = Offset(objCenterX - rx, objCenterY - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 2.2f)
    )

    // Force arrow on the NEAR side (longer!)
    val nearArrowLen = minDim * (0.09f + proximity * 0.14f)
    val nearStart = Offset(objCenterX - rx - 6f, objCenterY)
    val nearEnd = Offset((nearStart.x - nearArrowLen).coerceAtLeast(holeCenter.x + holeRadius + 10f), objCenterY)
    drawArrow(nearStart, nearEnd, gold, strokeWidth = 4f)

    // Force arrow on the FAR side (shorter!)
    val farArrowLen = minDim * (0.05f + proximity * 0.04f)
    val farStart = Offset(objCenterX + rx + 6f, objCenterY)
    val farEnd = Offset(farStart.x - farArrowLen, objCenterY)
    drawArrow(farStart, farEnd, starBlue.copy(alpha = 0.85f), strokeWidth = 2.5f)
}

private fun DrawScope.drawTimeDilation(
    proximity: Float,
    clockPhase: Float,
    voidCore: Color,
    gold: Color,
    starBlue: Color,
    starWhite: Color,
    ringLine: Color
) {
    val minDim = min(size.width, size.height)
    val holeCenter = Offset(size.width * 0.14f, size.height * 0.5f)
    val holeRadius = minDim * 0.19f

    drawCoreWithHalo(holeCenter, holeRadius, voidCore, gold, gold)

    // Near clock (slower as proximity approaches 1)
    val clockRadius = minDim * 0.16f
    val nearClockCenter = Offset(size.width * 0.48f, size.height * 0.5f)
    val farClockCenter = Offset(size.width * 0.82f, size.height * 0.5f)

    val dilationFactor = (1f - proximity * 0.86f).coerceAtLeast(0.12f)
    val nearAngle = clockPhase * dilationFactor
    val farAngle = clockPhase

    drawClockFace(nearClockCenter, clockRadius, nearAngle, gold, starWhite, ringLine, voidCore)
    drawClockFace(farClockCenter, clockRadius, farAngle, starBlue, starWhite, ringLine, voidCore)
}

private fun DrawScope.drawClockFace(
    center: Offset,
    radius: Float,
    handAngleDeg: Float,
    accent: Color,
    starWhite: Color,
    ringLine: Color,
    voidCore: Color
) {
    drawCircle(color = voidCore.copy(alpha = 0.9f), radius = radius, center = center)
    drawCircle(color = accent, radius = radius, center = center, style = Stroke(width = 3f))

    // 12 subtle ticks
    for (i in 0 until 12) {
        val a = i * PI / 6.0
        val inner = radius * 0.82f
        val outer = radius * 0.94f
        drawLine(
            color = ringLine,
            start = Offset(center.x + (inner * cos(a)).toFloat(), center.y + (inner * sin(a)).toFloat()),
            end = Offset(center.x + (outer * cos(a)).toFloat(), center.y + (outer * sin(a)).toFloat()),
            strokeWidth = 2f
        )
    }

    // Animated hand
    val rad = (handAngleDeg - 90f) * PI / 180.0
    val handEnd = Offset(
        center.x + (radius * 0.7f * cos(rad)).toFloat(),
        center.y + (radius * 0.7f * sin(rad)).toFloat()
    )
    drawLine(
        color = starWhite,
        start = center,
        end = handEnd,
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
    drawCircle(color = accent, radius = 4.5f, center = center)
}

private fun DrawScope.drawScientificDetection(
    phase: Float,
    voidCore: Color,
    gold: Color,
    orange: Color,
    starBlue: Color,
    starWhite: Color
) {
    val center = Offset(size.width * 0.5f, size.height * 0.5f)
    val minDim = min(size.width, size.height)
    val holeRadius = minDim * 0.14f

    // Orbiting companion stars revealing invisible central mass
    val orbits = listOf(
        Triple(minDim * 0.36f, minDim * 0.24f, 0f),
        Triple(minDim * 0.44f, minDim * 0.30f, 2.2f)
    )
    orbits.forEachIndexed { idx, (rx, ry, offsetAngle) ->
        drawOval(
            color = starBlue.copy(alpha = 0.32f),
            topLeft = Offset(center.x - rx, center.y - ry),
            size = Size(rx * 2f, ry * 2f),
            style = Stroke(width = 1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)))
        )
        val angle = phase * 2.0 * PI * (if (idx == 0) 1.0 else -0.7) + offsetAngle
        val sx = center.x + (rx * cos(angle)).toFloat()
        val sy = center.y + (ry * sin(angle)).toFloat()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(starWhite, starBlue, Color.Transparent),
                center = Offset(sx, sy),
                radius = 16f
            ),
            radius = 16f,
            center = Offset(sx, sy)
        )
        drawCircle(color = starWhite, radius = 5f, center = Offset(sx, sy))
    }

    // Glowing accretion ring around invisible center
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, gold.copy(alpha = 0.7f), orange.copy(alpha = 0f)),
            center = center,
            radius = holeRadius * 1.95f
        ),
        radius = holeRadius * 1.95f,
        center = center
    )

    // Invisible dark core
    drawCircle(color = voidCore, radius = holeRadius, center = center)
    drawCircle(
        color = gold.copy(alpha = 0.65f),
        radius = holeRadius,
        center = center,
        style = Stroke(width = 2f)
    )
}

private fun DrawScope.drawCoreWithHalo(
    center: Offset,
    radius: Float,
    voidCore: Color,
    gold: Color,
    orange: Color
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(gold.copy(alpha = 0.55f), orange.copy(alpha = 0.18f), Color.Transparent),
            center = center,
            radius = radius * 1.7f
        ),
        radius = radius * 1.7f,
        center = center
    )
    drawCircle(color = voidCore, radius = radius, center = center)
    drawCircle(
        color = gold.copy(alpha = 0.9f),
        radius = radius,
        center = center,
        style = Stroke(width = 2.8f)
    )
}

private fun DrawScope.drawArrow(start: Offset, end: Offset, color: Color, strokeWidth: Float) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    val headSize = 10f
    drawLine(
        color = color,
        start = end,
        end = Offset(end.x + headSize, end.y - headSize * 0.6f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = end,
        end = Offset(end.x + headSize, end.y + headSize * 0.6f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val t = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * t,
        green = start.green + (end.green - start.green) * t,
        blue = start.blue + (end.blue - start.blue) * t,
        alpha = start.alpha + (end.alpha - start.alpha) * t
    )
}
