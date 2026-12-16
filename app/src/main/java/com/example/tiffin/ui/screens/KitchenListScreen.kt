package com.example.tiffin.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiffin.data.Subscription
import com.example.tiffin.ui.components.ButtonStyle
import com.example.tiffin.ui.components.CustomButton
import com.example.tiffin.ui.components.Heft
import com.example.tiffin.ui.components.KitchenCard
import com.example.tiffin.ui.components.KitchenFiltersSheet
import com.example.tiffin.ui.components.KitchenSearchBar
import com.example.tiffin.ui.components.currentDay
import com.example.tiffin.ui.models.Cuisine
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.theme.TiffinTheme

@Composable
fun KitchenListScreen(
    state: KitchenListUiState,
    onQueryChange: (String) -> Unit,
    onToggleFilter: (KitchenFilter) -> Unit,
    onToggleCuisine: (Cuisine) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    onKitchenClick: (Kitchen) -> Unit,
    modifier: Modifier = Modifier,
    subscription: Subscription? = null,
    onMembership: () -> Unit = {}
) {
    var filtersOpen by rememberSaveable { mutableStateOf(false) }
    val filtersActive = state.query.isNotBlank() || state.activeFilterCount > 0
    val visible = remember(state.kitchens, state.query, state.filters, state.cuisines) {
        state.kitchens.filtered(state.query, state.filters, state.cuisines)
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()) {
                Header(
                    count = visible.size,
                    subscription = subscription,
                    onMembership = onMembership
                )
                when {
                    state.isLoading -> LoadingState()
                    state.error != null -> ErrorState(message = state.error, onRetry = onRetry)
                    visible.isEmpty() -> EmptyState(
                        filtersActive = filtersActive,
                        onClearFilters = onClearFilters
                    )

                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 340.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 140.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(items = visible, key = { kitchen -> kitchen.id }) { kitchen ->
                            KitchenCard(
                                kitchen = kitchen,
                                onClick = { onKitchenClick(kitchen) },
                                modifier = Modifier.animateItem()
                            )
                        }
                    }
                }
            }
            KitchenSearchBar(
                query = state.query,
                onQueryChange = onQueryChange,
                activeCount = state.activeFilterCount,
                onFiltersClick = { filtersOpen = true },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }

    if (filtersOpen) {
        KitchenFiltersSheet(
            filters = state.filters,
            cuisines = state.cuisines,
            resultCount = visible.size,
            onToggleFilter = onToggleFilter,
            onToggleCuisine = onToggleCuisine,
            onClear = onClearFilters,
            onDismiss = { filtersOpen = false }
        )
    }
}

@Composable
private fun Header(
    count: Int,
    subscription: Subscription?,
    onMembership: () -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TiffinLogo()
            MembershipBadge(
                subscription?.subscribed == true,
                subscription,
                onMembership
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text(
                    text = "Today · ${currentDay().label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Text(
                text = "What's cooking near you?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "$count home kitchens, cooking today",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TiffinLogo() {
    val markColor = MaterialTheme.colorScheme.onPrimary
    val gradient = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Brush.linearGradient(gradient)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val gap = size.height * 0.12f
                val tier = (size.height - gap * 2f) / 3f
                repeat(3) { index ->
                    drawRoundRect(
                        color = markColor,
                        topLeft = Offset(0f, index * (tier + gap)),
                        size = Size(size.width, tier),
                        cornerRadius = CornerRadius(tier / 2f, tier / 2f)
                    )
                }
            }
        }
        Text(
            text = "tiffin",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
private fun LoadingState() {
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
            text = "Finding kitchens near you",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        Spacer(Modifier.size(20.dp))
        Text(
            text = "Kitchens didn't load",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(20.dp))
        CustomButton(text = "Try again", onClick = onRetry, heft = Heft.Heavy)
    }
}

@Composable
private fun EmptyState(filtersActive: Boolean, onClearFilters: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Restaurant,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(Modifier.size(20.dp))
        Text(
            text = if (filtersActive) "Nothing matches that" else "No kitchens cooking today",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = if (filtersActive) {
                "Try a different dish, or loosen a filter or two."
            } else {
                "The home kitchens near you are taking a break. Fresh tiffins tomorrow."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (filtersActive) {
            Spacer(Modifier.size(20.dp))
            CustomButton(
                text = "Clear filters",
                onClick = onClearFilters,
                style = ButtonStyle.Tonal,
                heft = Heft.Medium
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenListScreenPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState(kitchens = sampleKitchens),
            onQueryChange = {},
            onToggleFilter = {},
            onToggleCuisine = {},
            onClearFilters = {},
            onRetry = {},
            onKitchenClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 900, heightDp = 700)
@Composable
private fun KitchenListTabletPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState(kitchens = sampleKitchens),
            onQueryChange = {},
            onToggleFilter = {},
            onToggleCuisine = {},
            onClearFilters = {},
            onRetry = {},
            onKitchenClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenListLoadingPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState(isLoading = true),
            onQueryChange = {},
            onToggleFilter = {},
            onToggleCuisine = {},
            onClearFilters = {},
            onRetry = {},
            onKitchenClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 900)
@Composable
private fun KitchenListEmptyPreview() {
    TiffinTheme {
        KitchenListScreen(
            state = KitchenListUiState(kitchens = emptyList()),
            onQueryChange = {},
            onToggleFilter = {},
            onToggleCuisine = {},
            onClearFilters = {},
            onRetry = {},
            onKitchenClick = {}
        )
    }
}
