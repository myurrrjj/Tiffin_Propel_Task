package com.example.tiffin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.ui.models.Day
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealSet
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.models.VegType
import com.example.tiffin.ui.sampleKitchens
import com.example.tiffin.ui.theme.TiffinTheme
import java.util.Calendar

fun Kitchen.setFor(day: Day): MealSet? = sets.firstOrNull { day in it.days }

fun currentDay(): Day = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.MONDAY -> Day.MON
    Calendar.TUESDAY -> Day.TUE
    Calendar.WEDNESDAY -> Day.WED
    Calendar.THURSDAY -> Day.THU
    Calendar.FRIDAY -> Day.FRI
    Calendar.SATURDAY -> Day.SAT
    else -> Day.SUN
}

@Composable
fun KitchenCard(
    kitchen: Kitchen,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    day: Day = currentDay()
) {
    val shape = RoundedCornerShape(26.dp)
    val set = kitchen.setFor(day)
    val served = kitchen.mealTimes.mapNotNull { meal -> set?.meals?.get(meal)?.let { meal to it } }
    Box(modifier = modifier
        .fillMaxWidth()
        .tactile(Heft.Light, onClick = onClick)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .sharedBoundsFor(SharedKeys.container(kitchen.id), container = true)
                .background(MaterialTheme.colorScheme.surfaceContainerLow, shape)
        )
        Column(
            modifier = Modifier
                .clip(shape)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Avatar(kitchen)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = kitchen.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .sharedBoundsFor(SharedKeys.name(kitchen.id))
                        )
                        Spacer(Modifier.width(6.dp))
                        RatingBadge(
                            rating = kitchen.rating,
                            modifier = Modifier.sharedBoundsFor(SharedKeys.rating(kitchen.id))
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        VegMark(kitchen.vegType)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = listOfNotNull(
                                kitchen.chefName ?: "Home kitchen",
                                kitchen.cuisine.label,
                                "%.1f km".format(kitchen.distanceKm)
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            DishLine(served = served, isOpen = kitchen.isOpen)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "₹${kitchen.pricePerTiffin}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = "per tiffin",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = kitchen.mealTimes.joinToString(" · ") { it.label },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DishLine(served: List<Pair<MealTime, String>>, isOpen: Boolean) {
    val first = served.firstOrNull()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = when {
                first != null -> "${first.first.label} · ${first.second}"
                isOpen -> "No tiffin today"
                else -> "Closed today"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        when {
            !isOpen && first != null -> Text(
                text = "Closed",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error
            )

            served.size > 1 -> Text(
                text = "+${served.size - 1} more",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun Avatar(kitchen: Kitchen) {
    val scheme = MaterialTheme.colorScheme
    val colors = if (kitchen.isOpen) {
        listOf(scheme.primaryContainer, scheme.tertiaryContainer)
    } else {
        listOf(scheme.surfaceContainerHighest, scheme.surfaceContainerHigh)
    }
    Box(
        modifier = Modifier
            .size(44.dp)
            .sharedBoundsFor(SharedKeys.avatar(kitchen.id))
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = kitchen.name.initials(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (kitchen.isOpen) scheme.onPrimaryContainer else scheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RatingBadge(rating: Float, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = rating.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun VegMark(vegType: VegType) {
    val color = when (vegType) {
        VegType.VEG -> Color(0xFF2E7D32)
        VegType.EGG -> Color(0xFFB8860B)
        VegType.NON_VEG -> Color(0xFFC62828)
    }
    Box(
        modifier = Modifier
            .size(12.dp)
            .border(1.5.dp, color, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier
            .size(6.dp)
            .background(color, CircleShape))
    }
}

private fun String.initials(): String =
    split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun KitchenCardPreview() {
    TiffinTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            KitchenCard(kitchen = sampleKitchens[0], onClick = {}, day = Day.MON)
        }
    }
}

@Preview(showBackground = true, widthDp = 380)
@Composable
private fun KitchenCardClosedPreview() {
    TiffinTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            KitchenCard(kitchen = sampleKitchens[3], onClick = {}, day = Day.MON)
        }
    }
}