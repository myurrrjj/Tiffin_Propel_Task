package com.example.tiffin.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.tiffin.data.KitchenRepository
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.LocalAnimatedVisibility
import com.example.tiffin.ui.components.LocalSharedTransition
import kotlinx.serialization.Serializable

@Serializable
data object KitchenListRoute

@Serializable
data class KitchenDetailRoute(val kitchenId: String)

@Serializable
data object PaywallRoute

@Composable
fun TiffinNavHost(
    navController: NavHostController = rememberNavController(),
    subscribed: Boolean = false
) {
    SharedTransitionLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        val sharedScope = this
        NavHost(
            navController = navController,
            startDestination = KitchenListRoute,
            enterTransition = { fadeIn(tween(300)) },
            exitTransition = { ExitTransition.KeepUntilTransitionsFinished },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { fadeOut(tween(300)) },
            predictivePopEnterTransition = { EnterTransition.None },
            predictivePopExitTransition = { fadeOut(tween(300)) },
            sizeTransform = null
        ) {
            composable<KitchenListRoute> {
                val visibilityScope = this
                val context = LocalContext.current
                val listViewModel: KitchenListViewModel = viewModel {
                    KitchenListViewModel(
                        repository = KitchenRepository.get(context),
                        savedState = createSavedStateHandle()
                    )
                }
                val state by listViewModel.state.collectAsStateWithLifecycle()
                CompositionLocalProvider(
                    LocalSharedTransition provides sharedScope,
                    LocalAnimatedVisibility provides visibilityScope
                ) {
                    KitchenListScreen(
                        state = state,
                        onQueryChange = listViewModel::onQueryChange,
                        onToggleFilter = listViewModel::onToggleFilter,
                        onToggleCuisine = listViewModel::onToggleCuisine,
                        onClearFilters = listViewModel::onClearFilters,
                        onRetry = listViewModel::retry,
                        onKitchenClick = { kitchen ->
                            navController.navigate(KitchenDetailRoute(kitchen.id))
                        }
                    )
                }
            }
            composable<KitchenDetailRoute> { entry ->
                val route = entry.toRoute<KitchenDetailRoute>()
                val visibilityScope = this
                val context = LocalContext.current
                val detailViewModel: KitchenDetailViewModel = viewModel {
                    KitchenDetailViewModel(
                        repository = KitchenRepository.get(context),
                        kitchenId = route.kitchenId
                    )
                }
                val state by detailViewModel.state.collectAsStateWithLifecycle()
                CompositionLocalProvider(
                    LocalSharedTransition provides sharedScope,
                    LocalAnimatedVisibility provides visibilityScope
                ) {
                    KitchenDetailScreen(
                        state = state,
                        subscribed = subscribed,
                        onBack = { navController.popBackStack() },
                        onSubscribe = { navController.navigate(PaywallRoute) },
                        onRetry = detailViewModel::retry
                    )
                }
            }
            composable<PaywallRoute> {
                Placeholder("Paywall") {
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
private fun Placeholder(title: String, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CustomButton(text = title, onClick = onClick)
    }
}
