package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ThemeMode(val labelRu: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная");

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: SYSTEM
    }
}

enum class SessionLimit(val maxCards: Int?, val labelRu: String, val chipLabelRu: String) {
    TEN(10, "10 слов", "10"),
    TWENTY(20, "20 слов", "20"),
    THIRTY(30, "30 слов", "30"),
    ALL(null, "Все слова", "Все");

    companion object {
        fun fromStorage(value: String?): SessionLimit =
            entries.firstOrNull { it.name == value } ?: TWENTY
    }
}

/**
 * High-level part-of-speech grouping for filters, quizzes, and analytics.
 */
enum class WordKind(
    val labelRu: String,
    val shortChipRu: String
) {
    NOUN("Существительные", "Сущ."),
    VERB("Глаголы", "Глаголы"),
    ADJECTIVE("Прилагательные", "Прил."),
    PHRASE("Цеховые фразы", "Фразы");

    companion object {
        fun fromStorage(value: String?): WordKind =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: NOUN
    }
}

/**
 * 3-tier difficulty tag for every vocabulary card:
 * BASIS (A2–B1 daily core), WERKSTATT (B1 workshop/wrapping/mounting), MEISTER (B1–B2 norms/WDVS/service).
 */
enum class DifficultyLevel(
    val labelRu: String,
    val subtitleRu: String,
    val cefrTag: String
) {
    BASIS("База", "Базовые термины", "A2–B1"),
    WERKSTATT("Цех", "Специфика цеха и монтажа", "B1"),
    MEISTER("Мастер", "Нормы, WDVS, сервис", "B1–B2");

    companion object {
        fun fromStorage(value: String?): DifficultyLevel {
            val clean = value?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.name == clean } ?: WERKSTATT
        }
    }
}

/**
 * Grammatical article / part of speech used for color-coding across the entire UI:
 * der (#2563EB), die (#DC2626), das (#16A34A), verb/phrase (#475569), adjective (#0D9488).
 */
enum class WordType(
    val article: String,
    val labelRu: String,
    val shortBadge: String,
    val hasArticle: Boolean,
    val kind: WordKind
) {
    DER("der", "мужской род", "der", true, WordKind.NOUN),
    DIE("die", "женский род", "die", true, WordKind.NOUN),
    DAS("das", "средний род", "das", true, WordKind.NOUN),
    VERB("", "глагол", "глагол", false, WordKind.VERB),
    ADJECTIVE("", "прилагательное", "прил.", false, WordKind.ADJECTIVE),
    PHRASE("", "фраза / выр.", "фраза", false, WordKind.PHRASE);

    companion object {
        fun fromStorage(value: String?): WordType {
            val clean = value?.trim()?.lowercase().orEmpty()
            return when (clean) {
                "der" -> DER
                "die" -> DIE
                "das" -> DAS
                "verb", "глагол" -> VERB
                "adjective", "adj", "прилагательное", "прил", "прил." -> ADJECTIVE
                "phrase", "фраза", "выражение" -> PHRASE
                else -> entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: VERB
            }
        }
    }
}

data class ProcessStep(
    val number: Int,
    val german: String,
    val russian: String
)

/**
 * 7 sequential real-world production stages of a German Werbetechnik order (От А до Я).
 */
enum class ProcessStage(
    val stageNumber: Int,
    val titleRu: String,
    val shortChipRu: String,
    val subtitleDe: String,
    val workflowSteps: List<ProcessStep>
) {
    STAGE_1(
        stageNumber = 1,
        titleRu = "1. Замер и расчёт",
        shortChipRu = "1. Замер",
        subtitleDe = "Aufmaß & Planung",
        workflowSteps = listOf(
            ProcessStep(1, "Besichtigung vor Ort", "осмотр объекта"),
            ProcessStep(2, "Fassade ausmessen", "замер фасада"),
            ProcessStep(3, "Untergrund prüfen", "проверка основания"),
            ProcessStep(4, "Fotos & Skizze erstellen", "фото и эскиз"),
            ProcessStep(5, "Material kalkulieren", "расчёт материалов"),
            ProcessStep(6, "Angebot erstellen", "подготовка сметы")
        )
    ),
    STAGE_2(
        stageNumber = 2,
        titleRu = "2. Макет и допечатка",
        shortChipRu = "2. Макет",
        subtitleDe = "Grafik & Druckvorstufe",
        workflowSteps = listOf(
            ProcessStep(1, "Logo vektorisieren", "векторизация логотипа"),
            ProcessStep(2, "Layout anlegen", "вёрстка макета"),
            ProcessStep(3, "CMYK / RAL prüfen", "проверка цветов"),
            ProcessStep(4, "Beschnitt & Schnittpfad", "вылеты и контур реза"),
            ProcessStep(5, "Korrekturabzug freigeben", "согласование макета"),
            ProcessStep(6, "Druckdatei rippen", "подготовка в RIP")
        )
    ),
    STAGE_3(
        stageNumber = 3,
        titleRu = "3. Печать и плоттер",
        shortChipRu = "3. Печать",
        subtitleDe = "Druck & Plotten",
        workflowSteps = listOf(
            ProcessStep(1, "Medium einlegen", "заправка рулона"),
            ProcessStep(2, "Drucken / Plotten", "печать и резка"),
            ProcessStep(3, "Ausgasen lassen", "выдержка краски"),
            ProcessStep(4, "Laminieren", "ламинация"),
            ProcessStep(5, "Entgittern", "выборка плёнки"),
            ProcessStep(6, "Übertragungsfolie aufziehen", "нанесение монтажки")
        )
    ),
    STAGE_4(
        stageNumber = 4,
        titleRu = "4. Цех и светотехника",
        shortChipRu = "4. Цех и свет",
        subtitleDe = "Werkstatt & Lichtbau",
        workflowSteps = listOf(
            ProcessStep(1, "Platten zuschneiden / fräsen", "раскрой и фрезеровка"),
            ProcessStep(2, "Kanten entgraten", "снятие фаски"),
            ProcessStep(3, "Korpus & Rahmen bauen", "сборка короба"),
            ProcessStep(4, "LED-Module verdrahten", "разводка LED"),
            ProcessStep(5, "Netzteil anschließen (IP67)", "блок питания"),
            ProcessStep(6, "Lichttest durchführen", "проверка засветки")
        )
    ),
    STAGE_5(
        stageNumber = 5,
        titleRu = "5. Оклейка и авто",
        shortChipRu = "5. Оклейка",
        subtitleDe = "Folierung & Verklebung",
        workflowSteps = listOf(
            ProcessStep(1, "reinigen", "очистить поверхность"),
            ProcessStep(2, "entfetten", "обезжирить"),
            ProcessStep(3, "positionieren", "выставить макет"),
            ProcessStep(4, "verkleben / rakeln", "прикатать ракелем"),
            ProcessStep(5, "Kanten schneiden", "подрезать края"),
            ProcessStep(6, "tempern", "прогреть феном")
        )
    ),
    STAGE_6(
        stageNumber = 6,
        titleRu = "6. Монтаж и охрана труда",
        shortChipRu = "6. Монтаж",
        subtitleDe = "Montage & Sicherheit",
        workflowSteps = listOf(
            ProcessStep(1, "Baustelle absichern", "ограждение зоны"),
            ProcessStep(2, "PSA & Gurt anlegen", "СИЗ и страховка"),
            ProcessStep(3, "Hubsteiger positionieren", "выставить подъёмник"),
            ProcessStep(4, "bohren & Verbundmörtel", "бурение и химанкер"),
            ProcessStep(5, "Anlage ausrichten", "монтаж по уровню"),
            ProcessStep(6, "Stromanschluss prüfen", "проверка электрики")
        )
    ),
    STAGE_7(
        stageNumber = 7,
        titleRu = "7. Сдача и ремонт",
        shortChipRu = "7. Сдача",
        subtitleDe = "Abnahme & Wartung",
        workflowSteps = listOf(
            ProcessStep(1, "Endkontrolle & Reinigung", "осмотр и очистка"),
            ProcessStep(2, "Funktionstest Licht", "тест подсветки"),
            ProcessStep(3, "Übergabe an Kunden", "передача клиенту"),
            ProcessStep(4, "Abnahmeprotokoll", "подписание акта"),
            ProcessStep(5, "Wartung & Reparatur", "сервис и ремонт")
        )
    );

    companion object {
        fun fromNumber(number: Int): ProcessStage =
            entries.firstOrNull { it.stageNumber == number } ?: STAGE_1

        fun fromFlexible(raw: Any?): ProcessStage {
            return when (raw) {
                is Number -> fromNumber(raw.toInt())
                is String -> {
                    val trimmed = raw.trim()
                    trimmed.toIntOrNull()?.let { return fromNumber(it) }
                    trimmed.firstOrNull()?.digitToIntOrNull()?.let { return fromNumber(it) }
                    entries.firstOrNull {
                        it.name.equals(trimmed, ignoreCase = true) ||
                            it.titleRu.contains(trimmed, ignoreCase = true) ||
                            it.subtitleDe.contains(trimmed, ignoreCase = true)
                    } ?: STAGE_1
                }
                else -> STAGE_1
            }
        }
    }
}

/**
 * 6 functional term classification tags (second axis of dual classification).
 */
enum class TermTag(
    val order: Int,
    val titleRu: String,
    val shortTitleRu: String,
    val titleDe: String
) {
    TOOL(0, "Инструмент", "Инструмент", "Werkzeug"),
    MATERIAL(1, "Материал", "Материал", "Material"),
    EQUIPMENT(2, "Оборудование", "Оборудование", "Maschine"),
    PRODUCT(3, "Конструкция / Деталь", "Конструкция", "Produkt / Bauteil"),
    ACTION(4, "Действие / Глагол", "Действие", "Prozess / Verb"),
    PRACTICE(5, "Фраза / Брак / Документ", "Фраза / Док.", "Praxis / Fehler");

    companion object {
        fun fromStorage(value: String?): TermTag {
            val clean = value?.trim().orEmpty()
            if (clean.isEmpty()) return MATERIAL
            entries.firstOrNull { it.name.equals(clean, ignoreCase = true) }?.let { return it }
            entries.firstOrNull {
                it.titleRu.equals(clean, ignoreCase = true) ||
                    it.shortTitleRu.equals(clean, ignoreCase = true) ||
                    it.titleDe.equals(clean, ignoreCase = true)
            }?.let { return it }
            val lower = clean.lowercase()
            return when {
                lower.contains("инструмент") || lower.contains("werkzeug") || lower == "tools" -> TOOL
                lower.contains("материал") || lower.contains("material") || lower == "materials" -> MATERIAL
                lower.contains("оборуд") || lower.contains("maschine") || lower == "equipment" -> EQUIPMENT
                lower.contains("конструкц") || lower.contains("детал") || lower.contains("produkt") || lower.contains("bauteil") || lower == "products" || lower == "electrical" -> PRODUCT
                lower.contains("действ") || lower.contains("глагол") || lower.contains("prozess") || lower.contains("verb") || lower == "processes" -> ACTION
                lower.contains("фраз") || lower.contains("брак") || lower.contains("докум") || lower.contains("praxis") || lower.contains("fehler") -> PRACTICE
                else -> MATERIAL
            }
        }
    }
}

/**
 * Legacy category enum retained for schematic fallback compatibility.
 */
enum class WordCategory(
    val order: Int,
    val titleRu: String,
    val shortTitleRu: String
) {
    TOOLS(0, "Инструменты и расходники", "Инструменты"),
    MATERIALS(1, "Материалы и плёнки", "Материалы"),
    EQUIPMENT(2, "Оборудование", "Оборудование"),
    PRODUCTS(3, "Продукция и конструкции", "Конструкции"),
    ELECTRICAL(4, "Электрика и крепёж", "Электрика"),
    PROCESSES(5, "Процессы и монтаж", "Монтаж");

    companion object {
        fun fromStorage(value: String): WordCategory =
            entries.firstOrNull { it.name == value } ?: TOOLS

        fun fromTermTag(tag: TermTag): WordCategory = when (tag) {
            TermTag.TOOL -> TOOLS
            TermTag.MATERIAL -> MATERIALS
            TermTag.EQUIPMENT -> EQUIPMENT
            TermTag.PRODUCT -> PRODUCTS
            TermTag.ACTION -> PROCESSES
            TermTag.PRACTICE -> PROCESSES
        }
    }
}

enum class ReviewRating {
    DONT_KNOW,
    HARD,
    KNOW
}

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val germanWord: String,
    val wordType: String, // Grammar article/type: WordType.name (DER, DIE, DAS, VERB, ADJECTIVE, PHRASE)
    val grammarForm: String, // e.g. "Pl: -n", "Sg", "Pl", "hat entgittert", "Adj."
    val russianTranslation: String,
    val category: String, // Legacy compatibility field
    val processStage: Int = 1, // 1..7 -> ProcessStage
    val termTag: String = TermTag.MATERIAL.name, // 1 of 6 -> TermTag
    val difficultyLevel: String = DifficultyLevel.WERKSTATT.name, // BASIS, WERKSTATT, MEISTER
    val exampleDe: String,
    val exampleRu: String,
    val workshopTerm: String = "", // Slang / workshop brand name, e.g. "Dibond"
    val breakdown: String = "", // Compound breakdown, e.g. "Alu + Verbund + die Platte"
    val imageSearchQuery: String = "", // Optional search query for Wikipedia / Wikimedia
    val schematicKey: String, // Built-in Canvas schematic identifier or "custom_<tag>"
    val customImagePath: String? = null, // Local file path in filesDir/card_photos/
    val remoteImageUrl: String? = null, // Persisted Wikipedia / Wikimedia Commons URL
    val disableAutoImage: Boolean = false, // Prevents automatic Wikimedia fetch when true
    val aiImageChecked: Boolean = false, // True after AI reranking or manual user image selection
    val isFavorite: Boolean = false,
    val hasMistake: Boolean = false,
    val isBuiltIn: Boolean = false,
    val srsLevel: Int = 0, // 0 = new, 1 = today, 2 = +2d, 3 = +7d, 4 = +30d
    val nextReviewAt: Long = 0L, // Epoch millis; 0 = due immediately
    val lastReviewedAt: Long = 0L,
    val reviewCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val parsedType: WordType
        get() = WordType.fromStorage(wordType)

    val parsedKind: WordKind
        get() = parsedType.kind

    val parsedStage: ProcessStage
        get() = ProcessStage.fromNumber(processStage)

    val parsedTermTag: TermTag
        get() = TermTag.fromStorage(termTag)

    val parsedDifficulty: DifficultyLevel
        get() = DifficultyLevel.fromStorage(difficultyLevel)

    val parsedCategory: WordCategory
        get() = WordCategory.fromStorage(category)

    val effectivePhotoQuery: String
        get() = imageSearchQuery.trim().ifBlank { germanWord }

    /**
     * Detects Plural-only nouns (e.g. "die Profilbuchstaben", "die Druckdaten",
     * "die Verklebehandschuhe", "die Sicherheitsschuhe", "die Arbeitshandschuhe")
     * where grammarForm is strictly "Pl" / "Pl." / "(Pl.)" (NOT "Pl: -n", "Pl: -e", etc.).
     */
    val isPluralOnly: Boolean
        get() {
            val form = grammarForm.trim().lowercase()
            return form == "pl" || form == "pl." || form == "(pl.)" || form == "(pl)" ||
                form.startsWith("nur pl") || form.startsWith("plural")
        }

    /**
     * Strict filter for Article Sprint:
     * ONLY singular nouns with der/die/das article — excludes verbs, adjectives, phrases,
     * and Plural-only nouns (whose "die" is plural, not feminine singular).
     */
    val isEligibleForArticleSprint: Boolean
        get() = parsedType.hasArticle && !isPluralOnly

    /**
     * Auto-fetching from Wikimedia is disabled if explicitly turned off for this card,
     * or for verbs/adjectives/phrases and documents/errors (which look cleaner with bespoke schematics
     * unless the user manually picks a photo).
     */
    val allowsAutoImageFetch: Boolean
        get() = !disableAutoImage &&
            parsedTermTag != TermTag.ACTION &&
            parsedTermTag != TermTag.PRACTICE &&
            parsedType != WordType.VERB &&
            parsedType != WordType.ADJECTIVE &&
            parsedType != WordType.PHRASE

    /**
     * Eligible for automatic AI visual image reranking:
     * concrete object categories only, no user-provided local photo, auto-images enabled, not yet checked.
     */
    val isEligibleForAiImageCheck: Boolean
        get() = !aiImageChecked &&
            !disableAutoImage &&
            customImagePath.isNullOrBlank() &&
            parsedType.kind == WordKind.NOUN &&
            parsedTermTag in setOf(
                TermTag.TOOL,
                TermTag.MATERIAL,
                TermTag.EQUIPMENT,
                TermTag.PRODUCT
            )

    val fullGermanDisplay: String
        get() = if (parsedType.hasArticle) "${parsedType.article} $germanWord" else germanWord

    val spokenGermanText: String
        get() = fullGermanDisplay

    val isLearned: Boolean
        get() = srsLevel >= 3

    val isDifficultOrFavorite: Boolean
        get() = isFavorite || hasMistake || srsLevel == 1

    fun isDueForReview(nowMillis: Long): Boolean {
        return srsLevel <= 1 || nextReviewAt <= nowMillis
    }
}

@Entity(tableName = "custom_sections")
data class CustomSectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val titleRu: String,
    val subtitleDe: String = "",
    val descriptionRu: String = "",
    val iconKey: String = "spark",
    val accentHex: String = "#1E88E5",
    val sourceTopic: String = "",
    val isAiGenerated: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "section_word_cross_ref",
    primaryKeys = ["sectionId", "wordId"],
    foreignKeys = [
        ForeignKey(
            entity = CustomSectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = WordEntity::class,
            parentColumns = ["id"],
            childColumns = ["wordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["wordId"])]
)
data class SectionWordCrossRef(
    val sectionId: Long,
    val wordId: Long
)

data class CustomSectionSummary(
    val section: CustomSectionEntity,
    val wordIds: Set<Long>
) {
    val wordCount: Int
        get() = wordIds.size
}

