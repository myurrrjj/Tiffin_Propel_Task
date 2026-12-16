package com.example.tiffin.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiffin.Analytics
import com.example.tiffin.LogcatAnalytics
import com.example.tiffin.data.Subscription
import com.example.tiffin.data.SubscriptionStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class SubscriptionUiState(
    val subscription: Subscription? = null,
    val loading: Boolean = false,
    val processing: Boolean = false,
    val error: String? = null
)

class SubscriptionViewModel(
    private val store: SubscriptionStore,
    private val freshLaunch: Boolean,
    private val analytics: Analytics = LogcatAnalytics
) : ViewModel() {

    private val _state = MutableStateFlow(SubscriptionUiState())
    val state = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        if (_state.value.loading || _state.value.subscription != null) return

        _state.update {
            it.copy(loading = true, error = null)
        }

        viewModelScope.launch {
            try {
                val subscription = store.open(freshLaunch)

                if (freshLaunch) {
                    analytics.log(
                        "app_opened",
                        mapOf(
                            "launch_count" to subscription.launches,
                            "subscribed" to subscription.subscribed
                        )
                    )
                }

                _state.update {
                    it.copy(
                        subscription = subscription,
                        loading = false
                    )
                }
            } catch (_: IOException) {
                _state.update {
                    it.copy(
                        loading = false,
                        error = "Couldn't load your membership. Please try again."
                    )
                }
            }
        }
    }

    fun purchase(trigger: String) {
        val current = _state.value

        if (
            current.processing ||
            current.subscription == null ||
            current.subscription.subscribed
        ) return

        _state.update {
            it.copy(processing = true, error = null)
        }

        viewModelScope.launch {
            try {
                delay(400)

                val subscription = store.purchase()

                analytics.log(
                    "purchase_completed",
                    mapOf(
                        "trial_price" to 1,
                        "monthly_price" to 249,
                        "currency" to "INR",
                        "trigger" to trigger,
                        "simulated" to true
                    )
                )

                _state.update {
                    it.copy(
                        subscription = subscription,
                        processing = false
                    )
                }
            } catch (_: IOException) {
                _state.update {
                    it.copy(
                        processing = false,
                        error = "Couldn't save your membership. Please try again."
                    )
                }
            }
        }
    }

    fun offerShown() {
        val subscription = _state.value.subscription ?: return
        if (!subscription.offerPending) return

        _state.update {
            it.copy(
                subscription = it.subscription?.copy(offerPending = false)
            )
        }

        viewModelScope.launch {
            try {
                store.offerShown()
            } catch (_: IOException) {
                Log.w("Subscription", "Couldn't persist offer acknowledgement")
            }
        }
    }
}
