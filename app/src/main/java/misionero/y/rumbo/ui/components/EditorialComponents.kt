package misionero.y.rumbo.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import misionero.y.rumbo.R

@DrawableRes
fun quarterCoverRes(): Int = R.drawable.cover_2027_q1

@DrawableRes
fun storyPhotoRes(weekNumber: Int): Int? = when (weekNumber) {
    1 -> R.drawable.story_photo_1
    2 -> R.drawable.story_photo_2
    3 -> R.drawable.story_photo_3
    4 -> R.drawable.story_photo_4
    5 -> R.drawable.story_photo_5
    6 -> R.drawable.story_photo_6
    else -> null
}

/**
 * Pure black 8% in light mode, pure white 10% in dark mode for crisp image depth.
 */
@Composable
fun imageOutlineColor(darkTheme: Boolean = isSystemInDarkTheme()): Color =
    if (darkTheme) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f)

/**
 * Tactile 0.96 scale on press without exaggerated bounce.
 */
fun Modifier.pressScale(interactionSource: MutableInteractionSource): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
