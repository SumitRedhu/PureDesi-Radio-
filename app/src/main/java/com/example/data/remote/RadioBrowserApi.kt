package com.example.data.remote

import android.util.Log
import com.example.data.model.Station
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

object RadioBrowserApi {
    private const val TAG = "RadioBrowserApi"
    private val SERVERS = listOf(
        "https://de1.api.radio-browser.info",
        "https://nl1.api.radio-browser.info",
        "https://at1.api.radio-browser.info"
    )

    suspend fun getPopularStations(countryCode: String = "IN", limit: Int = 60): Result<List<Station>> = withContext(Dispatchers.IO) {
        val code = countryCode.trim().uppercase(Locale.ROOT)
        val endpoint = if (code.isNotBlank() && code != "ALL") {
            "/json/stations/search?countrycode=$code&limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        } else {
            "/json/stations/search?limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        }
        fetchFromServers(endpoint)
    }

    suspend fun getPopularIndianStations(limit: Int = 60): Result<List<Station>> = getPopularStations("IN", limit)

    suspend fun searchStations(query: String, countryCode: String = "IN", limit: Int = 60): Result<List<Station>> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext getPopularStations(countryCode, limit)
        }
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val code = countryCode.trim().uppercase(Locale.ROOT)
        val endpoint = if (code.isNotBlank() && code != "ALL") {
            "/json/stations/search?countrycode=$code&name=$encoded&limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        } else {
            "/json/stations/search?name=$encoded&limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        }
        fetchFromServers(endpoint)
    }

    suspend fun searchIndianStations(query: String, limit: Int = 60): Result<List<Station>> = searchStations(query, "IN", limit)

    suspend fun searchByTagOrLanguage(tag: String, countryCode: String = "IN", limit: Int = 60): Result<List<Station>> = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(tag.trim().lowercase(Locale.ROOT), "UTF-8")
        val code = countryCode.trim().uppercase(Locale.ROOT)
        val endpoint = if (code.isNotBlank() && code != "ALL") {
            "/json/stations/search?countrycode=$code&tag=$encoded&limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        } else {
            "/json/stations/search?tag=$encoded&limit=$limit&order=clickcount&reverse=true&hidebroken=true"
        }
        fetchFromServers(endpoint)
    }

    private fun fetchFromServers(endpointPath: String): Result<List<Station>> {
        var lastException: Exception? = null

        for (baseServer in SERVERS) {
            var connection: HttpURLConnection? = null
            try {
                val fullUrl = "$baseServer$endpointPath"
                val url = URL(fullUrl)
                connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 6000
                    readTimeout = 6000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "PureDesiRadio/1.2")
                    setRequestProperty("Accept", "application/json")
                }

                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    val responseText = reader.use { it.readText() }
                    val stations = parseStationsJson(responseText)
                    return Result.success(stations)
                } else {
                    Log.w(TAG, "Server $baseServer returned HTTP $responseCode")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed connecting to $baseServer: ${e.message}")
                lastException = e
            } finally {
                connection?.disconnect()
            }
        }

        return Result.failure(lastException ?: Exception("Could not reach any Radio-Browser directory mirror."))
    }

    private fun parseStationsJson(jsonString: String): List<Station> {
        val stationList = mutableListOf<Station>()
        try {
            val array = JSONArray(jsonString)
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val rawUrl = obj.optString("url_resolved").ifBlank { obj.optString("url") }.trim()
                val name = obj.optString("name").trim()

                if (rawUrl.isBlank() || name.isBlank()) continue
                if (!rawUrl.startsWith("http://") && !rawUrl.startsWith("https://")) continue

                val uuid = obj.optString("stationuuid", "s_$i")
                val bitrate = obj.optInt("bitrate", 0)
                val codec = obj.optString("codec", "MP3").uppercase(Locale.ROOT)
                val state = obj.optString("state", "").trim()
                val country = obj.optString("country", "India").trim()
                val countryCode = obj.optString("countrycode", "IN").trim()
                val language = obj.optString("language", "Hindi")
                    .split(",")
                    .firstOrNull { it.isNotBlank() }
                    ?.trim()
                    ?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                    ?: "Indian"

                val tags = obj.optString("tags", "").trim()
                val clicks = obj.optInt("clickcount", 0)

                val freqLabel = when {
                    bitrate > 0 -> "$codec ${bitrate}k"
                    codec.isNotBlank() -> "$codec Stream"
                    else -> "Live Webcast"
                }

                val regionLabel = when {
                    state.isNotBlank() -> state
                    country.isNotBlank() -> country
                    else -> "Global"
                }

                val desc = buildString {
                    if (state.isNotBlank()) {
                        append("$state, $country • ")
                    } else if (country.isNotBlank()) {
                        append("$country • ")
                    }
                    if (tags.isNotBlank()) {
                        val previewTags = tags.split(",").take(3).joinToString(", ")
                        append(previewTags)
                    } else {
                        append("Community live stream from Radio-Browser directory")
                    }
                }

                stationList.add(
                    Station(
                        id = "rb_$uuid",
                        name = name,
                        streamUrl = rawUrl,
                        language = language,
                        category = if (state.isNotBlank()) state else "Online",
                        frequency = freqLabel,
                        description = desc,
                        isFavorite = false,
                        isCustom = true,
                        stateOrRegion = regionLabel,
                        country = country.ifBlank { "Global" }
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing Radio-Browser JSON", e)
        }
        return stationList
    }
}
