package com.example.tiffin.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.tiffin.LogcatAnalytics
import com.example.tiffin.data.KitchenRepository
import com.example.tiffin.data.SubscriptionStore
import com.example.tiffin.ui.components.LocalAnimatedVisibility
import com.example.tiffin.ui.components.LocalSharedTransition
import kotlinx.serialization.Serializable

@Serializable
data object KitchenListRoute

@Serializable
data class KitchenDetailRoute(val kitchenId: String)

@Serializable
data object MembershipRoute

@Serializable
data class PaywallRoute(
    val trigger: String,
    val kitchenId: String? = null
)

@Composable
fun TiffinNavHost(
    freshLaunch: Boolean,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current

    val subscriptionViewModel: SubscriptionViewModel = viewModel {
        SubscriptionViewModel(
            store = SubscriptionStore(context),
            freshLaunch = freshLaunch
        )
    }

    val ui by subscriptionViewModel.state.collectAsStateWithLifecycle()

    if (ui.subscription == null) {
        val error = ui.error

        SubscriptionLoading(
            title = if (error == null) {
                "Getting things ready"
            } else {
                "Something went wrong"
            },
            detail = error ?: "Checking your membership",
            onRetry = if (error != null) subscriptionViewModel::load else null
        )

        return
    }

    fun openMembership(kitchenId: String? = null) {
        val destination = navController.currentDestination ?: return

        if (
            !destination.hasRoute<KitchenListRoute>() &&
            !destination.hasRoute<KitchenDetailRoute>()
        ) return

        if (ui.subscription?.subscribed == true) {
            navController.navigate(MembershipRoute) {
                launchSingleTop = true
            }
        } else {
            navController.navigate(
                PaywallRoute(
                    trigger = "subscribe_tap",
                    kitchenId = kitchenId
                )
            ) {
                launchSingleTop = true
            }
        }
    }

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
                        subscription = ui.subscription,
                        onMembership = { openMembership() },
                        onQueryChange = listViewModel::onQueryChange,
                        onToggleFilter = listViewModel::onToggleFilter,
                        onToggleCuisine = listViewModel::onToggleCuisine,
                        onClearFilters = listViewModel::onClearFilters,
                        onRetry = listViewModel::retry,
                        onKitchenClick = { kitchen ->
                            if (
                                navController.currentDestination
                                    ?.hasRoute<KitchenListRoute>() == true
                            ) {
                                navController.navigate(KitchenDetailRoute(kitchen.id)) {
                                    launchSingleTop = true
                                }

                                LogcatAnalytics.log(
                                    "kitchen_opened",
                                    mapOf(
                                        "kitchen_id" to kitchen.id,
                                        "cuisine" to kitchen.cuisine.name,
                                        "price" to kitchen.pricePerTiffin,
                                        "subscribed" to (ui.subscription?.subscribed == true)
                                    )
                                )
                            }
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
                        kitchenId = route.kitchenId,
                        state = state,
                        subscribed = ui.subscription?.subscribed == true,
                        onBack = { navController.popBackStack() },
                        subscription = ui.subscription,
                        onMembership = { openMembership(route.kitchenId) },
                        onSubscribe = { openMembership(route.kitchenId) },
                        onRetry = detailViewModel::retry
                    )
                }
            }

            composable<MembershipRoute> {
                val subscription = ui.subscription

                if (subscription?.subscribed == true) {
                    PaywallScreen(
                        onClose = { navController.popBackStack() },
                        onPurchase = {},
                        subscription = subscription
                    )
                } else {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }
            }

            composable<PaywallRoute> { paywallEntry ->
                val route = paywallEntry.toRoute<PaywallRoute>()

                BackHandler(enabled = ui.processing) {}

                when {
                    ui.processing -> {
                        SubscriptionLoading(
                            title = "Payment simulation",
                            detail = "Simulating your ₹1 trial payment. No money will be charged."
                        )
                    }

                    ui.subscription?.subscribed == true -> {
                        SubscriptionLoading(
                            title = "Membership activated",
                            detail = "Your weekly menus and delivery slots are unlocked."
                        )
                    }

                    else -> {
                        PaywallScreen(
                            onClose = { navController.popBackStack() },
                            onPurchase = { subscriptionViewModel.purchase(route.trigger) },
                            paymentError = ui.error
                        )
                    }
                }
            }
        }
    }

    val entry by navController.currentBackStackEntryAsState()

    LaunchedEffect(entry, ui.subscription) {
        val current = entry ?: return@LaunchedEffect
        val destination = current.destination
        val subscription = ui.subscription ?: return@LaunchedEffect
        val paywall = destination.hasRoute<PaywallRoute>()

        if (
            paywall &&
            !subscription.subscribed &&
            current.savedStateHandle.get<Boolean>("analytics_shown") != true
        ) {
            val route = current.toRoute<PaywallRoute>()

            current.savedStateHandle["analytics_shown"] = true

            LogcatAnalytics.log(
                "paywall_shown",
                mapOf(
                    "trigger" to route.trigger,
                    "launch_count" to subscription.launches,
                    "kitchen_id" to route.kitchenId
                )
            )
        }

        when {
            subscription.subscribed && paywall -> {
                navController.popBackStack()
            }

            !subscription.subscribed && subscription.offerPending -> {
                if (paywall) {
                    subscriptionViewModel.offerShown()
                } else {
                    navController.navigate(
                        PaywallRoute(trigger = "third_launch")
                    ) {
                        launchSingleTop = true
                    }
                }
            }
        }
    }
}
