package com.example.tiffin

import android.util.Log

interface Analytics {
    fun log(
        event: String,
        params: Map<String, Any?> = emptyMap()
    )
}

object LogcatAnalytics : Analytics {

    override fun log(
        event: String,
        params: Map<String, Any?>
    ) {
        val details = params.entries
            .filter { it.value != null }
            .joinToString(" | ") { "${it.key}=${it.value}" }

        Log.i(
            "TiffinAnalytics",
            if (details.isEmpty()) event else "$event | $details"
        )
    }
}
