package com.example.tiffin.ui

import com.example.tiffin.ui.models.Cuisine
import com.example.tiffin.ui.models.Day
import com.example.tiffin.ui.models.Kitchen
import com.example.tiffin.ui.models.MealSet
import com.example.tiffin.ui.models.MealTime
import com.example.tiffin.ui.models.VegType

val sampleKitchens: List<Kitchen> = listOf(
    Kitchen(
        id = "k01",
        name = "Annapurna Ghar",
        chefName = "Sunita Kulkarni",
        cuisine = Cuisine.MAHARASHTRIAN,
        vegType = VegType.VEG,
        distanceKm = 0.8,
        rating = 4.6f,
        ratingCount = 312,
        pricePerTiffin = 110,
        mealTimes = listOf(MealTime.LUNCH, MealTime.DINNER),
        sets = listOf(
            MealSet(
                id = "A",
                days = Day.entries.toList(),
                meals = mapOf(
                    MealTime.LUNCH to "Varan Bhaat, Bhakri, Koshimbir",
                    MealTime.DINNER to "Pithla Bhakri, Thecha, Rice"
                )
            )
        ),
        isOpen = true
    ),
    Kitchen(
        id = "k03",
        name = "Amma's Tiffin",
        chefName = "Lakshmi Iyer",
        cuisine = Cuisine.SOUTH_INDIAN,
        vegType = VegType.VEG,
        distanceKm = 1.3,
        rating = 4.8f,
        ratingCount = 521,
        pricePerTiffin = 95,
        mealTimes = listOf(MealTime.BREAKFAST, MealTime.LUNCH, MealTime.DINNER),
        sets = listOf(
            MealSet(
                id = "A",
                days = Day.entries.toList(),
                meals = mapOf(
                    MealTime.BREAKFAST to "Idli, Sambar, Coconut Chutney",
                    MealTime.LUNCH to "Sambar Rice, Poriyal, Curd",
                    MealTime.DINNER to "Dosa, Tomato Chutney"
                )
            )
        ),
        isOpen = true
    ),
    Kitchen(
        id = "k02",
        name = "Kolhapuri Katta",
        chefName = null,
        cuisine = Cuisine.MAHARASHTRIAN,
        vegType = VegType.NON_VEG,
        distanceKm = 2.1,
        rating = 4.4f,
        ratingCount = 189,
        pricePerTiffin = 150,
        mealTimes = listOf(MealTime.LUNCH, MealTime.DINNER),
        sets = listOf(
            MealSet(
                id = "A",
                days = Day.entries.toList(),
                meals = mapOf(
                    MealTime.LUNCH to "Mutton Rassa, Bhakri, Rice",
                    MealTime.DINNER to "Chicken Sukka, Roti, Solkadhi"
                )
            )
        ),
        isOpen = true
    ),
    Kitchen(
        id = "k04",
        name = "Dilli Rasoi",
        chefName = "Rakesh Verma",
        cuisine = Cuisine.NORTH_INDIAN,
        vegType = VegType.NON_VEG,
        distanceKm = 3.4,
        rating = 4.2f,
        ratingCount = 96,
        pricePerTiffin = 170,
        mealTimes = listOf(MealTime.LUNCH, MealTime.DINNER),
        sets = listOf(
            MealSet(
                id = "A",
                days = Day.entries.toList(),
                meals = mapOf(
                    MealTime.LUNCH to "Butter Chicken, Naan, Rice",
                    MealTime.DINNER to "Chicken Curry, Roti, Salad"
                )
            )
        ),
        isOpen = false
    )
)