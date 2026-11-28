
package com.rahmouni.tv

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.net.URLEncoder

class XtreamApi(
    private val server: String,
    private val username: String,
    private val password: String
) {

    private val client = OkHttpClient()

    fun getLiveChannels(): List<Channel> {
        val base = server.trimEnd('/')

        val url = "$base/player_api.php?username=${encode(username)}" +
                "&password=${encode(password)}&action=get_live_streams"

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Server error: ${response.code}")
            }

            val body = response.body?.string()
                ?: throw Exception("Empty response")

            val json = JSONArray(body)
            val channels = mutableListOf<Channel>()

            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)

                val id = item.optString("stream_id")
                val name = item.optString("name")
                val logo = item.optString("stream_icon")
                val category = item.optString("category_name", "Live TV")

                val streamUrl =
                    "$base/live/$username/$password/$id.ts"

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
