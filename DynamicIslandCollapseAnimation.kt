package com.example.dynamicisland

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class IslandAppType {
    MAPS,
    CLOCK,
    MUSIC,
    OTHER
}

data class CollapseMotionState(
    val progress: Float,
    val offsetXFraction: Float,
    val offsetYFraction: Float,
    val rotationDegrees: Float,
    val scale: Float,
    val pillColor: Color
)

@Composable
fun rememberDynamicIslandCollapse(
    isCollapsing: Boolean,
    appType: IslandAppType,
    sourceColor: Color = Color(0xFF1C1C1E),
    targetPillColor: Color = Color(0xFF000000)
): CollapseMotionState {
    val isMaps = appType == IslandAppType.MAPS
    val durationMs = if (isMaps) 180 else 280

    val progress by animateFloatAsState(
        targetValue = if (isCollapsing) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMs,
            easing = FastOutSlowInEasing
        ),
        label = "islandCollapseProgress"
    )

    val snapLeadFraction = (10f / durationMs.toFloat()).coerceIn(0.02f, 0.25f)
    val snapStart = (1f - snapLeadFraction).coerceAtLeast(0f)
    val colorSnapT = ((progress - snapStart) / (1f - snapStart).coerceAtLeast(0.001f))
        .coerceIn(0f, 1f)

    val pillColor = lerp(
        start = sourceColor,
        stop = targetPillColor,
        fraction = LinearEasing.transform(colorSnapT)
    )

    val offsetXFraction = if (isMaps) -0.18f * progress else 0f
    val offsetYFraction = -1f * progress
    val rotationDegrees = if (isMaps) -8f * progress else 0f
    val scale = 1f - (0.55f * progress)

    return CollapseMotionState(
        progress = progress,
        offsetXFraction = offsetXFraction,
        offsetYFraction = offsetYFraction,
        rotationDegrees = rotationDegrees,
        scale = scale,
        pillColor = pillColor
    )
}
