package com.example.data.remote

import android.content.Context
import coil.ImageLoader
import coil.disk.DiskCache
import coil.memory.MemoryCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WebPhotoCandidate(
    val title: String,
    val thumbnailUrl: String,
    val fullUrl: String
)

sealed interface WebPhotoSearchResult {
    data class Success(val items: List<WebPhotoCandidate>) : WebPhotoSearchResult
    data object NetworkError : WebPhotoSearchResult
}

object WerbeImageLoaderFactory {
    const val USER_AGENT = "WerbeDeutschApp/1.0 (Android; Werbetechnik B1 Vocabulary)"

    @Volatile
    private var sharedOkHttp: OkHttpClient? = null

    @Volatile
    private var sharedImageLoader: ImageLoader? = null

    fun getOkHttpClient(): OkHttpClient {
        return sharedOkHttp ?: synchronized(this) {
            sharedOkHttp ?: OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .header("User-Agent", USER_AGENT)
                        .header("Accept", "application/json, image/*")
                        .build()
                    chain.proceed(request)
                }
                .build()
                .also { sharedOkHttp = it }
        }
    }

    fun getImageLoader(context: Context): ImageLoader {
        return sharedImageLoader ?: synchronized(this) {
            val appCtx = context.applicationContext
            sharedImageLoader ?: ImageLoader.Builder(appCtx)
                .okHttpClient { getOkHttpClient() }
                .memoryCache {
                    MemoryCache.Builder(appCtx)
                        .maxSizePercent(0.25)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(File(appCtx.cacheDir, "werbe_image_cache"))
                        .maxSizeBytes(120L * 1024L * 1024L) // 120 MB persistent offline disk cache
                        .build()
                }
                .respectCacheHeaders(false) // Keep cached images offline even if remote headers expire
                .crossfade(true)
                .build()
                .also { sharedImageLoader = it }
        }
    }
}

class WikimediaImageService(
    private val client: OkHttpClient = WerbeImageLoaderFactory.getOkHttpClient()
) {
    /**
     * 1) Try German Wikipedia REST summary endpoint:
     *    https://de.wikipedia.org/api/rest_v1/page/summary/{word}
     * 2) Fallback to Wikimedia Commons file search (~600px thumbnail).
     */
    suspend fun fetchBestImageUrl(germanWordWithoutArticle: String): String? = withContext(Dispatchers.IO) {
        val cleaned = germanWordWithoutArticle.trim()
        if (cleaned.isEmpty()) return@withContext null

        val wikiUrl = fetchGermanWikipediaSummaryImage(cleaned)
        if (!wikiUrl.isNullOrBlank()) {
            return@withContext wikiUrl
        }

        val commonsResult = searchWikimediaCommons(cleaned, limit = 8)
        if (commonsResult is WebPhotoSearchResult.Success) {
            commonsResult.items.firstOrNull()?.thumbnailUrl
        } else {
            null
        }
    }

    suspend fun fetchWikipediaLeadImage(term: String): String? = withContext(Dispatchers.IO) {
        val cleaned = term.trim()
        if (cleaned.isEmpty()) return@withContext null
        fetchGermanWikipediaSummaryImage(cleaned)
    }

    private fun fetchGermanWikipediaSummaryImage(term: String): String? {
        return runCatching {
            val encodedPath = URLEncoder.encode(term.replace(' ', '_'), "UTF-8")
                .replace("+", "%20")
            val url = "https://de.wikipedia.org/api/rest_v1/page/summary/$encodedPath"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", WerbeImageLoaderFactory.USER_AGENT)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@runCatching null
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return@runCatching null
                val json = JSONObject(body)
                if (json.optString("type") == "disambiguation") return@runCatching null

                val thumb = json.optJSONObject("thumbnail")?.optString("source").orEmpty()
                if (isRelevantPhotoCandidate(url = thumb, title = thumb)) {
                    return@runCatching thumb
                }
                val original = json.optJSONObject("originalimage")?.optString("source").orEmpty()
                if (isRelevantPhotoCandidate(url = original, title = original)) {
                    return@runCatching original
                }
                null
            }
        }.getOrNull()
    }

    suspend fun searchWikimediaCommons(
        query: String,
        limit: Int = 8
    ): WebPhotoSearchResult = withContext(Dispatchers.IO) {
        val cleaned = query.trim()
        if (cleaned.isEmpty()) return@withContext WebPhotoSearchResult.Success(emptyList())

        try {
            val encodedQuery = URLEncoder.encode(cleaned, "UTF-8")
            val requestLimit = (limit * 3).coerceIn(15, 30)
            val url = "https://commons.wikimedia.org/w/api.php" +
                "?action=query" +
                "&generator=search" +
                "&gsrsearch=$encodedQuery" +
                "&gsrnamespace=6" +
                "&gsrlimit=$requestLimit" +
                "&prop=imageinfo" +
                "&iiprop=url|mime" +
                "&iiurlwidth=600" +
                "&format=json"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", WerbeImageLoaderFactory.USER_AGENT)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext WebPhotoSearchResult.NetworkError
                }
                val body = response.body?.string().orEmpty()
                val root = JSONObject(body)
                val pages = root.optJSONObject("query")?.optJSONObject("pages")
                    ?: return@withContext WebPhotoSearchResult.Success(emptyList())

                val indexedItems = mutableListOf<Pair<Int, WebPhotoCandidate>>()
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val pageObj = pages.optJSONObject(key) ?: continue
                    val index = pageObj.optInt("index", 999)
                    val title = pageObj.optString("title", "")
                        .removePrefix("File:")
                        .removePrefix("Datei:")
                    val infoArr = pageObj.optJSONArray("imageinfo") ?: continue
                    if (infoArr.length() == 0) continue
                    val info = infoArr.optJSONObject(0) ?: continue
                    val mime = info.optString("mime", "").lowercase()
                    if (mime !in setOf("image/jpeg", "image/jpg", "image/png", "image/webp")) {
                        continue
                    }
                    val thumbUrl = info.optString("thumburl", "")
                    val fullUrl = info.optString("url", "")
                    val bestThumb = thumbUrl.ifBlank { fullUrl }
                    if (isRelevantPhotoCandidate(url = bestThumb, title = title) &&
                        !containsForbiddenKeyword(fullUrl)
                    ) {
                        indexedItems.add(
                            index to WebPhotoCandidate(
                                title = title,
                                thumbnailUrl = bestThumb,
                                fullUrl = fullUrl.ifBlank { bestThumb }
                            )
                        )
                    }
                }
                val sorted = indexedItems
                    .sortedBy { it.first }
                    .map { it.second }
                    .distinctBy { it.thumbnailUrl }
                    .take(limit)

                WebPhotoSearchResult.Success(sorted)
            }
        } catch (_: Exception) {
            WebPhotoSearchResult.NetworkError
        }
    }

    private fun isRelevantPhotoCandidate(url: String, title: String): Boolean {
        if (!url.startsWith("https://")) return false
        val lowerUrl = url.lowercase()
        val lowerTitle = title.lowercase()

        // Reject SVGs (including PNG-rendered thumbnails of .svg files on Wikimedia)
        if (lowerUrl.contains(".svg") || lowerTitle.endsWith(".svg")) return false

        val hasRasterExtension = lowerUrl.contains(".jpg") ||
            lowerUrl.contains(".jpeg") ||
            lowerUrl.contains(".png") ||
            lowerUrl.contains(".webp")
        if (!hasRasterExtension) return false

        if (containsForbiddenKeyword(lowerTitle) || containsForbiddenKeyword(lowerUrl)) {
            return false
        }
        return true
    }

    private fun containsForbiddenKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return FORBIDDEN_KEYWORDS.any { keyword -> lower.contains(keyword) }
    }

    companion object {
        private val FORBIDDEN_KEYWORDS = listOf(
            "engraving",
            "woodcut",
            "painting",
            "portrait",
            "soldier",
            "army",
            "coat_of_arms",
            "coat of arms",
            "logo",
            "flag",
            "map",
            "wappen",
            "stich",
            "gravur"
        )
    }
}
