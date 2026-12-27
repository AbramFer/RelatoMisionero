package misionero.y.rumbo.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import misionero.y.rumbo.model.ContentManifest
import misionero.y.rumbo.model.QuarterData
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Configura aquí la URL base de GitHub Pages (o tu servidor) para actualizar
 * trimestres automáticamente sin publicar una nueva versión en Google Play.
 *
 * Estructura esperada en remoto:
 *   {REMOTE_BASE_URL}/content/manifest.json
 *   {REMOTE_BASE_URL}/content/es/2027-q1.json
 *   {REMOTE_BASE_URL}/content/es/2027-q2.json
 */
object RemoteContentConfig {
    const val REMOTE_BASE_URL: String = "https://abramfer.github.io/RelatoMisionero"
    const val PRIVACY_POLICY_URL: String = "https://abramfer.github.io/relato-misionero/privacidad.html"
}

sealed class SyncResult {
    data class Success(val updatedQuarters: Int) : SyncResult()
    data object NotConfigured : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class MissionRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val cacheRoot: File
        get() = File(context.filesDir, "mission_cache").apply { mkdirs() }

    suspend fun loadManifest(): ContentManifest = withContext(Dispatchers.IO) {
        val cached = File(cacheRoot, "content/manifest.json")
        val raw = if (cached.exists()) {
            cached.readText(Charsets.UTF_8)
        } else {
            context.assets.open("content/manifest.json").bufferedReader().use { it.readText() }
        }
        json.decodeFromString(ContentManifest.serializer(), raw)
    }

    suspend fun loadQuarter(
        quarterId: String,
        language: String = "es"
    ): QuarterData = withContext(Dispatchers.IO) {
        val relativePath = "content/$language/$quarterId.json"
        val cached = File(cacheRoot, relativePath)
        val raw = if (cached.exists()) {
            cached.readText(Charsets.UTF_8)
        } else {
            context.assets.open(relativePath).bufferedReader().use { it.readText() }
        }
        json.decodeFromString(QuarterData.serializer(), raw)
    }

    suspend fun syncFromRemote(language: String = "es"): SyncResult = withContext(Dispatchers.IO) {
        val baseUrl = RemoteContentConfig.REMOTE_BASE_URL.trimEnd('/')
        if (baseUrl.isEmpty()) {
            return@withContext SyncResult.NotConfigured
        }

        try {
            val manifestRaw = fetchUrlText("$baseUrl/content/manifest.json")
            val remoteManifest = json.decodeFromString(ContentManifest.serializer(), manifestRaw)
            writeCacheFile("content/manifest.json", manifestRaw)

            var updatedCount = 0
            for (quarter in remoteManifest.quarters) {
                val path = quarter.languages[language]
                    ?: quarter.languages[remoteManifest.defaultLanguage]
                    ?: continue
                val quarterRaw = fetchUrlText("$baseUrl/$path")
                // Validate JSON before saving to cache
                json.decodeFromString(QuarterData.serializer(), quarterRaw)
                writeCacheFile(path, quarterRaw)
                updatedCount++
            }
            SyncResult.Success(updatedCount)
        } catch (e: Exception) {
            SyncResult.Error(e.message ?: "No se pudo conectar para sincronizar")
        }
    }

    private fun fetchUrlText(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
        }
        return try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun writeCacheFile(relativePath: String, content: String) {
        val target = File(cacheRoot, relativePath)
        target.parentFile?.mkdirs()
        target.writeText(content, Charsets.UTF_8)
    }
}
