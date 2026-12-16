package com.example.tiffin.data

import android.content.Context
import com.example.tiffin.ui.models.Kitchen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class KitchenRepository private constructor(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private var cache: List<Kitchen>? = null

    suspend fun kitchens(): List<Kitchen> = cache ?: withContext(Dispatchers.IO) {
        delay(350)                             //simulating list loading
        val text = context.assets.open("kitchens.json").bufferedReader().use { it.readText() }
        json.decodeFromString<List<Kitchen>>(text)
    }.also { cache = it }

    suspend fun kitchen(id: String): Kitchen? =
        kitchens().firstOrNull { it.id == id }

    companion object {
        @Volatile
        private var instance: KitchenRepository? = null

        fun get(context: Context): KitchenRepository =
            instance ?: synchronized(this) {
                instance ?: KitchenRepository(context.applicationContext)
                    .also { instance = it }
            }
    }
}
