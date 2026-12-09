package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

data class GermanVoiceOption(
    val voiceName: String,
    val displayLabelRu: String,
    val qualityBadgeRu: String,
    val isNetwork: Boolean,
    val isHighQuality: Boolean,
    val score: Int
)

enum class TtsSpeedPreset(
    val rate: Float,
    val labelRu: String
) {
    SLOW(0.82f, "0.8× Медленно"),
    NORMAL(0.94f, "0.95× Чётко"),
    NATIVE(1.06f, "1.05× Живой");

    companion object {
        fun closestTo(rate: Float): TtsSpeedPreset =
            entries.minByOrNull { kotlin.math.abs(it.rate - rate) } ?: NORMAL
    }
}

class GermanTtsManager(
    context: Context,
    private val onStatusMessage: (String) -> Unit = {}
) : TextToSpeech.OnInitListener {

    private val appContext: Context = context.applicationContext
    @Volatile
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false
    @Volatile
    private var isShutdown: Boolean = false
    @Volatile
    private var triedGoogleEngine: Boolean = false
    @Volatile
    private var activeEnginePackage: String = ""

    private data class SpeakFallbackRequest(
        val text: String,
        val rate: Float
    )

    private val pendingUtterances = ConcurrentHashMap<String, CompletableDeferred<Boolean>>()
    private val pendingOfflineFallbacks = ConcurrentHashMap<String, SpeakFallbackRequest>()
    private val russianLocale = Locale.forLanguageTag("ru-RU")

    private var preferredVoiceName: String = ""
    private var baseSpeechRate: Float = 0.94f

    private var rankedGermanVoices: List<Voice> = emptyList()
    private var bestGermanVoice: Voice? = null
    private var bestOfflineGermanVoice: Voice? = null
    private var secondaryGermanVoice: Voice? = null
    private var bestRussianVoice: Voice? = null

    private val _availableGermanVoices = MutableStateFlow<List<GermanVoiceOption>>(emptyList())
    val availableGermanVoices: StateFlow<List<GermanVoiceOption>> = _availableGermanVoices.asStateFlow()

    private val _activeVoiceSummary = MutableStateFlow("Загрузка голосов…")
    val activeVoiceSummary: StateFlow<String> = _activeVoiceSummary.asStateFlow()

    init {
        initPreferredEngine()
    }

    private fun initPreferredEngine() {
        val hasGoogleTts = isEngineInstalled(GOOGLE_TTS_PACKAGE)
        if (hasGoogleTts) {
            triedGoogleEngine = true
            activeEnginePackage = GOOGLE_TTS_PACKAGE
            tts = TextToSpeech(appContext, this, GOOGLE_TTS_PACKAGE)
        } else {
            triedGoogleEngine = false
            activeEnginePackage = ""
            tts = TextToSpeech(appContext, this)
        }
    }

    private fun isEngineInstalled(pkg: String): Boolean {
        return runCatching {
            val intent = Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE)
            val resolved = appContext.packageManager.queryIntentServices(intent, 0)
            resolved.any { it.serviceInfo?.packageName == pkg }
        }.getOrDefault(false)
    }

    override fun onInit(status: Int) {
        if (isShutdown) {
            runCatching { tts?.shutdown() }
            tts = null
            return
        }
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            isReady = true
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            engine.setLanguage(Locale.GERMANY)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    utteranceId?.let {
                        pendingOfflineFallbacks.remove(it)
                        pendingUtterances.remove(it)?.complete(true)
                    }
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    utteranceId?.let {
                        pendingOfflineFallbacks.remove(it)
                        pendingUtterances.remove(it)?.complete(false)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    handleUtteranceError(utteranceId)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    handleUtteranceError(utteranceId)
                }
            })
            refreshInstalledVoices()
        } else if (triedGoogleEngine) {
            // Google TTS failed to bind — seamlessly fall back to default system TTS engine
            triedGoogleEngine = false
            activeEnginePackage = ""
            runCatching { tts?.shutdown() }
            if (!isShutdown) {
                tts = TextToSpeech(appContext, this)
            }
        } else {
            isReady = false
            _activeVoiceSummary.value = "Озвучка недоступна на устройстве"
        }
    }

    private fun handleUtteranceError(utteranceId: String?) {
        if (utteranceId == null) return
        pendingUtterances.remove(utteranceId)?.complete(false)
        val fallback = pendingOfflineFallbacks.remove(utteranceId) ?: return
        val engine = tts ?: return
        if (!isReady || isShutdown) return
        val offlineVoice = bestOfflineGermanVoice ?: return
        applyVoice(engine, offlineVoice, Locale.GERMANY)
        engine.setSpeechRate(fallback.rate)
        engine.setPitch(1.0f)
        runCatching {
            engine.speak(fallback.text, TextToSpeech.QUEUE_FLUSH, null, "werbe_off_${UUID.randomUUID()}")
        }
    }

    fun configure(preferredVoiceName: String, speechRate: Float) {
        this.preferredVoiceName = preferredVoiceName.trim()
        this.baseSpeechRate = speechRate.coerceIn(0.65f, 1.25f)
        if (isReady) {
            updateActiveVoiceSelection()
        }
    }

    fun refreshInstalledVoices() {
        val engine = tts ?: return
        if (!isReady) return

        val allVoices = runCatching { engine.voices.orEmpty().toList() }.getOrDefault(emptyList())
        val installedGerman = allVoices.filter { v ->
            v.locale != null &&
                v.locale.language.equals("de", ignoreCase = true) &&
                !isVoiceNotInstalled(v)
        }

        val scored = installedGerman
            .map { v -> v to scoreGermanVoice(v) }
            .sortedByDescending { it.second }

        rankedGermanVoices = scored.map { it.first }
        bestGermanVoice = rankedGermanVoices.firstOrNull()
        bestOfflineGermanVoice = rankedGermanVoices.firstOrNull { !it.isNetworkConnectionRequired }

        // Build clean user-facing voice options (cap to top 8 best German voices so Settings stays tidy)
        val options = scored.take(8).mapIndexed { index, (voice, score) ->
            GermanVoiceOption(
                voiceName = voice.name,
                displayLabelRu = friendlyGermanVoiceLabel(voice, index + 1),
                qualityBadgeRu = qualityBadgeRu(voice),
                isNetwork = voice.isNetworkConnectionRequired,
                isHighQuality = voice.quality >= Voice.QUALITY_HIGH,
                score = score
            )
        }
        _availableGermanVoices.value = options

        // Pick best Russian voice too (for Hands-Free Audio mode)
        bestRussianVoice = allVoices
            .filter { v ->
                v.locale != null &&
                    v.locale.language.equals("ru", ignoreCase = true) &&
                    !isVoiceNotInstalled(v)
            }
            .maxByOrNull { v ->
                var s = v.quality
                if (v.locale.country.equals("RU", ignoreCase = true)) s += 100
                if (v.isNetworkConnectionRequired) s += 50
                s
            }

        updateActiveVoiceSelection()
    }

    private fun updateActiveVoiceSelection() {
        val engine = tts ?: return
        val primary = resolvePrimaryGermanVoice()
        secondaryGermanVoice = resolveSecondaryGermanVoice(primary)

        if (primary != null) {
            runCatching { engine.voice = primary }
            val option = _availableGermanVoices.value.firstOrNull { it.voiceName == primary.name }
            val engineLabel = if (activeEnginePackage == GOOGLE_TTS_PACKAGE) "Google HD" else "Система"
            val label = option?.displayLabelRu ?: friendlyGermanVoiceLabel(primary, 1)
            val badge = option?.qualityBadgeRu ?: qualityBadgeRu(primary)
            _activeVoiceSummary.value = "$engineLabel · $label ($badge)"
        } else {
            runCatching { engine.setLanguage(Locale.GERMANY) }
            _activeVoiceSummary.value = "Стандартный немецкий голос (de-DE)"
        }
    }

    private fun resolvePrimaryGermanVoice(): Voice? {
        if (preferredVoiceName.isNotBlank()) {
            rankedGermanVoices.firstOrNull { it.name == preferredVoiceName }?.let { return it }
        }
        return bestGermanVoice ?: bestOfflineGermanVoice
    }

    private fun resolveSecondaryGermanVoice(primary: Voice?): Voice? {
        if (rankedGermanVoices.size < 2) return null
        val primaryName = primary?.name
        val primaryIsFemale = primary?.let { guessIsFemaleGermanVoice(it.name) }
        // Prefer opposite-gender high-quality German voice for realistic two-speaker dialogues
        if (primaryIsFemale != null) {
            rankedGermanVoices.firstOrNull { candidate ->
                candidate.name != primaryName &&
                    guessIsFemaleGermanVoice(candidate.name) == !primaryIsFemale
            }?.let { return it }
        }
        return rankedGermanVoices.firstOrNull { it.name != primaryName }
    }

    private fun isVoiceNotInstalled(voice: Voice): Boolean {
        val features = voice.features ?: return false
        return features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
    }

    private fun scoreGermanVoice(voice: Voice): Int {
        val nameLower = voice.name.lowercase()
        var score = 0

        // Regional priority: Germany (de-DE) first
        if (voice.locale.country.equals("DE", ignoreCase = true)) {
            score += 120
        } else {
            score += 40
        }

        // Android voice quality tiers
        score += when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> 140
            voice.quality >= Voice.QUALITY_HIGH -> 100
            voice.quality >= Voice.QUALITY_NORMAL -> 40
            else -> -80
        }

        // Neural / network voices on Google Speech Services sound vastly more natural
        if (voice.isNetworkConnectionRequired || nameLower.contains("network")) {
            score += 85
        }
        if (nameLower.contains("neural") ||
            nameLower.contains("wavenet") ||
            nameLower.contains("natural") ||
            nameLower.contains("studio") ||
            nameLower.contains("hd")
        ) {
            score += 65
        }

        // Known crisp Google Speech Services German neural speaker profiles
        if (nameLower.contains("deg") ||
            nameLower.contains("nfh") ||
            nameLower.contains("deb") ||
            nameLower.contains("dgo")
        ) {
            score += 25
        }

        // Penalize robotic/legacy voices
        if (nameLower.contains("legacy") ||
            nameLower.contains("compact") ||
            nameLower.contains("pico") ||
            nameLower.contains("espeak") ||
            nameLower.contains("smt")
        ) {
            score -= 120
        }

        return score
    }

    private fun guessIsFemaleGermanVoice(voiceName: String): Boolean? {
        val lower = voiceName.lowercase()
        return when {
            lower.contains("deb") || lower.contains("nfh") || lower.contains("deu") || lower.contains("female") -> true
            lower.contains("deg") || lower.contains("dgo") || lower.contains("male") -> false
            else -> null
        }
    }

    private fun friendlyGermanVoiceLabel(voice: Voice, index: Int): String {
        val lower = voice.name.lowercase()
        val regionSuffix = when (voice.locale.country.uppercase()) {
            "AT" -> " · AT"
            "CH" -> " · CH"
            else -> ""
        }
        return when {
            lower.contains("deg") -> "Макс (муж.)$regionSuffix"
            lower.contains("nfh") -> "София (жен.)$regionSuffix"
            lower.contains("deb") -> "Анна (жен.)$regionSuffix"
            lower.contains("dgo") -> "Лукас (муж.)$regionSuffix"
            lower.contains("deu") -> "Клара (жен.)$regionSuffix"
            lower.contains("female") -> "Женский $index$regionSuffix"
            lower.contains("male") -> "Мужской $index$regionSuffix"
            else -> "Немецкий $index$regionSuffix"
        }
    }

    private fun qualityBadgeRu(voice: Voice): String {
        return when {
            voice.isNetworkConnectionRequired && voice.quality >= Voice.QUALITY_HIGH -> "HD · Нейро"
            voice.isNetworkConnectionRequired -> "Нейро · Сеть"
            voice.quality >= Voice.QUALITY_VERY_HIGH -> "HD · Офлайн"
            voice.quality >= Voice.QUALITY_HIGH -> "Высокий · Офлайн"
            else -> "Базовый"
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        val engine = tts
        if (!isReady || engine == null) {
            onStatusMessage("Озвучка инициализируется, попробуйте ещё раз")
            return
        }
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return

        val voice = resolvePrimaryGermanVoice()
        applyVoice(engine, voice, Locale.GERMANY)
        val rate = if (slow) {
            (baseSpeechRate * 0.76f).coerceIn(0.62f, 0.80f)
        } else {
            baseSpeechRate
        }
        val utteranceId = "werbe_${UUID.randomUUID()}"
        pendingOfflineFallbacks.clear()
        if (voice?.isNetworkConnectionRequired == true && bestOfflineGermanVoice != null) {
            pendingOfflineFallbacks[utteranceId] = SpeakFallbackRequest(cleaned, rate)
        }
        engine.setSpeechRate(rate)
        engine.setPitch(1.0f)
        val result = runCatching {
            engine.speak(cleaned, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }.getOrDefault(TextToSpeech.ERROR)
        if (result != TextToSpeech.SUCCESS) {
            handleUtteranceError(utteranceId)
        }
    }

    /**
     * Speaks a single line of a two-person German workshop dialogue, switching between two distinct
     * German voices (or subtle natural pitch contrast if only 1 voice is installed).
     */
    suspend fun speakDialogueLineAndAwait(
        text: String,
        speakerIndex: Int,
        slow: Boolean = false
    ) {
        val engine = tts
        if (!isReady || engine == null || text.isBlank()) return

        val primary = resolvePrimaryGermanVoice()
        val chosenVoice = if (speakerIndex % 2 == 1 && secondaryGermanVoice != null) {
            secondaryGermanVoice
        } else {
            primary
        }
        val pitch = if (speakerIndex % 2 == 1 && secondaryGermanVoice == null) 0.91f else 1.0f
        val rate = if (slow) {
            (baseSpeechRate * 0.78f).coerceIn(0.64f, 0.82f)
        } else {
            baseSpeechRate
        }

        val ok = speakVoiceAndAwait(
            engine = engine,
            text = text.trim(),
            voice = chosenVoice,
            fallbackLocale = Locale.GERMANY,
            speechRate = rate,
            pitch = pitch
        )

        // If a network voice failed (e.g., offline), automatically retry once with best local offline voice
        if (!ok && chosenVoice?.isNetworkConnectionRequired == true && bestOfflineGermanVoice != null) {
            speakVoiceAndAwait(
                engine = engine,
                text = text.trim(),
                voice = bestOfflineGermanVoice,
                fallbackLocale = Locale.GERMANY,
                speechRate = rate,
                pitch = pitch
            )
        }
    }

    /**
     * Suspends until Android TextToSpeech finishes speaking [text] in [locale] at [speechRate].
     * Cancelling the coroutine immediately stops playback cleanly.
     */
    suspend fun speakAndAwait(
        text: String,
        locale: Locale,
        speechRate: Float = baseSpeechRate
    ) {
        val engine = tts
        if (!isReady || engine == null || text.isBlank()) return

        val voice = when {
            locale.language.equals("de", ignoreCase = true) -> resolvePrimaryGermanVoice()
            locale.language.equals("ru", ignoreCase = true) -> bestRussianVoice
            else -> null
        }

        val ok = speakVoiceAndAwait(
            engine = engine,
            text = text.trim(),
            voice = voice,
            fallbackLocale = locale,
            speechRate = speechRate,
            pitch = 1.0f
        )

        if (!ok &&
            locale.language.equals("de", ignoreCase = true) &&
            voice?.isNetworkConnectionRequired == true &&
            bestOfflineGermanVoice != null
        ) {
            speakVoiceAndAwait(
                engine = engine,
                text = text.trim(),
                voice = bestOfflineGermanVoice,
                fallbackLocale = locale,
                speechRate = speechRate,
                pitch = 1.0f
            )
        }
    }

    private suspend fun speakVoiceAndAwait(
        engine: TextToSpeech,
        text: String,
        voice: Voice?,
        fallbackLocale: Locale,
        speechRate: Float,
        pitch: Float
    ): Boolean {
        val utteranceId = "hf_${UUID.randomUUID()}"
        val deferred = CompletableDeferred<Boolean>()
        pendingUtterances[utteranceId] = deferred

        applyVoice(engine, voice, fallbackLocale)
        engine.setSpeechRate(speechRate)
        engine.setPitch(pitch)

        val speakResult = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (speakResult != TextToSpeech.SUCCESS) {
            pendingUtterances.remove(utteranceId)
            return false
        }

        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation {
                pendingUtterances.remove(utteranceId)
                engine.stop()
            }
            deferred.invokeOnCompletion {
                if (cont.isActive) {
                    val result = runCatching { deferred.getCompleted() }.getOrDefault(true)
                    cont.resume(result)
                }
            }
        }
    }

    private fun applyVoice(engine: TextToSpeech, voice: Voice?, fallbackLocale: Locale) {
        if (voice != null) {
            val res = runCatching { engine.setVoice(voice) }.getOrDefault(TextToSpeech.ERROR)
            if (res == TextToSpeech.SUCCESS) return
        }
        val langRes = engine.setLanguage(fallbackLocale)
        if (langRes == TextToSpeech.LANG_MISSING_DATA || langRes == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.forLanguageTag(fallbackLocale.language))
        }
    }

    suspend fun speakGermanAndAwait(text: String, speechRate: Float = baseSpeechRate) {
        speakAndAwait(text = text, locale = Locale.GERMANY, speechRate = speechRate)
    }

    suspend fun speakRussianAndAwait(text: String, speechRate: Float = baseSpeechRate) {
        speakAndAwait(text = text, locale = russianLocale, speechRate = speechRate)
    }

    fun stop() {
        pendingOfflineFallbacks.clear()
        pendingUtterances.values.forEach { it.complete(false) }
        pendingUtterances.clear()
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        isShutdown = true
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        isReady = false
    }

    companion object {
        const val GOOGLE_TTS_PACKAGE = "com.google.android.tts"

        fun createSystemTtsSettingsIntent(): Intent {
            return Intent("com.android.settings.TTS_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }

        fun createInstallTtsDataIntent(): Intent {
            return Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }
}
