package com.example.dynamicisland

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

enum class IslandAppType {
    MAPS,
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
    startColor: Color = Color(0xFF1C1C1E),
    endColor: Color = Color(0xFF000000)
): CollapseMotionState {
    val isMaps = appType == IslandAppType.MAPS
    val durationMs = if (isMaps) 180 else 280

    val progress by animateFloatAsState(
        targetValue = if (isCollapsing) 1f else 0f,
        animationSpec = tween(
            durationMillis = durationMs,
            easing = FastOutSlowInEasing
        ),
        label = "dynamicIslandCollapse"
    )

    val snapWindowFraction = (10f / durationMs).coerceIn(0.02f, 0.25f)
    val snapStart = 1f - snapWindowFraction
    val colorFraction = ((progress - snapStart) / snapWindowFraction).coerceIn(0f, 1f)

    return CollapseMotionState(
        progress = progress,
        offsetXFraction = if (isMaps) -0.18f * progress else 0f,
        offsetYFraction = -1f * progress,
        rotationDegrees = if (isMaps) -8f * progress else 0f,
        scale = 1f - (0.55f * progress),
        pillColor = lerp(startColor, endColor, colorFraction)
    )
}
