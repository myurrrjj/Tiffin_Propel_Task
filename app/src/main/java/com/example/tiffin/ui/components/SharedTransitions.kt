package com.example.tiffin.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

val LocalSharedTransition = staticCompositionLocalOf<SharedTransitionScope?> { null }
val LocalAnimatedVisibility = staticCompositionLocalOf<AnimatedVisibilityScope?> { null }

object SharedKeys {
    fun container(id: String) = "container-$id"
    fun name(id: String) = "name-$id"
    fun avatar(id: String) = "avatar-$id"
    fun rating(id: String) = "rating-$id"
}

@Composable
fun Modifier.sharedBoundsFor(key: String, container: Boolean = false): Modifier {
    val shared = LocalSharedTransition.current ?: return this
    val visibility = LocalAnimatedVisibility.current ?: return this
    return with(shared) {
        if (container) {
            this@sharedBoundsFor.sharedBounds(
                sharedContentState = rememberSharedContentState(key = key),
                animatedVisibilityScope = visibility
            )
        } else {
            this@sharedBoundsFor.sharedElement(
                sharedContentState = rememberSharedContentState(key = key),
                animatedVisibilityScope = visibility
            )
        }
    }
}
