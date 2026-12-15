package com.example.tiffin.ui.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class MealTime(val label: String, val window: String) {
    @SerialName("breakfast") BREAKFAST("Breakfast", "7:30 – 9:30 AM"),
    @SerialName("lunch") LUNCH("Lunch", "12:00 – 2:00 PM"),
    @SerialName("dinner") DINNER("Dinner", "7:30 – 9:30 PM")
}