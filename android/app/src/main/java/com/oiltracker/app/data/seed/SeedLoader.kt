package com.oiltracker.app.data.seed

import android.content.Context
import kotlinx.serialization.json.Json

class SeedLoader(
    private val context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun load(): SeedFile {
        val text = context.assets.open("seed.json").bufferedReader().use { it.readText() }
        return json.decodeFromString(text)
    }
}
