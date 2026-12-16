package com.example.tiffin.ui

import com.example.tiffin.ui.models.Cuisine
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.models.VegType

enum class KitchenFilter(val label: String, val group: String, val test: (Kitchen) -> Boolean) {
    Veg("Pure veg", "Diet", { it.vegType == VegType.VEG }),
    Egg("Egg", "Diet", { it.vegType == VegType.EGG }),
    NonVeg("Non-veg", "Diet", { it.vegType == VegType.NON_VEG }),
    Breakfast("Breakfast", "Meal", { MealTime.BREAKFAST in it.mealTimes }),
    Lunch("Lunch", "Meal", { MealTime.LUNCH in it.mealTimes }),
    Dinner("Dinner", "Meal", { MealTime.DINNER in it.mealTimes }),
    OpenNow("Open now", "Availability", { it.isOpen }),
    Under2Km("Under 2 km", "Distance", { it.distanceKm <= 2.0 }),
    Under120("Under ₹120", "Price", { it.pricePerTiffin <= 120 }),
    TopRated("4.5 and up", "Rating", { it.rating >= 4.5f })
}

fun List<Kitchen>.filtered(
    query: String,
    filters: Set<KitchenFilter>,
    cuisines: Set<Cuisine>
): List<Kitchen> {
    val needle = query.trim()
    val diets = filters.filter { it.group == "Diet" }
    val others = filters.filter { it.group != "Diet" }

    return filter { kitchen ->
        (diets.isEmpty() || diets.any { it.test(kitchen) }) &&
                others.all { it.test(kitchen) } &&
                (cuisines.isEmpty() || kitchen.cuisine in cuisines) &&
                (needle.isEmpty() || kitchen.matches(needle))
    }
}

private fun Kitchen.matches(needle: String): Boolean =
    name.contains(needle, ignoreCase = true) ||
            cuisine.label.contains(needle, ignoreCase = true) ||
            chefName?.contains(needle, ignoreCase = true) == true ||
            sets.any { set -> set.meals.values.any { it.contains(needle, ignoreCase = true) } }
