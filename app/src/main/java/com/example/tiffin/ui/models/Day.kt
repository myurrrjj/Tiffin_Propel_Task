package com.example.tiffin.ui.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Day(val label: String) {
    @SerialName("mon") MON("Mon"),
    @SerialName("tue") TUE("Tue"),
    @SerialName("wed") WED("Wed"),
    @SerialName("thu") THU("Thu"),
    @SerialName("fri") FRI("Fri"),
    @SerialName("sat") SAT("Sat"),
    @SerialName("sun") SUN("Sun")
}