package com.example.tiffin.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.ui.components.ButtonStyle
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.SharedKeys
import com.example.tiffin.ui.components.VegMark
import com.example.tiffin.ui.components.setFor
import com.example.tiffin.ui.components.sharedBoundsFor
import com.example.tiffin.ui.components.sharedContainerFor
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.models.Day
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.theme.TiffinTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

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
    val now = Calendar.getInstance(ist)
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
                    val fresh = Calendar.getInstance(ist)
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
private fun Hero(kitchen: Kitchen) {
    val scheme = MaterialTheme.colorScheme
    val colors = if (kitchen.isOpen) listOf(scheme.primaryContainer, scheme.tertiaryContainer)
    else listOf(scheme.surfaceContainerHighest, scheme.surfaceContainerHigh)
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .sharedBoundsFor(SharedKeys.avatar(kitchen.id))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(colors)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    kitchen.name.initials(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (kitchen.isOpen) scheme.onPrimaryContainer else scheme.onSurfaceVariant
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    kitchen.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedBoundsFor(SharedKeys.name(kitchen.id))
                )
                Text(
                    kitchen.chefName?.let { "by $it" } ?: "Home kitchen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InfoPill(
                kitchen.rating.toString(),
                Icons.Rounded.Star,
                Modifier.sharedBoundsFor(SharedKeys.rating(kitchen.id))
            )
            InfoPill("%.1f km".format(Locale.ENGLISH, kitchen.distanceKm), Icons.Rounded.Place)
            InfoPill(kitchen.cuisine.label, modifier = Modifier.weight(1f, fill = false))
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VegMark(kitchen.vegType)
            Text(kitchen.vegType.label, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.weight(1f))
            Text(
                if (kitchen.isOpen) "Cooking today" else "Closed today",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (kitchen.isOpen) scheme.primary else scheme.error
            )
        }
    }
}

@Composable
private fun InfoPill(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier) {
    Surface(modifier, RoundedCornerShape(50), MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) Icon(
                icon,
                null,
                Modifier.size(14.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun KitchenFacts(kitchen: Kitchen) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Fact("₹${kitchen.pricePerTiffin}", "Per tiffin", Modifier.weight(1f))
            Fact(kitchen.ratingCount.toString(), "Ratings", Modifier.weight(1f))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Rounded.Restaurant,
                null,
                Modifier.size(17.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                kitchen.mealTimes.joinToString(" · ") { it.label },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun Fact(value: String, label: String, modifier: Modifier = Modifier) {
    Surface(modifier, RoundedCornerShape(22.dp), MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TodayPreview(kitchen: Kitchen, date: MenuDate) {
    val meals = kitchen.setFor(date.day)?.meals.orEmpty()
    val first = kitchen.mealTimes.firstOrNull { it in meals }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle("A taste of today", "A little peek at what's cooking")
        if (!kitchen.isOpen || first == null) {
            Notice("No preview today", "Subscribe to explore the upcoming menu.")
        } else {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        first.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        meals[first].orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Full menu and delivery times are for members.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LockedAccess() {
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    Icons.Rounded.Lock,
                    null,
                    Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Make it a daily ritual",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                "Unlock member access to plan your meals ahead. Pay separately for each tiffin.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Perk(Icons.Rounded.DateRange, "Weekly menu", "Explore all seven days of meals.")
            Perk(Icons.Rounded.Schedule, "Delivery slots", "See the windows for each meal.")
            Perk(Icons.Rounded.Restaurant, "Tiffin booking", "Book multiple meals for one day.")
        }
    }
}

@Composable
private fun Perk(icon: ImageVector, title: String, body: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        ) {
            Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun MemberCard() {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.primaryContainer) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Rounded.CheckCircle,
                null,
                Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "You're subscribed",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Weekly menus and delivery slots are unlocked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayPicker(dates: List<MenuDate>, selectedKey: String, onSelect: (MenuDate) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(dates, key = { it.key }) { date ->
            val active = date.key == selectedKey
            val color by animateColorAsState(
                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                tween(180), label = "dayColor"
            )
            val content by animateColorAsState(
                if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                tween(180), label = "dayText"
            )
            Surface(
                modifier = Modifier
                    .width(60.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .semantics { selected = active }
                    .tactile(Heft.Light) { onSelect(date) },
                shape = RoundedCornerShape(20.dp),
                color = color,
                contentColor = content
            ) {
                Column(
                    Modifier.padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        if (date.today) "Today" else date.day.label,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        date.number,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DayMenu(kitchen: Kitchen, date: MenuDate) {
    AnimatedContent(
        targetState = date,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
        label = "dayMenu"
    ) { shown ->
        val meals = kitchen.setFor(shown.day)?.meals.orEmpty()
        val served = kitchen.mealTimes.filter { it in meals }
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    shown.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (served.isEmpty()) {
                    Text(
                        "No meals scheduled",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    served.forEachIndexed { index, meal ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                meal.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(meals[meal].orEmpty(), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlotCard(
    meal: MealTime,
    quantity: Int,
    price: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit
) {
    val active = quantity > 0 && enabled
    val color by animateColorAsState(
        if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        tween(180), label = "slotColor"
    )
    val content by animateColorAsState(
        if (!enabled) MaterialTheme.colorScheme.onSurfaceVariant
        else if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
        tween(180), label = "slotText"
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = color,
        contentColor = content
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    meal.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(meal.window, style = MaterialTheme.typography.bodySmall)
                Text(
                    if (active) "₹${price * quantity}" else "₹$price per tiffin",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (enabled) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CountButton(
                            Icons.Rounded.Remove,
                            "Remove ${meal.label} tiffin",
                            quantity > 0
                        ) {
                            onChange(quantity - 1)
                        }
                        Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                            AnimatedContent(
                                targetState = quantity,
                                transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(100)) },
                                label = "mealQuantity"
                            ) { count ->
                                Text(
                                    count.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        CountButton(Icons.Rounded.Add, "Add ${meal.label} tiffin", quantity < 5) {
                            onChange(quantity + 1)
                        }
                    }
                }
            } else {
                Text("Unavailable", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CountButton(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .tactile(Heft.Light, enabled, onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = LocalContentColor.current.copy(alpha = if (enabled) 1f else 0.38f)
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
private fun Receipt(summary: String) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Rounded.Check,
                null,
                Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Last demo booking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    "Confirmed locally. No real order placed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
private fun Notice(title: String, body: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SubscribeBar(onSubscribe: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 6.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "₹1 trial",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Then ₹249/month after 24 hours",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CustomButton("Subscribe", onSubscribe, heft = Heft.Heavy)
        }
    }
}

@Composable
private fun BookingBar(total: Int, quantity: Int, slots: Int, onClick: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 6.dp) {
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "₹$total",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (quantity == 0) "Add a meal to begin" else "$quantity ${if (quantity == 1) "tiffin" else "tiffins"} · $slots ${if (slots == 1) "slot" else "slots"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CustomButton("Review booking", onClick, heft = Heft.Heavy, enabled = quantity > 0)
        }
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

private data class MenuDate(
    val key: String,
    val day: Day,
    val number: String,
    val label: String,
    val today: Boolean
)

private val ist = TimeZone.getTimeZone("Asia/Kolkata")

private fun Calendar.dateText(pattern: String): String =
    SimpleDateFormat(pattern, Locale.ENGLISH).apply {
        timeZone = ist
    }.format(time)

private fun menuDates(now: Calendar): List<MenuDate> = List(7) { offset ->
    val date = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
    val day = Day.entries[(date.get(Calendar.DAY_OF_WEEK) + 5) % 7]
    MenuDate(
        date.dateText("yyyy-MM-dd"),
        day,
        date.get(Calendar.DAY_OF_MONTH).toString(),
        date.dateText("EEE, d MMM"),
        offset == 0
    )
}

private fun canBook(kitchen: Kitchen, date: MenuDate, meal: MealTime, now: Calendar): Boolean {
    if (meal !in kitchen.mealTimes || kitchen.setFor(date.day)?.meals?.containsKey(meal) != true) return false
    val today = now.dateText("yyyy-MM-dd")
    if (date.key < today) return false
    if (date.key > today) return true
    if (!kitchen.isOpen) return false
    val start = when (meal) {
        MealTime.BREAKFAST -> 7 * 60 + 30
        MealTime.LUNCH -> 12 * 60
        MealTime.DINNER -> 19 * 60 + 30
    }
    return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE) < start
}

private fun String.initials(): String =
    split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }
        .joinToString("")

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
