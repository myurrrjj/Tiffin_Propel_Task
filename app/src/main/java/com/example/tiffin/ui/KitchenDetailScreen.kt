package com.example.tiffin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.ui.components.ButtonStyle
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.setFor
import com.example.tiffin.ui.components.sharedContainerFor
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.theme.TiffinTheme
import java.util.Calendar

@Composable
fun KitchenDetailScreen(
    state: KitchenDetailUiState,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    subscribed: Boolean = false,
    kitchenId: String = state.kitchen?.id.orEmpty()
) {
    val kitchen = state.kitchen
    Surface(
        modifier = modifier
            .fillMaxSize()
            .sharedContainerFor(
                id = kitchenId,
                expanded = true,
                color = MaterialTheme.colorScheme.surface
            ),
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                TopBar(subscribed, onBack)
                when {
                    state.isLoading -> LoadingBlock()
                    state.error != null -> ErrorBlock(state.error, onRetry)
                    kitchen != null -> KitchenBody(kitchen, subscribed, onSubscribe)
                    else -> ErrorBlock("This kitchen is unavailable", onRetry)
                }
            }
        }
    }
}

@Composable
private fun TopBar(subscribed: Boolean, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        RoundButton(Icons.Rounded.ArrowBack, "Back", onClick = onBack)
        Surface(
            shape = RoundedCornerShape(50),
            color = if (subscribed) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (subscribed) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (subscribed) Icons.Rounded.CheckCircle else Icons.Rounded.Restaurant,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    if (subscribed) "Member access" else "Browsing",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

private val mealSaver = mapSaver<Map<MealTime, Int>>(
    save = { counts -> counts.mapKeys { it.key.name } },
    restore = { saved -> saved.mapKeys { MealTime.valueOf(it.key) }.mapValues { it.value as Int } }
)

@Composable
private fun KitchenBody(kitchen: Kitchen, subscribed: Boolean, onSubscribe: () -> Unit) {
    val now = Calendar.getInstance(deviceZone)
    val dates = menuDates(now)
    var dateKey by rememberSaveable(kitchen.id, subscribed) { mutableStateOf(dates.first().key) }
    var counts by rememberSaveable(kitchen.id, subscribed, stateSaver = mealSaver) {
        mutableStateOf(emptyMap<MealTime, Int>())
    }
    var reviewing by rememberSaveable(kitchen.id, subscribed) { mutableStateOf(false) }
    var receipt by rememberSaveable(kitchen.id, subscribed) { mutableStateOf<String?>(null) }
    var result by rememberSaveable(kitchen.id, subscribed) { mutableStateOf<Boolean?>(null) }
    val date = dates.firstOrNull { it.key == dateKey } ?: dates.first()
    val meals = kitchen.setFor(date.day)?.meals.orEmpty()
    val slots = kitchen.mealTimes.filter { it in meals }
    val selected = if (date.key == dateKey) {
        slots.filter { canBook(kitchen, date, it, now) && (counts[it] ?: 0) > 0 }
            .associateWith { counts.getValue(it) }
    } else {
        emptyMap()
    }
    val quantity = selected.values.sum()
    val total = kitchen.pricePerTiffin * quantity

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item("hero") { Hero(kitchen) }
            item("facts") { KitchenFacts(kitchen) }
            if (subscribed) {
                item("member") { MemberCard() }
                receipt?.let { summary -> item("receipt") { Receipt(summary) } }
                item("week") {
                    SectionTitle("This week's menu", "Explore the next seven days")
                    DayPicker(dates, date.key) {
                        if (dateKey != it.key) {
                            dateKey = it.key
                            counts = emptyMap()
                        }
                    }
                }
                item("menu") { DayMenu(kitchen, date) }
                item("slots") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionTitle("Delivery slots", "Add tiffins for any combination of meals")
                        if (slots.isEmpty()) {
                            Notice(
                                "No deliveries on this day",
                                "Choose another date to find a meal."
                            )
                        } else {
                            slots.forEach { slot ->
                                SlotCard(
                                    meal = slot,
                                    quantity = selected[slot] ?: 0,
                                    price = kitchen.pricePerTiffin,
                                    enabled = canBook(kitchen, date, slot, now),
                                    onChange = { count ->
                                        dateKey = date.key
                                        counts = if (count == 0) selected - slot
                                        else selected + (slot to count)
                                    }
                                )
                            }
                        }
                        Text(
                            "Meals are charged separately from your subscription.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                item("today") { TodayPreview(kitchen, dates.first()) }
                item("access") { LockedAccess() }
            }
        }
        if (subscribed) {
            BookingBar(total, quantity, selected.size) {
                counts = selected
                reviewing = true
            }
        } else {
            SubscribeBar(onSubscribe)
        }
    }

    if (subscribed && reviewing && selected.isNotEmpty() && selected == counts) {
        val summary = buildString {
            appendLine(date.label)
            selected.forEach { (meal, count) ->
                appendLine("${meal.label} · $count × ₹${kitchen.pricePerTiffin} = ₹${count * kitchen.pricePerTiffin}")
                appendLine(meal.window)
            }
            append("Total: ₹$total")
        }
        AlertDialog(
            onDismissRequest = { reviewing = false },
            icon = { Icon(Icons.Rounded.Restaurant, contentDescription = null) },
            title = { Text("Review your booking") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(kitchen.name, fontWeight = FontWeight.Bold)
                    Text(date.label, style = MaterialTheme.typography.bodyMedium)
                    selected.forEach { (meal, count) ->
                        HorizontalDivider()
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    meal.label,
                                    Modifier.weight(1f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "₹${count * kitchen.pricePerTiffin}",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(meals[meal].orEmpty(), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "${meal.window} · $count × ₹${kitchen.pricePerTiffin}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Meal total", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text(
                            "₹$total",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        "Demo only. No payment or delivery will be made.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                CustomButton("Confirm", onClick = {
                    reviewing = false
                    val fresh = Calendar.getInstance(deviceZone)
                    if (selected.keys.all { canBook(kitchen, date, it, fresh) }) {
                        receipt = summary
                        counts = emptyMap()
                        result = true
                    } else {
                        counts = selected.filterKeys { canBook(kitchen, date, it, fresh) }
                        result = false
                    }
                }, heft = Heft.Heavy)
            },
            dismissButton = {
                CustomButton("Edit", onClick = { reviewing = false }, style = ButtonStyle.Quiet)
            }
        )
    } else if (subscribed && reviewing) {
        AlertDialog(
            onDismissRequest = { reviewing = false },
            title = { Text("Slot unavailable") },
            text = { Text("One or more selected delivery windows are no longer available. Review your remaining meals.") },
            confirmButton = {
                CustomButton("Got it", onClick = {
                    reviewing = false
                    counts = selected
                })
            }
        )
    }
    if (subscribed && result != null) {
        val success = result == true
        AlertDialog(
            onDismissRequest = { result = null },
            icon = {
                Icon(
                    if (success) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                    null
                )
            },
            title = { Text(if (success) "Demo booking confirmed" else "Slot unavailable") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (success) {
                        Text(receipt.orEmpty())
                        Text(
                            "No real order or payment was made.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        Text("A delivery window has passed. Review your remaining meals before confirming again.")
                    }
                }
            },
            confirmButton = { CustomButton("Done", onClick = { result = null }) }
        )
    }
}

@Composable
private fun RoundButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .tactile(Heft.Medium, enabled, onClick),
        shape = CircleShape,
        color = if (enabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = if (enabled) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(
            alpha = 0.5f
        )
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, label, Modifier.size(21.dp)) }
    }
}

@Composable
private fun LoadingBlock() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        CircularProgressIndicator()
        Text(
            "Opening this kitchen",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorBlock(message: String, onRetry: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        CustomButton("Try again", onRetry, heft = Heft.Heavy)
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenDetailFreePreview() {
    TiffinTheme {
        KitchenDetailScreen(
            KitchenDetailUiState(kitchen = sampleKitchens[0], isLoading = false),
            {},
            {},
            {},
            subscribed = false
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenDetailMemberPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            KitchenDetailUiState(kitchen = sampleKitchens[0], isLoading = false),
            {},
            {},
            {},
            subscribed = true
        )
    }
}

@Preview(showBackground = true, widthDp = 900, heightDp = 700)
@Composable
private fun KitchenDetailTabletPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            KitchenDetailUiState(kitchen = sampleKitchens[0], isLoading = false),
            {},
            {},
            {},
            subscribed = true
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenDetailLoadingPreview() {
    TiffinTheme { KitchenDetailScreen(KitchenDetailUiState(isLoading = true), {}, {}, {}) }
}
