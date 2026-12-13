package com.lastwave.app.data.admin

import com.lastwave.app.VoidDevLinks
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

/** One day in the 7-day visitors chart. */
data class AdminDayViews(val day: String, val views: Int)

/** One page path and how often it was opened. */
data class AdminPageViews(val path: String, val views: Int)

/** A notice sent to the site banner: the active one or a history entry. */
data class AdminNotice(val id: String, val message: String, val level: String, val createdAt: String)

data class AdminStats(
    val totalViews: Int,
    val todayViews: Int,
    val todayVisitors: Int,
    val lastSeen: String?,
    val last7: List<AdminDayViews>,
    val topPages: List<AdminPageViews>,
    val notice: AdminNotice?,
    val history: List<AdminNotice>,
)

/**
 * Outcome of an admin call. The name gate is checked by the server, so a wrong
 * name arrives as [Unauthorized] rather than a local comparison.
 */
sealed interface AdminResult<out T> {
    data class Ok<T>(val value: T) : AdminResult<T>
    data object Unauthorized : AdminResult<Nothing>
    data class Failed(val message: String) : AdminResult<Nothing>
}

@Singleton
class AdminApi @Inject constructor(
    private val client: OkHttpClient,
) {
    suspend fun stats(name: String): AdminResult<AdminStats> =
        post(name, "stats") { parseStats(it) }

    suspend fun notify(name: String, message: String, level: String): AdminResult<AdminNotice> =
        post(name, "notify", "message" to message, "level" to level) {
            parseNotice(it.optJSONObject("notice") ?: JSONObject())
        }

    suspend fun clear(name: String): AdminResult<Unit> =
        post(name, "clear") { }

    private suspend fun <T> post(
        name: String,
        action: String,
        vararg extra: Pair<String, String>,
        parse: (JSONObject) -> T,
    ): AdminResult<T> = withContext(Dispatchers.IO) {
        val body = JSONObject()
            .put("name", name)
            .put("action", action)
        for ((key, value) in extra) body.put(key, value)
        val request = Request.Builder()
            .url("${VoidDevLinks.WEBSITE_URL.trimEnd('/')}/api/admin")
            .post(body.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()
        try {
            client.newCall(request).execute().use { response ->
                when {
                    response.code == 401 -> AdminResult.Unauthorized
                    !response.isSuccessful -> AdminResult.Failed("HTTP ${response.code}")
                    else -> {
                        val json = JSONObject(response.body?.string().orEmpty())
                        if (json.optBoolean("ok")) AdminResult.Ok(parse(json))
                        else AdminResult.Failed(json.optString("error", "Request failed"))
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            AdminResult.Failed(e.message ?: "Network error")
        }
    }

    private fun parseStats(json: JSONObject): AdminStats = AdminStats(
        totalViews = json.optInt("totalViews"),
        todayViews = json.optInt("todayViews"),
        todayVisitors = json.optInt("todayVisitors"),
        lastSeen = json.optString("lastSeen").ifBlank { null },
        last7 = json.optJSONArray("last7").objects { AdminDayViews(it.optString("day"), it.optInt("views")) },
        topPages = json.optJSONArray("topPages").objects { AdminPageViews(it.optString("path"), it.optInt("views")) },
        notice = json.optJSONObject("notice")?.let(::parseNotice),
        history = json.optJSONArray("history").objects(::parseNotice),
    )

    private fun parseNotice(json: JSONObject): AdminNotice = AdminNotice(
        id = json.optString("id"),
        message = json.optString("message"),
        level = json.optString("level", "info"),
        createdAt = json.optString("createdAt"),
    )

    private companion object {
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}

private inline fun <T> JSONArray?.objects(transform: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return (0 until length()).mapNotNull { index -> optJSONObject(index)?.let(transform) }
}
