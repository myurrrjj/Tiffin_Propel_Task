package com.example.tiffin.ui.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class VegType(val label: String) {
    @SerialName("veg") VEG("Veg"),
    @SerialName("egg") EGG("Egg"),
    @SerialName("non_veg") NON_VEG("Non-veg")
}