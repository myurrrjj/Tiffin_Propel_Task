package com.example.tiffin.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

enum class Heft(val pressScale: Float, val haptic: HapticFeedbackType) {
    Light(0.98f, HapticFeedbackType.TextHandleMove), Medium(
        0.96f,
        HapticFeedbackType.LongPress
    ),
    Heavy(0.93f, HapticFeedbackType.Confirm)
}

fun Modifier.tactile(
    heft: Heft = Heft.Medium,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier= composed {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) heft.pressScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh),
        label = "pressScale"
    )
    LaunchedEffect(pressed) {
        if (pressed && enabled) haptics.performHapticFeedback(heft.haptic)
    }
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}
