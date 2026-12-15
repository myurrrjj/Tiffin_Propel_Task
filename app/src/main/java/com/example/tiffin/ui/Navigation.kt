package com.example.tiffin.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import kotlinx.serialization.Serializable

@Serializable
data object KitchenListRoute

@Serializable
data class KitchenDetailRoute(val kitchenId: String)

@Serializable
data object PaywallRoute

@Composable
fun TiffinNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = KitchenListRoute) {
        composable<KitchenListRoute> {
            val context = LocalContext.current
            val listViewModel: KitchenListViewModel = viewModel {
                KitchenListViewModel(
                    repository = KitchenRepository(context.applicationContext),
                    savedState = createSavedStateHandle()
                )
            }
            val state by listViewModel.state.collectAsStateWithLifecycle()
            KitchenListScreen(
                state = state,
                onQueryChange = listViewModel::onQueryChange,
                onToggleFilter = listViewModel::onToggleFilter,
                onToggleCuisine = listViewModel::onToggleCuisine,
                onClearFilters = listViewModel::onClearFilters,
                onRetry = listViewModel::retry,
                onKitchenClick = { kitchen -> navController.navigate(KitchenDetailRoute(kitchen.id)) }
            )
        }
        composable<KitchenDetailRoute> { entry ->
            val route = entry.toRoute<KitchenDetailRoute>()
            Placeholder("Kitchen ${route.kitchenId}") {
                navController.navigate(PaywallRoute)
            }
        }
        composable<PaywallRoute> {
            Placeholder("Paywall") {
                navController.popBackStack()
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
