package com.example.tiffin.ui.models

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class Kitchen(
    val id: String,
    val name: String,
    val chefName: String? = null,
    val cuisine: Cuisine,
    val vegType: VegType,
    val distanceKm: Double,
    val rating: Float,
    val ratingCount: Int,
    val pricePerTiffin: Int,
    val mealTimes: List<MealTime>,
    val sets: List<MealSet>,
    val isOpen: Boolean
)