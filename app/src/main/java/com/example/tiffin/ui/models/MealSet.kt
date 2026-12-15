package com.example.tiffin.ui.models

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class MealSet(
    val id: String,
    val days: List<Day>,
    val meals: Map<MealTime, String>
)