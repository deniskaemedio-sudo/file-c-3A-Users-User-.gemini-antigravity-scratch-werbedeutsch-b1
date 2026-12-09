package com.example.data.ai

import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordType
import org.json.JSONObject

enum class AiMode(
    val labelRu: String,
    val shortChipRu: String,
    val descriptionRu: String
) {
    AUTO(
        labelRu = "Авто (Облако → Телефон)",
        shortChipRu = "Авто",
        descriptionRu = "Сначала облачный Gemini, при офлайне или лимите — локальный Gemini Nano"
    ),
    CLOUD_ONLY(
        labelRu = "Только облако (API-ключ)",
        shortChipRu = "Облако",
        descriptionRu = "Всегда использовать ваш облачный API-ключ Google AI Studio"
    ),
    ON_DEVICE_ONLY(
        labelRu = "Только телефон (Gemini Nano)",
        shortChipRu = "Только телефон",
        descriptionRu = "Полностью офлайн на встроенной модели телефона (без интернета и ключа)"
    );

    companion object {
        fun fromStorage(raw: String?): AiMode =
            entries.firstOrNull { it.name == raw } ?: AUTO
    }
}

enum class AiSource(
    val badgeRu: String,
    val chatBadgeRu: String
) {
    CLOUD("☁️ Облако", "☁️ Flash"),
    ON_DEVICE("📱 Локальный ИИ", "📱 Nano офлайн")
}

sealed interface NanoStatusState {
    data object Checking : NanoStatusState
    data object Available : NanoStatusState
    data object Downloadable : NanoStatusState
    data class Downloading(
        val bytesDownloaded: Long = 0L,
        val totalBytes: Long = 0L
    ) : NanoStatusState {
        val progressFraction: Float?
            get() = if (totalBytes > 0L) {
                (bytesDownloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else null
    }
    data class Unavailable(val reason: String = "") : NanoStatusState
}

enum class GeminiErrorKind {
    NO_API_KEY,
    NO_INTERNET,
    INVALID_KEY,
    GEO_RESTRICTED,
    BAD_REQUEST,
    MODEL_NOT_FOUND,
    RATE_LIMITED,
    SERVER_OVERLOADED,
    NANO_DOWNLOADABLE,
    NANO_DOWNLOADING,
    NANO_UNAVAILABLE,
    NANO_PHOTO_HINT,
    PARSE_ERROR,
    UNKNOWN
}

data class CloudGeminiModel(
    val id: String,
    val displayName: String,
    val isFlash: Boolean,
    val isLite: Boolean,
    val isRecommended: Boolean = false
)

sealed interface AiResult<out T> {
    data class Success<T>(
        val data: T,
        val source: AiSource,
        val latencyMs: Long,
        val fallbackNoticeRu: String? = null,
        val resolvedModelId: String? = null
    ) : AiResult<T>

    data class Error(
        val kind: GeminiErrorKind,
        val userMessage: String,
        val nanoDownloadable: Boolean = false,
        val detail: String = ""
    ) : AiResult<Nothing>
}

data class HybridConnectionTestResult(
    val cloudResult: AiResult<String>,
    val nanoStatus: NanoStatusState,
    val resolvedModelId: String? = null,
    val discoveredModels: List<CloudGeminiModel> = emptyList()
)

data class AiGeneratedCard(
    val processStage: ProcessStage,
    val termTag: TermTag,
    val wordType: WordType,
    val word: String,
    val pluralOrPerfekt: String,
    val translationRu: String,
    val workshopTerm: String,
    val breakdown: String,
    val exampleDe: String,
    val exampleRu: String,
    val imageSearchQuery: String
) {
    val fullGermanDisplay: String
        get() = if (wordType.hasArticle) "${wordType.article} $word" else word
}

data class AiMasterTip(
    val whereUsedRu: String,
    val differenceRu: String,
    val extraPhraseDe: String,
    val extraPhraseRu: String,
    val source: AiSource = AiSource.CLOUD,
    val cachedAtMillis: Long = 0L
)

data class WordDialogueLine(
    val speakerDe: String,
    val speakerIndex: Int,
    val textDe: String,
    val textRu: String
)

data class WordMiniDialogue(
    val situationRu: String,
    val lines: List<WordDialogueLine>,
    val source: AiSource? = null
)

enum class AiDialogLevel(
    val code: String,
    val labelRu: String,
    val descriptionRu: String
) {
    B1("B1", "B1 (спокойно)", "Чёткий рабочий немецкий, понятные фразы"),
    B2("B2", "B2 (реальный цех и сленг)", "Живой темп мастерской, профсленг и сокращения")
}

enum class AiDialogScenario(
    val id: String,
    val number: Int,
    val titleRu: String,
    val subtitleDe: String,
    val rolePartnerDe: String,
    val stages: List<ProcessStage>,
    val contextPromptDe: String
) {
    AUFMASS(
        id = "aufmass",
        number = 1,
        titleRu = "Замер объекта у клиента",
        subtitleDe = "Aufmaß & Beratung",
        rolePartnerDe = "Kunde / Ladenbesitzer vor Ort",
        stages = listOf(ProcessStage.STAGE_1),
        contextPromptDe = "Du bist ein deutscher Ladenbesitzer. Ein Werbetechniker kommt zum Aufmaß für eine neue Leuchtreklame und Schaufensterbeschriftung. Frage nach Maßen, Untergrund, Stromanschluss und Angebot."
    ),
    GRAFIK(
        id = "grafik",
        number = 2,
        titleRu = "Обсуждение макета и файлов",
        subtitleDe = "Grafik & Druckvorstufe",
        rolePartnerDe = "Mediengestalter / Kollege in der Druckvorstufe",
        stages = listOf(ProcessStage.STAGE_2),
        contextPromptDe = "Du bist ein Kollege in der Druckvorstufe einer deutschen Werbetechnik-Firma. Ihr besprecht Kundendaten, Vektorisierung, Beschnitt, Schnittpfad, RAL/CMYK-Farben und Korrekturabzug."
    ),
    WERKSTATT(
        id = "werkstatt",
        number = 3,
        titleRu = "Работа в цеху с коллегой",
        subtitleDe = "Druck, Plotten & Werkstatt",
        rolePartnerDe = "Meister / Kollege in der Werkstatt",
        stages = listOf(ProcessStage.STAGE_3, ProcessStage.STAGE_4),
        contextPromptDe = "Du bist der Werkstattleiter in einem deutschen Werbetechnik-Betrieb. Ihr produziert einen Leuchtkasten und Plotterfolien: Drucken, Ausgasen, Laminieren, Entgittern, Alu-Verbundplatte fräsen, LED-Module und Netzteil IP67 verdrahten."
    ),
    FOLIERUNG(
        id = "folierung",
        number = 4,
        titleRu = "Оклейка авто / витрины",
        subtitleDe = "Folierung & Verklebung",
        rolePartnerDe = "Erfahrener Folierer / Kollege in der Halle",
        stages = listOf(ProcessStage.STAGE_5),
        contextPromptDe = "Du bist ein erfahrener Folierer in einer deutschen Werbetechnik-Werkstatt. Ihr beklebt gemeinsam einen Firmen-Transporter und ein Schaufenster: Reinigen, Entfetten, gegossene vs. kalandrierte Folie, Rakeln, Knifeless Tape, Tempern."
    ),
    MONTAGE(
        id = "montage",
        number = 5,
        titleRu = "Монтаж на вышке с напарником",
        subtitleDe = "Montage & Sicherheit",
        rolePartnerDe = "Montage-Partner auf der Baustelle",
        stages = listOf(ProcessStage.STAGE_6),
        contextPromptDe = "Du bist der Montage-Kollege auf einer deutschen Baustelle. Ihr montiert Profilbuchstaben an einer gedämmten Fassade (WDVS) mit Hubarbeitsbühne, PSA, Gewindestangen und Verbundmörtel."
    ),
    ABNAHME(
        id = "abnahme",
        number = 6,
        titleRu = "Разбор рекламации и сдача объекта",
        subtitleDe = "Reklamation & Abnahme",
        rolePartnerDe = "Auftraggeber / Filialleiter bei der Abnahme",
        stages = listOf(ProcessStage.STAGE_7),
        contextPromptDe = "Du bist der Filialleiter bei der Übergabe einer neuen Werbeanlage. Du prüfst die Ausleuchtung, bemerkst eine kleine Blase in der Folie oder ein leicht schiefes Schild, und ihr klärt Nachbesserung und Abnahmeprotokoll."
    )
}

data class AiDialogFeedback(
    val correctedDe: String,
    val explanationRu: String
)

data class AiDialogTurnResponse(
    val replyDe: String,
    val replyRu: String,
    val feedback: AiDialogFeedback?,
    val quickHintsDe: List<String>,
    val usefulTerms: List<AiGeneratedCard>
)

data class AiDialogHistoryItem(
    val isUser: Boolean,
    val textDe: String
)

data class AiImageRerankChoice(
    val bestIndex: Int, // 1..6 or -1 when no candidate matches accurately
    val reasonRu: String,
    val suggestedQuery: String
)

data class BatchPhotoCheckProgress(
    val isRunning: Boolean = false,
    val totalInBatch: Int = 0,
    val processedCount: Int = 0,
    val updatedCount: Int = 0,
    val disabledToIconCount: Int = 0,
    val currentWordLabel: String = "",
    val finishMessage: String? = null,
    val errorMessage: String? = null
)

/**
 * Shared lenient JSON extractor & parser used by BOTH GeminiCloudService and OnDeviceNanoService.
 * Strips markdown fences (```json ... ```) and trims everything before the first '{' and after the last '}'.
 */
object AiJsonParser {

    fun extractJsonObjectText(raw: String): String {
        var text = raw.trim()
        if (text.startsWith("```")) {
            val firstNewline = text.indexOf('\n')
            if (firstNewline > 0) {
                text = text.substring(firstNewline + 1)
            }
            if (text.endsWith("```")) {
                text = text.removeSuffix("```")
            }
            text = text.trim()
        }
        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        if (firstBrace >= 0 && lastBrace > firstBrace) {
            text = text.substring(firstBrace, lastBrace + 1)
        }
        return text
    }

    fun parseGeneratedCard(
        rawText: String,
        fallbackStage: ProcessStage = ProcessStage.STAGE_4
    ): AiGeneratedCard? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            parseCardObject(obj, fallbackStage)
        }.getOrNull()
    }

    private fun JSONObject.optCleanString(key: String): String {
        if (isNull(key)) return ""
        val value = optString(key, "").trim()
        return if (value.equals("null", ignoreCase = true)) "" else value
    }

    fun parseCardObject(
        obj: JSONObject,
        fallbackStage: ProcessStage = ProcessStage.STAGE_4
    ): AiGeneratedCard? {
        val rawWord = obj.optCleanString("word")
        val rawArticle = obj.optCleanString("article")
        val wordType = WordType.fromStorage(rawArticle)
        val cleanedWord = if (wordType.hasArticle) {
            rawWord
                .removePrefix("der ").removePrefix("Der ")
                .removePrefix("die ").removePrefix("Die ")
                .removePrefix("das ").removePrefix("Das ")
                .trim()
        } else {
            rawWord
        }
        if (cleanedWord.isBlank()) return null

        val stageVal = obj.opt("processStage")
        val stage = if (stageVal != null && stageVal != JSONObject.NULL) {
            ProcessStage.fromFlexible(stageVal)
        } else {
            fallbackStage
        }
        val termTag = TermTag.fromStorage(obj.optCleanString("wordType"))

        return AiGeneratedCard(
            processStage = stage,
            termTag = termTag,
            wordType = wordType,
            word = cleanedWord,
            pluralOrPerfekt = obj.optCleanString("pluralOrPerfekt"),
            translationRu = obj.optCleanString("translationRu"),
            workshopTerm = obj.optCleanString("workshopTerm"),
            breakdown = obj.optCleanString("breakdown"),
            exampleDe = obj.optCleanString("exampleDe"),
            exampleRu = obj.optCleanString("exampleRu"),
            imageSearchQuery = obj.optCleanString("imageSearchQuery")
        )
    }

    fun parseDialogTurn(
        rawText: String,
        fallbackStage: ProcessStage
    ): AiDialogTurnResponse? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            val replyDe = obj.optCleanString("replyDe")
            val replyRu = obj.optCleanString("replyRu")

            val feedbackObj = obj.optJSONObject("feedback")
            val feedback = if (feedbackObj != null) {
                val corr = feedbackObj.optCleanString("correctedDe")
                val expl = feedbackObj.optCleanString("explanationRu")
                if (corr.isNotBlank() || expl.isNotBlank()) {
                    AiDialogFeedback(correctedDe = corr, explanationRu = expl)
                } else null
            } else null

            val hintsArr = obj.optJSONArray("quickHintsDe")
            val hints = mutableListOf<String>()
            if (hintsArr != null) {
                for (i in 0 until hintsArr.length()) {
                    if (hintsArr.isNull(i)) continue
                    val h = hintsArr.optString(i).trim()
                    if (h.isNotBlank() && !h.equals("null", ignoreCase = true)) hints.add(h)
                }
            }

            val termsArr = obj.optJSONArray("usefulTerms")
            val terms = mutableListOf<AiGeneratedCard>()
            if (termsArr != null) {
                for (i in 0 until termsArr.length()) {
                    val tObj = termsArr.optJSONObject(i) ?: continue
                    parseCardObject(tObj, fallbackStage)?.let { terms.add(it) }
                }
            }

            AiDialogTurnResponse(
                replyDe = replyDe,
                replyRu = replyRu,
                feedback = feedback,
                quickHintsDe = hints.take(3),
                usefulTerms = terms.take(3)
            )
        }.getOrNull()
    }

    fun parseMasterTip(rawText: String, source: AiSource): AiMasterTip? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            AiMasterTip(
                whereUsedRu = obj.optCleanString("whereUsedRu"),
                differenceRu = obj.optCleanString("differenceRu"),
                extraPhraseDe = obj.optCleanString("extraPhraseDe"),
                extraPhraseRu = obj.optCleanString("extraPhraseRu"),
                source = source,
                cachedAtMillis = System.currentTimeMillis()
            )
        }.getOrNull()
    }

    fun parseWordMiniDialogue(rawText: String, source: AiSource): WordMiniDialogue? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            val situationRu = obj.optCleanString("situationRu").ifBlank { "Реальный диалог в мастерской" }
            val linesArr = obj.optJSONArray("lines") ?: return null
            val parsedLines = mutableListOf<WordDialogueLine>()
            val speakerOrder = mutableListOf<String>()
            for (i in 0 until linesArr.length()) {
                val item = linesArr.optJSONObject(i) ?: continue
                val speakerDe = item.optCleanString("speakerDe").ifBlank {
                    if (i % 2 == 0) "Meister" else "Kollege"
                }
                val textDe = item.optCleanString("textDe")
                val textRu = item.optCleanString("textRu")
                if (textDe.isBlank()) continue
                val existingIdx = speakerOrder.indexOfFirst { it.equals(speakerDe, ignoreCase = true) }
                val speakerIdx = if (existingIdx >= 0) {
                    existingIdx % 2
                } else {
                    speakerOrder.add(speakerDe)
                    (speakerOrder.size - 1) % 2
                }
                parsedLines.add(
                    WordDialogueLine(
                        speakerDe = speakerDe,
                        speakerIndex = speakerIdx,
                        textDe = textDe,
                        textRu = textRu
                    )
                )
            }
            if (parsedLines.size < 2) return null
            WordMiniDialogue(
                situationRu = situationRu,
                lines = parsedLines.take(6),
                source = source
            )
        }.getOrNull()
    }

    fun parseImageRerank(rawText: String): AiImageRerankChoice? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            val bestIndex = when (val rawIdx = obj.opt("bestIndex")) {
                is Number -> rawIdx.toInt()
                is String -> rawIdx.trim().toIntOrNull() ?: -1
                else -> -1
            }
            val reasonRu = obj.optString("reasonRu").trim()
            val suggestedQuery = obj.optString("suggestedQuery").trim()
                .takeIf { !it.equals("null", ignoreCase = true) }
                .orEmpty()
            AiImageRerankChoice(
                bestIndex = if (bestIndex in 1..6) bestIndex else -1,
                reasonRu = reasonRu,
                suggestedQuery = suggestedQuery
            )
        }.getOrNull()
    }

    fun parseSectionDraft(
        rawText: String,
        fallbackTitleRu: String,
        fallbackIconKey: String,
        fallbackAccentHex: String,
        webSources: List<WebSourceLink> = emptyList(),
        usedWebSearch: Boolean = false
    ): AiGeneratedSectionDraft? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            val titleRu = obj.optCleanString("sectionTitleRu").ifBlank { fallbackTitleRu }
            val subtitleDe = obj.optCleanString("sectionSubtitleDe")
            val descriptionRu = obj.optCleanString("sectionDescriptionRu")
            val iconKey = obj.optCleanString("iconKey").ifBlank { fallbackIconKey }
            val accentHex = obj.optCleanString("accentHex")
                .takeIf { it.startsWith("#") && (it.length == 7 || it.length == 9) }
                ?: fallbackAccentHex

            val cardsArr = obj.optJSONArray("cards")
            val cards = mutableListOf<AiGeneratedCard>()
            if (cardsArr != null) {
                for (i in 0 until cardsArr.length()) {
                    val itemObj = cardsArr.optJSONObject(i) ?: continue
                    parseCardObject(itemObj)?.let { cards.add(it) }
                }
            }
            val dedupedCards = cards.distinctBy { it.word.trim().lowercase() }
            if (dedupedCards.isEmpty()) return null

            AiGeneratedSectionDraft(
                titleRu = titleRu,
                subtitleDe = subtitleDe,
                descriptionRu = descriptionRu,
                iconKey = iconKey,
                accentHex = accentHex,
                cards = dedupedCards,
                webSources = webSources,
                usedWebSearch = usedWebSearch
            )
        }.getOrNull()
    }

    fun parseAuditSuggestions(
        rawText: String,
        inspectedById: Map<Long, com.example.data.model.WordEntity>
    ): List<AiWordAuditSuggestion>? {
        return runCatching {
            val obj = JSONObject(extractJsonObjectText(rawText))
            val arr = obj.optJSONArray("issues") ?: return null
            val list = mutableListOf<AiWordAuditSuggestion>()

            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val wordId = when (val rawId = item.opt("wordId")) {
                    is Number -> rawId.toLong()
                    is String -> rawId.trim().toLongOrNull() ?: -1L
                    else -> -1L
                }
                val current = inspectedById[wordId] ?: continue

                fun optClean(key: String): String? {
                    if (item.isNull(key)) return null
                    val v = item.optString(key).trim()
                    if (v.isBlank() || v.equals("null", ignoreCase = true)) return null
                    return v
                }

                val rawArticle = optClean("article")
                val parsedSuggestedType = rawArticle?.let { WordType.fromStorage(it) }
                    ?.takeIf { it != current.parsedType }

                val effectiveType = parsedSuggestedType ?: current.parsedType
                val rawWord = optClean("word")?.let { w ->
                    if (effectiveType.hasArticle) {
                        w.removePrefix("der ").removePrefix("Der ")
                            .removePrefix("die ").removePrefix("Die ")
                            .removePrefix("das ").removePrefix("Das ")
                            .trim()
                    } else w
                }?.takeIf { !it.equals(current.germanWord.trim(), ignoreCase = false) }

                val suggestedGrammar = optClean("grammarForm")
                    ?.takeIf { it != current.grammarForm.trim() }
                val suggestedTranslation = optClean("translationRu")
                    ?.takeIf { it != current.russianTranslation.trim() }
                val suggestedWorkshop = optClean("workshopTerm")
                    ?.takeIf { it != current.workshopTerm.trim() }
                val suggestedExampleDe = optClean("exampleDe")
                    ?.takeIf { it != current.exampleDe.trim() }
                val suggestedExampleRu = optClean("exampleRu")
                    ?.takeIf { it != current.exampleRu.trim() }
                val reasonRu = optClean("reasonRu") ?: "Рекомендовано уточнение для уровня B1 / Werbetechnik"

                val suggestion = AiWordAuditSuggestion(
                    wordId = wordId,
                    originalWordDisplay = current.fullGermanDisplay,
                    suggestedWordType = parsedSuggestedType,
                    suggestedGermanWord = rawWord,
                    suggestedGrammarForm = suggestedGrammar,
                    suggestedTranslationRu = suggestedTranslation,
                    suggestedWorkshopTerm = suggestedWorkshop,
                    suggestedExampleDe = suggestedExampleDe,
                    suggestedExampleRu = suggestedExampleRu,
                    reasonRu = reasonRu
                )
                if (suggestion.hasAnyChange) {
                    list.add(suggestion)
                }
            }
            list.distinctBy { it.wordId }
        }.getOrNull()
    }
}

enum class WorkshopDeckMode(
    val labelRu: String,
    val descriptionRu: String
) {
    VERBS(
        labelRu = "Глаголы Werbetechnik",
        descriptionRu = "Производственные глаголы с формами Perfekt и примерами B1"
    ),
    WEB_DISCOVERY(
        labelRu = "Поиск видов рекламы в вебе",
        descriptionRu = "ИИ ищет реальные форматы и вывески наружной рекламы в интернете"
    ),
    CUSTOM_TOPIC(
        labelRu = "Свой раздел по теме",
        descriptionRu = "Создайте любую подборку терминов для вашей специализации"
    )
}

data class WebSourceLink(
    val title: String,
    val url: String
)

data class AiGeneratedSectionDraft(
    val titleRu: String,
    val subtitleDe: String,
    val descriptionRu: String,
    val iconKey: String,
    val accentHex: String,
    val cards: List<AiGeneratedCard>,
    val webSources: List<WebSourceLink> = emptyList(),
    val usedWebSearch: Boolean = false
)

data class AiWordAuditDiffField(
    val labelRu: String,
    val oldValue: String,
    val newValue: String
)

data class AiWordAuditSuggestion(
    val wordId: Long,
    val originalWordDisplay: String,
    val suggestedWordType: WordType? = null,
    val suggestedGermanWord: String? = null,
    val suggestedGrammarForm: String? = null,
    val suggestedTranslationRu: String? = null,
    val suggestedWorkshopTerm: String? = null,
    val suggestedExampleDe: String? = null,
    val suggestedExampleRu: String? = null,
    val reasonRu: String
) {
    val hasAnyChange: Boolean
        get() = suggestedWordType != null ||
            suggestedGermanWord != null ||
            suggestedGrammarForm != null ||
            suggestedTranslationRu != null ||
            suggestedWorkshopTerm != null ||
            suggestedExampleDe != null ||
            suggestedExampleRu != null

    fun diffFields(current: com.example.data.model.WordEntity): List<AiWordAuditDiffField> {
        val diffs = mutableListOf<AiWordAuditDiffField>()
        if (suggestedWordType != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Артикль / тип",
                    oldValue = current.parsedType.shortBadge,
                    newValue = suggestedWordType.shortBadge
                )
            )
        }
        if (suggestedGermanWord != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Немецкое слово",
                    oldValue = current.germanWord,
                    newValue = suggestedGermanWord
                )
            )
        }
        if (suggestedGrammarForm != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Грамм. форма",
                    oldValue = current.grammarForm.ifBlank { "—" },
                    newValue = suggestedGrammarForm
                )
            )
        }
        if (suggestedTranslationRu != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Перевод",
                    oldValue = current.russianTranslation,
                    newValue = suggestedTranslationRu
                )
            )
        }
        if (suggestedWorkshopTerm != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Цеховой сленг",
                    oldValue = current.workshopTerm.ifBlank { "—" },
                    newValue = suggestedWorkshopTerm
                )
            )
        }
        if (suggestedExampleDe != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Пример (DE)",
                    oldValue = current.exampleDe.ifBlank { "—" },
                    newValue = suggestedExampleDe
                )
            )
        }
        if (suggestedExampleRu != null) {
            diffs.add(
                AiWordAuditDiffField(
                    labelRu = "Пример (RU)",
                    oldValue = current.exampleRu.ifBlank { "—" },
                    newValue = suggestedExampleRu
                )
            )
        }
        return diffs
    }
}

