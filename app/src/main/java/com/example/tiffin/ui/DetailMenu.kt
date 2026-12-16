package com.example.tiffin.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.setFor
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.theme.TiffinTheme
import java.util.Calendar

@Composable
internal fun DayPicker(dates: List<MenuDate>, selectedKey: String, onSelect: (MenuDate) -> Unit) {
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
internal fun DayMenu(kitchen: Kitchen, date: MenuDate) {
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
internal fun SlotCard(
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

@Preview(showBackground = true, widthDp = 400)
@Composable
private fun DetailMenuPreview() {
    val kitchen = sampleKitchens[0]
    val dates = menuDates(Calendar.getInstance(deviceZone))

    TiffinTheme {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            DayPicker(dates, dates.first().key) {}
            DayMenu(kitchen, dates.first())
            SlotCard(
                meal = kitchen.mealTimes.first(),
                quantity = 2,
                price = kitchen.pricePerTiffin,
                enabled = true,
                onChange = {}
            )
        }
    }
}
