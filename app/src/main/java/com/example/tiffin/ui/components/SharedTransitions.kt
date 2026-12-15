package com.example.tiffin.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

object SharedKeys {
    fun container(id: String) = "container-$id"
    fun name(id: String) = "name-$id"
    fun avatar(id: String) = "avatar-$id"
    fun rating(id: String) = "rating-$id"
}

@Composable
fun Modifier.sharedBoundsFor(key: String): Modifier {
    val shared = LocalSharedTransition.current ?: return this
    val visibility = LocalAnimatedVisibility.current ?: return this
    return with(shared) {
        this@sharedBoundsFor.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = visibility,
            boundsTransform = { _, _ -> tween(300) },
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300)),
            zIndexInOverlay = 1f
        )
    }
}

@Composable
fun Modifier.sharedContainerFor(
    id: String, expanded: Boolean, color: Color
): Modifier {
    val shared = LocalSharedTransition.current
    val visibility = LocalAnimatedVisibility.current
    val restingRadius = if (expanded) 0.dp else 26.dp

    if (shared == null || visibility == null) {
        return clip(RoundedCornerShape(restingRadius)).background(color)
    }

    return with(shared) {
        val content = rememberSharedContentState(SharedKeys.container(id))
        val radius by visibility.transition.animateDp(
            transitionSpec = { tween(300) }, label = "cornerRadius"
        ) { state ->
            val visible = state == EnterExitState.Visible
            if (expanded == visible) 0.dp else 26.dp
        }
        val shape = RoundedCornerShape(if (content.isMatchFound) radius else restingRadius)

        this@sharedContainerFor
            .sharedBounds(
                sharedContentState = content,
                animatedVisibilityScope = visibility,
                boundsTransform = { _, _ -> tween(300) },
                resizeMode = SharedTransitionScope.ResizeMode.RemeasureToBounds,
                enter = if (expanded) fadeIn(tween(300)) else EnterTransition.None,
                exit = if (expanded) fadeOut(tween(300)) else ExitTransition.None,
                zIndexInOverlay = if (expanded) 0.5f else 0f,
                clipInOverlayDuringTransition = OverlayClip(shape)
            )
            .clip(shape)
            .background(color)
            .skipToLookaheadSize()
    }
}
