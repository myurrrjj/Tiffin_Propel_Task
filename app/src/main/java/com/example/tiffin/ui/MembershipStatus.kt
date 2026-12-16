package com.example.tiffin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.tiffin.data.BillingPeriod
import com.example.tiffin.data.Subscription
import com.example.tiffin.data.billingAt
import com.example.tiffin.data.monthlyPrice
import com.example.tiffin.data.trialDurationMillis
import com.example.tiffin.data.trialPrice
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.theme.TiffinTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun rememberMembershipClock(): State<Long> {
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    return produceState(System.currentTimeMillis(), lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }
}

internal fun membershipDate(
    at: Long,
    pattern: String = "d MMM yyyy, h:mm a"
): String = SimpleDateFormat(pattern, Locale.ENGLISH).format(Date(at))

private fun remainingMinutes(end: Long, now: Long): Long =
    (end - now).coerceIn(0L, trialDurationMillis).let {
        (it + 59_999L) / 60_000L
    }

@Composable
internal fun MembershipBadge(
    subscribed: Boolean,
    subscription: Subscription?,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)

    val detail = if (subscribed && subscription != null) {
        val now by rememberMembershipClock()
        val billing = subscription.billingAt(now)

        when {
            billing == null -> null

            billing.trial -> {
                val mins = remainingMinutes(billing.nextChargeAt, now)
                "₹$monthlyPrice in ${mins / 60}h ${mins % 60}m"
            }

            else -> "Active until ${membershipDate(billing.nextChargeAt, "d MMM")}"
        }
    } else null

    Surface(
        modifier = Modifier
            .clip(shape)
            .tactile(Heft.Light, onClick = onClick),
        shape = shape,
        color = if (subscribed) scheme.primaryContainer
        else scheme.surfaceContainerHigh,
        contentColor = if (subscribed) scheme.onPrimaryContainer
        else scheme.onSurfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (subscribed) Icons.Rounded.CheckCircle
                    else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    if (subscribed) "Member access" else "Try ₹$trialPrice",
                    style = MaterialTheme.typography.labelMedium
                )
            }

            if (detail != null) {
                Text(
                    detail,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
internal fun MembershipStatus(
    billing: BillingPeriod,
    now: Long
) {
    val scheme = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (billing.trial) "Your trial is active"
                else "Monthly membership active",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                if (billing.trial) "Trial payment · simulated"
                else "Latest monthly payment · simulated",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "₹${if (billing.trial) trialPrice else monthlyPrice}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Completed",
                    color = scheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                membershipDate(billing.lastChargeAt),
                style = MaterialTheme.typography.bodySmall
            )

            HorizontalDivider()

            Text(
                if (billing.trial) "Upcoming AutoPay · simulated"
                else "Next AutoPay · simulated",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )

            Text(
                "₹$monthlyPrice",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            if (billing.trial) {
                val mins = remainingMinutes(billing.nextChargeAt, now)
                val hours = mins / 60
                val minutes = mins % 60

                Text(
                    "$hours ${if (hours == 1L) "hour" else "hours"}, " +
                            "$minutes ${if (minutes == 1L) "min" else "mins"} remaining",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary
                )

                val progress = (
                        1.0 - (billing.nextChargeAt - now).toDouble() / trialDurationMillis
                        ).coerceIn(0.0, 1.0).toFloat()

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Monthly membership starts automatically on " +
                            "${membershipDate(billing.nextChargeAt)}.",
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                Text(
                    "Active until ${membershipDate(billing.nextChargeAt)}",
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    "₹$monthlyPrice renews automatically each month.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                "Demo only. No real money is charged.",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun MembershipFooter(onClose: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                "Member access is unlocked. All payments are simulated.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )

            CustomButton(
                "Done",
                onClose,
                modifier = Modifier.fillMaxWidth(),
                heft = Heft.Heavy
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400)
@Composable
private fun MembershipBadgePreview() {
    val now = System.currentTimeMillis()

    TiffinTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MembershipBadge(false, null) {}

            MembershipBadge(
                true,
                Subscription(purchasedAt = now - 25 * 60_000L)
            ) {}

            MembershipBadge(
                true,
                Subscription(purchasedAt = now - 2 * trialDurationMillis)
            ) {}
        }
    }
}
