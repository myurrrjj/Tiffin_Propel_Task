package com.example.tiffin.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.SharedKeys
import com.example.tiffin.ui.components.VegMark
import com.example.tiffin.ui.components.currentDay
import com.example.tiffin.ui.components.setFor
import com.example.tiffin.ui.components.sharedBoundsFor
import com.example.tiffin.ui.components.tactile
import com.example.tiffin.ui.models.Day
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealSet
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.theme.TiffinTheme

@Composable
fun KitchenDetailScreen(
    kitchenId: String,
    state: KitchenDetailUiState,
    onBack: () -> Unit,
    onSubscribe: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val kitchen = state.kitchen
    Surface(modifier = modifier.fillMaxSize(), color = Color.Transparent) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .sharedBoundsFor(SharedKeys.container(kitchenId), container = true)
                    .background(MaterialTheme.colorScheme.surface)
            )
            Column(modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()) {
                TopBar(onBack = onBack)
                when {
                    state.isLoading -> LoadingBlock()
                    state.error != null -> ErrorBlock(message = state.error, onRetry = onRetry)
                    kitchen != null -> {
                        Body(kitchen = kitchen, modifier = Modifier.weight(1f))
                        SubscribeBar(kitchen = kitchen, onSubscribe = onSubscribe)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .tactile(Heft.Medium, onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun Body(kitchen: Kitchen, modifier: Modifier = Modifier) {
    val today = currentDay()
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Hero(kitchen = kitchen) }
        item {
            Text(
                text = "This week",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 6.dp)
            )
        }
        items(items = Day.entries) { day ->
            WeekRow(
                day = day,
                set = kitchen.setFor(day),
                isToday = day == today,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun Hero(kitchen: Kitchen) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .sharedBoundsFor(SharedKeys.avatar(kitchen.id))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.tertiaryContainer
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = kitchen.name.initials(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = kitchen.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedBoundsFor(SharedKeys.name(kitchen.id))
                )
                Text(
                    text = kitchen.chefName?.let { "by $it" } ?: "Home kitchen",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoPill(
                text = kitchen.rating.toString(),
                icon = Icons.Rounded.Star,
                modifier = Modifier.sharedBoundsFor(SharedKeys.rating(kitchen.id))
            )
            InfoPill(text = "%.1f km".format(kitchen.distanceKm), icon = Icons.Rounded.Place)
            InfoPill(text = kitchen.cuisine.label)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            VegMark(kitchen.vegType)
            Spacer(Modifier.width(8.dp))
            Text(
                text = kitchen.vegType.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = kitchen.mealTimes.joinToString(" · ") { it.label },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun InfoPill(text: String, icon: ImageVector? = null, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(13.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(5.dp))
            }
            Text(text = text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun WeekRow(day: Day, set: MealSet?, isToday: Boolean, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val contentColor = if (isToday) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = day.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
                if (isToday) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelSmall,
                        color = contentColor
                    )
                }
            }
            if (set == null) {
                Text(
                    text = "Closed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                set.meals.forEach { (meal, dish) ->
                    MealLine(meal = meal, dish = dish, isToday = isToday)
                }
            }
        }
    }
}

@Composable
private fun MealLine(meal: MealTime, dish: String, isToday: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Text(
            text = meal.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(70.dp)
        )
        Text(
            text = dish,
            style = MaterialTheme.typography.bodySmall,
            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SubscribeBar(kitchen: Kitchen, onSubscribe: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shadowElevation = 14.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "₹${kitchen.pricePerTiffin}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " per tiffin",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
                Text(
                    text = "₹1 today, then ₹249 a month",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CustomButton(text = "Subscribe", onClick = onSubscribe, heft = Heft.Heavy)
        }
    }
}

@Composable
private fun LoadingBlock() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            strokeWidth = 3.dp
        )
        Spacer(Modifier.size(18.dp))
        Text(
            text = "Opening this kitchen",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorBlock(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.size(20.dp))
        CustomButton(text = "Try again", onClick = onRetry, heft = Heft.Heavy)
    }
}

private fun String.initials(): String =
    split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenDetailScreenPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            kitchenId = sampleKitchens[0].id,
            state = KitchenDetailUiState(kitchen = sampleKitchens[0], isLoading = false),
            onBack = {},
            onSubscribe = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenDetailLoadingPreview() {
    TiffinTheme {
        KitchenDetailScreen(
            kitchenId = "k01",
            state = KitchenDetailUiState(isLoading = true),
            onBack = {},
            onSubscribe = {},
            onRetry = {}
        )
    }
}