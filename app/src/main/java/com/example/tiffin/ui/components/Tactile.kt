package com.example.tiffin.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext

enum class Heft(val pressScale: Float, val millis: Long, val amplitude: Int) {
    Light(0.98f, 8L, 50),
    Medium(0.96f, 14L, 120),
    Heavy(0.93f, 22L, 200)
}

@Composable
fun rememberBuzzer(): (Heft) -> Unit {
    val context = LocalContext.current.applicationContext
    val vibrator = remember(context) { context.vibrator() }
    return remember(vibrator) { { heft: Heft -> vibrator?.buzz(heft) } }
}

fun Modifier.tactile(
    heft: Heft = Heft.Medium,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val buzz = rememberBuzzer()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) heft.pressScale else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh),
        label = "pressScale"
    )
    LaunchedEffect(pressed) {
        if (pressed && enabled) buzz(heft)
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

private fun Context.vibrator(): Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        getSystemService(Vibrator::class.java)
    }

private fun Vibrator.buzz(heft: Heft) {
    if (!hasVibrator()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrate(VibrationEffect.createOneShot(heft.millis, heft.amplitude))
    } else {
        @Suppress("DEPRECATION")
        vibrate(heft.millis)
    }
}
