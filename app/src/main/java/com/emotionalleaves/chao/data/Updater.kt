package com.emotionalleaves.chao.data

import com.emotionalleaves.chao.core.Versions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

data class Update(val version: String, val apkUrl: String, val pageUrl: String, val notes: String)

/** Asks GitHub for the newest release. Any failure (offline, rate limit) just means "no update right now". */
object Updater {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun check(repo: String, current: String): Update? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = URL("https://api.github.com/repos/$repo/releases/latest").openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 8000
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            try {
                if (conn.responseCode != 200) return@runCatching null
                parse(conn.inputStream.bufferedReader().readText(), current)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun parse(body: String, current: String): Update? {
        val root = json.parseToJsonElement(body) as? JsonObject ?: return null
        val tag = root["tag_name"]?.jsonPrimitive?.contentOrNull ?: return null
        if (!Versions.isNewer(tag, current)) return null
        val apk = root["assets"]?.jsonArray
            ?.map { it.jsonObject }
            ?.firstOrNull { it["name"]?.jsonPrimitive?.contentOrNull?.endsWith(".apk") == true }
            ?.get("browser_download_url")?.jsonPrimitive?.contentOrNull ?: return null
        val page = root["html_url"]?.jsonPrimitive?.contentOrNull ?: apk
        val notes = root["body"]?.jsonPrimitive?.contentOrNull.orEmpty()
            .lines().map { it.trim().removePrefix("-").removePrefix("*").trim() }
            .firstOrNull { it.isNotBlank() && !it.startsWith("#") }.orEmpty()
        return Update(tag.removePrefix("v"), apk, page, notes)
    }
}
