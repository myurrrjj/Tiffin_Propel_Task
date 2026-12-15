package com.example.tiffin.ui.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Cuisine(val label: String) {
    @SerialName("north_indian") NORTH_INDIAN("North Indian"),
    @SerialName("south_indian") SOUTH_INDIAN("South Indian"),
    @SerialName("gujarati") GUJARATI("Gujarati"),
    @SerialName("maharashtrian") MAHARASHTRIAN("Maharashtrian"),
    @SerialName("bengali") BENGALI("Bengali"),
    @SerialName("punjabi") PUNJABI("Punjabi"),
    @SerialName("jain") JAIN("Jain")
}