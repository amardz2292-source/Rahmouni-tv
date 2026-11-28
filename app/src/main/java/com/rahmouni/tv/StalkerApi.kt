
package com.rahmouni.tv

import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder

class StalkerApi(
    private val portalUrl: String,
    private val macAddress: String
) {

    private val client = OkHttpClient()

    private var token: String = ""

    fun handshake(): String {
        val url = portalUrl.trimEnd('/') +
                "/server/load.php?type=stb&action=handshake"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0")
            .header("Cookie", "mac=$macAddress; stb_lang=en")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Portal error: ${response.code}")
            }

            val body = response.body?.string()
                ?: throw Exception("Empty response")

            val match = Regex("\"token\"\\s*:\\s*\"([^\"]+)\"")
                .find(body)

            token = match?.groupValues?.get(1)
                ?: throw Exception("Token not found")

            return token
        }
    }

    fun getProfile(): String {
        if (token.isEmpty()) {
            handshake()
        }

        val url = portalUrl.trimEnd('/') +
                "/server/load.php?type=stb&action=get_profile"

        val request = Request.Builder()
            .url(url)
            .header("Authorization", "Bearer $token")
            .header("Cookie", "mac=$macAddress")
            .header("User-Agent", "Mozilla/5.0")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Profile error: ${response.code}")
            }

            return response.body?.string()
                ?: throw Exception("Empty response")
        }
    }
}
