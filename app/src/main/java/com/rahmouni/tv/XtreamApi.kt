
package com.rahmouni.tv

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class XtreamApi(
    private val server: String,
    private val username: String,
    private val password: String
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun getLiveChannels(): List<Channel> {
        val base = server.trimEnd('/')

        val url = "$base/player_api.php?username=${encode(username)}" +
                "&password=${encode(password)}&action=get_live_streams"

        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "RahmouniTV/1.0")
            .build()

        client.newCall(request).execute().use { response ->

            if (!response.isSuccessful) {
                throw Exception("خطأ في الخادم: ${response.code}")
            }

            val body = response.body?.string()
                ?: throw Exception("استجابة فارغة من الخادم")

            val json = JSONArray(body)
            val channels = mutableListOf<Channel>()

            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)

                val id = item.optString("stream_id")
                val name = item.optString("name", "قناة بدون اسم")
                val logo = item.optString("stream_icon", "")
                val category = item.optString("category_name", "Live TV")

                if (id.isBlank()) continue

                val streamUrl =
                    "$base/live/${encode(username)}/${encode(password)}/$id.ts"

                channels.add(
                    Channel(
                        id = id,
                        name = name,
                        url = streamUrl,
                        logo = logo,
                        category = category
                    )
                )
            }

            return channels
        }
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }
}
