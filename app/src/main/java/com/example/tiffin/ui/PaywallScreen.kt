package com.example.tiffin.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.data.Subscription
import com.example.tiffin.data.billingAt
import com.example.tiffin.data.monthlyPrice
import com.example.tiffin.data.trialDurationMillis
import com.example.tiffin.data.trialPrice
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.theme.TiffinTheme

private fun renewalDate(now: Long): String =
    membershipDate(now + trialDurationMillis, "d MMMM yyyy")

@Composable
fun PaywallScreen(
    onClose: () -> Unit,
    onPurchase: () -> Unit,
    modifier: Modifier = Modifier,
    paymentError: String? = null,
    subscription: Subscription? = null
) {
    val now by rememberMembershipClock()
    val billing = subscription?.billingAt(now)
    val renewal = renewalDate(now)
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                PaywallHeader(onClose)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    MembershipHero(billing != null)
                    if (billing != null) MembershipStatus(billing, now)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Make every meal easier",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Benefit(
                            Icons.Rounded.DateRange,
                            "Plan your week",
                            "Explore the full weekly menu of every kitchen."
                        )
                        Benefit(
                            Icons.Rounded.Schedule,
                            "Pick your delivery slots",
                            "Choose breakfast, lunch or dinner when available."
                        )
                        Benefit(
                            Icons.Rounded.Restaurant,
                            "Book what you need",
                            "Order multiple tiffins across meals in one booking."
                        )
                    }
                    if (billing == null) TrialTimeline(renewal)
                    Text(
                        "Membership unlocks booking access. Tiffins are priced separately by each kitchen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (billing == null) {
                    PurchaseBar(renewal, onPurchase, paymentError)
                } else {
                    MembershipFooter(onClose)
                }
            }
        }
    }
}

@Composable
private fun PaywallHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("tiffin", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .tactile(Heft.Light, onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Close,
                contentDescription = "Close membership",
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun MembershipHero(subscribed: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val mark = scheme.onPrimaryContainer
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = scheme.primaryContainer,
        contentColor = mark
    ) {
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.matchParentSize()) {
                drawCircle(
                    mark.copy(alpha = 0.05f),
                    radius = size.width * 0.36f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f)
                )
                drawCircle(
                    mark.copy(alpha = 0.045f),
                    radius = size.width * 0.25f,
                    center = Offset(size.width * 0.04f, size.height * 0.95f)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        scheme.primary,
                                        scheme.tertiary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val ink = scheme.onPrimary
                        Canvas(Modifier.size(23.dp)) {
                            val gap = size.height * 0.12f
                            val tier = (size.height - gap * 2) / 3
                            repeat(3) { index ->
                                drawRoundRect(
                                    ink,
                                    Offset(0f, index * (tier + gap)),
                                    Size(size.width, tier),
                                    CornerRadius(tier / 2)
                                )
                            }
                        }
                    }
                    Text(
                        "tiffin membership",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    if (subscribed) "Your membership" else "Home food.\nEvery day.",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (subscribed) "Your weekly menus and delivery slots are unlocked."
                    else "Good meals, less planning.",
                    style = MaterialTheme.typography.bodyLarge
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = scheme.primary,
                    contentColor = scheme.onPrimary
                ) {
                    Text(
                        if (subscribed) "Member access" else "Try it for ₹$trialPrice",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun Benefit(icon: ImageVector, title: String, detail: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(scheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = scheme.onSecondaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant
            )
        }
        Icon(
            Icons.Rounded.Check,
            contentDescription = null,
            tint = scheme.primary,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun TrialTimeline(renewal: String) {
    val scheme = MaterialTheme.colorScheme
    Surface(shape = RoundedCornerShape(28.dp), color = scheme.surfaceContainerLow) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "How your trial works",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepMark("1", true)
                Column(Modifier.weight(1f)) {
                    Text(
                        "Today",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "24 hours of member access",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Text(
                    "₹$trialPrice",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StepMark("2", false)
                Column(Modifier.weight(1f)) {
                    Text(
                        renewal,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Monthly plan starts automatically",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "₹$monthlyPrice",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "/ month",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun StepMark(number: String, active: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (active) scheme.primary else scheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center
    ) {
        Text(
            number,
            color = if (active) scheme.onPrimary else scheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun PurchaseBar(
    renewal: String,
    onPurchase: () -> Unit,
    paymentError: String?
) {
    val scheme = MaterialTheme.colorScheme
    Surface(color = scheme.surfaceContainerLow, shadowElevation = 8.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                "₹$trialPrice is charged now. ₹$monthlyPrice is charged automatically on $renewal, 24 hours later, then monthly.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
            if (paymentError != null) {
                Text(
                    text = paymentError,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.error,
                    textAlign = TextAlign.Center
                )
            }

            CustomButton(
                text = "Start my ₹$trialPrice trial",
                onClick = onPurchase,
                modifier = Modifier.fillMaxWidth(),
                heft = Heft.Heavy
            )
            Text(
                "Demo purchase only. No actual charge.",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun PaywallPreview() {
    TiffinTheme { PaywallScreen(onClose = {}, onPurchase = {}) }
}

@Preview(showBackground = true, widthDp = 840, heightDp = 760)
@Composable
private fun PaywallTabletPreview() {
    TiffinTheme { PaywallScreen(onClose = {}, onPurchase = {}) }
}

@Composable
fun SubscriptionLoading(
    title: String,
    detail: String,
    onRetry: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = scheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier.widthIn(max = 360.dp),
                shape = RoundedCornerShape(36.dp),
                color = scheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (onRetry == null) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(42.dp),
                                color = scheme.primary,
                                trackColor = scheme.surfaceContainerHighest,
                                strokeWidth = 4.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = scheme.onPrimaryContainer
                            )
                        }
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (onRetry != null) {
                        CustomButton(
                            text = "Try again",
                            onClick = onRetry,
                            heft = Heft.Heavy,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun PaymentSimulationPreview() {
    TiffinTheme {
        SubscriptionLoading(
            title = "Payment simulation",
            detail = "Simulating your ₹1 trial payment. No money will be charged."
        )
    }
}


@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ActiveTrialPreview() {
    TiffinTheme {
        PaywallScreen(
            onClose = {},
            onPurchase = {},
            subscription = Subscription(
                purchasedAt = System.currentTimeMillis() - 25 * 60_000L
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun ActiveMonthlyPreview() {
    TiffinTheme {
        PaywallScreen(
            onClose = {},
            onPurchase = {},
            subscription = Subscription(
                purchasedAt = System.currentTimeMillis() - 2 * trialDurationMillis
            )
        )
    }
}
