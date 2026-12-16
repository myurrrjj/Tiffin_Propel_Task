package com.example.tiffin.data

import java.util.Calendar
import java.util.TimeZone

internal const val trialPrice = 1
internal const val monthlyPrice = 249
internal const val trialDurationMillis = 24L * 60 * 60 * 1000

internal data class BillingPeriod(
    val trial: Boolean,
    val lastChargeAt: Long,
    val nextChargeAt: Long
)

internal fun Subscription.billingAt(now: Long): BillingPeriod? {
    val purchase = purchasedAt ?: return null
    val firstCharge = purchase + trialDurationMillis

    if (now < firstCharge) {
        return BillingPeriod(true, purchase, firstCharge)
    }

    val zone = billingZone?.let { TimeZone.getTimeZone(it) }
        ?: TimeZone.getDefault()

    val anchor = Calendar.getInstance(zone).apply {
        timeInMillis = firstCharge
    }

    val current = Calendar.getInstance(zone).apply {
        timeInMillis = now
    }

    fun renewal(months: Int): Long =
        (anchor.clone() as Calendar).apply {
            add(Calendar.MONTH, months)
        }.timeInMillis

    var months = (current.get(Calendar.YEAR) - anchor.get(Calendar.YEAR)) * 12 +
            current.get(Calendar.MONTH) - anchor.get(Calendar.MONTH)

    months = months.coerceAtLeast(0)

    if (months > 0 && renewal(months) > now) {
        months--
    }

    return BillingPeriod(
        trial = false,
        lastChargeAt = renewal(months),
        nextChargeAt = renewal(months + 1)
    )
}
