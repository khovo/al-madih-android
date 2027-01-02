package com.lastwave.app.almadih

import android.content.Context
import com.lastwave.app.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

/**
 * How many phones use the app: a random number made on this phone, and the version, sent at
 * most once a day. No account, no device identifier. Any failure is ignored; offline it is
 * simply tried again on a later start.
 */
object InstallCount {
    fun report(context: Context, http: OkHttpClient) {
        runCatching {
            val prefs = context.getSharedPreferences("almadih_count", Context.MODE_PRIVATE)
            val day = System.currentTimeMillis() / 86_400_000L
            if (prefs.getLong("day", -1) == day) return
            val id = prefs.getString("id", null)
                ?: UUID.randomUUID().toString().also { prefs.edit().putString("id", it).apply() }
            val body = """{"id":"$id","v":"${BuildConfig.VERSION_NAME}"}"""
                .toRequestBody("application/json".toMediaType())
            http.newCall(Request.Builder().url("$FUNCTIONS_URL/catalog?ping").post(body).build())
                .execute().use { if (it.isSuccessful) prefs.edit().putLong("day", day).apply() }
        }
    }
}
