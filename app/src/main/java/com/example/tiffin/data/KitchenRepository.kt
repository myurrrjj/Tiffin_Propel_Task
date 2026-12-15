package com.example.tiffin.data

import android.content.Context
import com.example.tiffin.ui.models.Kitchen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class KitchenRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun kitchens(): List<Kitchen> = withContext(Dispatchers.IO) {
        delay(350)
        val text = context.assets.open("kitchens.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<Kitchen>>(text)
    }
}
