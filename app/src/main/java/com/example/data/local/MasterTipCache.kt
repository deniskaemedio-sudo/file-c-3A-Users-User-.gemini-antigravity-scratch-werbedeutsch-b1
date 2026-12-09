package com.example.data.local

import android.content.Context
import com.example.data.ai.AiMasterTip
import com.example.data.ai.AiSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/**
 * Lightweight persistent local JSON cache for AI "Master Tip" explanations keyed by wordId.
 * Keeps Room schema completely untouched while surviving app restarts offline.
 */
class MasterTipCache(context: Context) {
    private val cacheFile = File(context.applicationContext.filesDir, "ai_master_tips_cache.json")
    private val ioMutex = Mutex()

    private val _tips = MutableStateFlow<Map<Long, AiMasterTip>>(emptyMap())
    val tips: StateFlow<Map<Long, AiMasterTip>> = _tips.asStateFlow()

    suspend fun loadFromDisk() = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            if (!cacheFile.exists()) return@withLock
            val parsed = runCatching {
                val root = JSONObject(cacheFile.readText(Charsets.UTF_8))
                val result = mutableMapOf<Long, AiMasterTip>()
                val keys = root.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val wordId = k.toLongOrNull() ?: continue
                    val obj = root.optJSONObject(k) ?: continue
                    val whereUsed = obj.optString("whereUsedRu").trim()
                    val difference = obj.optString("differenceRu").trim()
                    val phraseDe = obj.optString("extraPhraseDe").trim()
                    val phraseRu = obj.optString("extraPhraseRu").trim()
                    val sourceRaw = obj.optString("source", AiSource.CLOUD.name)
                    val source = AiSource.entries.firstOrNull { it.name == sourceRaw } ?: AiSource.CLOUD
                    if (whereUsed.isNotBlank() || difference.isNotBlank()) {
                        result[wordId] = AiMasterTip(
                            whereUsedRu = whereUsed,
                            differenceRu = difference,
                            extraPhraseDe = phraseDe,
                            extraPhraseRu = phraseRu,
                            source = source,
                            cachedAtMillis = obj.optLong("cachedAtMillis", 0L)
                        )
                    }
                }
                result.toMap()
            }.getOrNull()

            if (parsed != null) {
                // Preserve any tips added in-memory before loadFromDisk completed
                val merged = parsed.toMutableMap().apply { putAll(_tips.value) }
                _tips.value = merged
            }
        }
    }

    suspend fun putTip(wordId: Long, tip: AiMasterTip) = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            val updated = _tips.value.toMutableMap().apply {
                this[wordId] = tip.copy(cachedAtMillis = System.currentTimeMillis())
            }.toMap()
            _tips.value = updated
            persistMap(updated)
        }
    }

    private fun persistMap(map: Map<Long, AiMasterTip>) {
        runCatching {
            val root = JSONObject()
            map.forEach { (wordId, tip) ->
                val obj = JSONObject().apply {
                    put("whereUsedRu", tip.whereUsedRu)
                    put("differenceRu", tip.differenceRu)
                    put("extraPhraseDe", tip.extraPhraseDe)
                    put("extraPhraseRu", tip.extraPhraseRu)
                    put("source", tip.source.name)
                    put("cachedAtMillis", tip.cachedAtMillis)
                }
                root.put(wordId.toString(), obj)
            }
            val tmp = File(cacheFile.parentFile, "${cacheFile.name}.tmp")
            tmp.writeText(root.toString(), Charsets.UTF_8)
            if (!tmp.renameTo(cacheFile)) {
                cacheFile.writeText(root.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }
}
