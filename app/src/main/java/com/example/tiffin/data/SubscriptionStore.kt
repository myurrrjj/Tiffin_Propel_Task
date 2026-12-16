package com.example.tiffin.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.subscriptionData by preferencesDataStore(
    name = "subscription"
)

data class Subscription(
    val launches: Int = 0,
    val purchasedAt: Long? = null,
    val offerPending: Boolean = false
) {
    val subscribed: Boolean
        get() = purchasedAt != null
}

class SubscriptionStore(context: Context) {

    private val store = context.applicationContext.subscriptionData

    private val launches = intPreferencesKey("launches")
    private val purchasedAt = longPreferencesKey("purchased_at")
    private val offerPending = booleanPreferencesKey("offer_pending")

    suspend fun open(freshLaunch: Boolean): Subscription {
        if (!freshLaunch) {
            return store.data.first().snapshot()
        }

        return store.edit { prefs ->
            val previous = (prefs[launches] ?: 0).coerceAtLeast(0)
            val count = if (previous < Int.MAX_VALUE) previous + 1 else previous

            prefs[launches] = count

            if (count == 3 && (prefs[purchasedAt] ?: 0L) <= 0L) {
                prefs[offerPending] = true
            }
        }.snapshot()
    }

    suspend fun purchase(): Subscription {
        return store.edit { prefs ->
            if ((prefs[purchasedAt] ?: 0L) <= 0L) {
                prefs[purchasedAt] = System.currentTimeMillis()
            }

            prefs[offerPending] = false
        }.snapshot()
    }

    suspend fun offerShown() {
        store.edit { prefs ->
            prefs[offerPending] = false
        }
    }

    private fun Preferences.snapshot(): Subscription {
        val purchase = this[purchasedAt]?.takeIf { it > 0L }

        return Subscription(
            launches = this[launches] ?: 0,
            purchasedAt = purchase,
            offerPending = purchase == null && this[offerPending] == true
        )
    }
}
