package com.example.tiffin.ui

import com.example.tiffin.ui.components.setFor
import com.example.tiffin.ui.models.Day
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealTime
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

internal data class MenuDate(
    val key: String,
    val day: Day,
    val number: String,
    val label: String,
    val today: Boolean
)

internal val deviceZone get() = TimeZone.getDefault()

private fun Calendar.dateText(pattern: String): String =
    SimpleDateFormat(pattern, Locale.ENGLISH).apply {
        timeZone = deviceZone
    }.format(time)

internal fun menuDates(now: Calendar): List<MenuDate> = List(7) { offset ->
    val date = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
    val day = Day.entries[(date.get(Calendar.DAY_OF_WEEK) + 5) % 7]
    MenuDate(
        date.dateText("yyyy-MM-dd"),
        day,
        date.get(Calendar.DAY_OF_MONTH).toString(),
        date.dateText("EEE, d MMM"),
        offset == 0
    )
}

internal fun canBook(kitchen: Kitchen, date: MenuDate, meal: MealTime, now: Calendar): Boolean {
    if (meal !in kitchen.mealTimes || kitchen.setFor(date.day)?.meals?.containsKey(meal) != true) return false
    val today = now.dateText("yyyy-MM-dd")
    if (date.key < today) return false
    if (date.key > today) return true
    if (!kitchen.isOpen) return false
    val start = when (meal) {
        MealTime.BREAKFAST -> 7 * 60 + 30
        MealTime.LUNCH -> 12 * 60
        MealTime.DINNER -> 19 * 60 + 30
    }
    return now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE) < start
}
