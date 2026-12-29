package com.roomie.app.core.motion

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role

/**
 * Material 3 Expressive spring motion tokens for Roomie.
 * Animated values should always be consumed inside graphicsLayer / offset / drawWithCache
 * so frame ticks bypass Composition completely.
 */
object RoomieMotion {
  val SpatialFast: SpringSpec<Float> = spring(
    dampingRatio = 0.72f,
    stiffness = 700f,
  )

  val SpatialDefault: SpringSpec<Float> = spring(
    dampingRatio = 0.78f,
    stiffness = 420f,
  )

  val SpatialExpressive: SpringSpec<Float> = spring(
    dampingRatio = 0.65f,
    stiffness = 380f,
  )

  val EffectsFast: SpringSpec<Float> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 1200f,
  )

  fun <T> spatialFastSpec(): SpringSpec<T> = spring(
    dampingRatio = 0.72f,
    stiffness = 700f,
  )

  fun <T> spatialDefaultSpec(): SpringSpec<T> = spring(
    dampingRatio = 0.78f,
    stiffness = 420f,
  )
}

/**
 * Tactile spring compression + subtle haptic tick on click.
 * Reads animated scale strictly inside graphicsLayer so press/release never triggers recomposition.
 */
@Composable
fun Modifier.roomieBouncyClick(
  enabled: Boolean = true,
  pressedScale: Float = 0.96f,
  haptic: Boolean = true,
  role: Role? = null,
  showRipple: Boolean = true,
  onClick: () -> Unit,
): Modifier {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val hapticFeedback = LocalHapticFeedback.current
  val scaleState = animateFloatAsState(
    targetValue = if (isPressed && enabled) pressedScale else 1f,
    animationSpec = RoomieMotion.SpatialFast,
    label = "bouncyScale",
  )

  return this
    .graphicsLayer {
      val s = scaleState.value
      scaleX = s
      scaleY = s
    }
    .clickable(
      interactionSource = interactionSource,
      indication = if (showRipple) ripple() else null,
      enabled = enabled,
      role = role,
    ) {
      if (haptic) {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
      }
      onClick()
    }
}
