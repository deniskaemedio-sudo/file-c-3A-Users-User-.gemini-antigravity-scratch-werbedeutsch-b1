package com.example.data.local

import com.example.data.model.DifficultyLevel
import com.example.data.model.ProcessStage
import com.example.data.model.TermTag
import com.example.data.model.WordCategory
import com.example.data.model.WordEntity
import com.example.data.model.WordType

internal object SeedHelpers {
    fun noun(
        german: String,
        type: WordType,
        plural: String,
        ru: String,
        stage: ProcessStage,
        tag: TermTag,
        difficulty: DifficultyLevel,
        exDe: String,
        exRu: String,
        workshop: String = "",
        breakdown: String = "",
        schematic: String,
        query: String = "",
        category: WordCategory = WordCategory.fromTermTag(tag),
        nowMillis: Long
    ): WordEntity = WordEntity(
        germanWord = german,
        wordType = type.name,
        grammarForm = plural,
        russianTranslation = ru,
        category = category.name,
        processStage = stage.stageNumber,
        termTag = tag.name,
        difficultyLevel = difficulty.name,
        exampleDe = exDe,
        exampleRu = exRu,
        workshopTerm = workshop,
        breakdown = breakdown,
        imageSearchQuery = query,
        schematicKey = schematic,
        disableAutoImage = true,
        isBuiltIn = true,
        createdAt = nowMillis
    )

    fun verb(
        german: String,
        perfekt: String,
        ru: String,
        stage: ProcessStage,
        difficulty: DifficultyLevel,
        exDe: String,
        exRu: String,
        workshop: String = "",
        breakdown: String = "",
        schematic: String,
        nowMillis: Long
    ): WordEntity = WordEntity(
        germanWord = german,
        wordType = WordType.VERB.name,
        grammarForm = perfekt,
        russianTranslation = ru,
        category = WordCategory.PROCESSES.name,
        processStage = stage.stageNumber,
        termTag = TermTag.ACTION.name,
        difficultyLevel = difficulty.name,
        exampleDe = exDe,
        exampleRu = exRu,
        workshopTerm = workshop,
        breakdown = breakdown,
        imageSearchQuery = "",
        schematicKey = schematic,
        disableAutoImage = true,
        isBuiltIn = true,
        createdAt = nowMillis
    )

    fun adj(
        german: String,
        ru: String,
        stage: ProcessStage,
        difficulty: DifficultyLevel,
        exDe: String,
        exRu: String,
        workshop: String = "",
        breakdown: String = "",
        schematic: String,
        nowMillis: Long
    ): WordEntity = WordEntity(
        germanWord = german,
        wordType = WordType.ADJECTIVE.name,
        grammarForm = "Adj.",
        russianTranslation = ru,
        category = WordCategory.PROCESSES.name,
        processStage = stage.stageNumber,
        termTag = TermTag.PRACTICE.name,
        difficultyLevel = difficulty.name,
        exampleDe = exDe,
        exampleRu = exRu,
        workshopTerm = workshop,
        breakdown = breakdown,
        imageSearchQuery = "",
        schematicKey = schematic,
        disableAutoImage = true,
        isBuiltIn = true,
        createdAt = nowMillis
    )

    fun phrase(
        german: String,
        ru: String,
        stage: ProcessStage,
        difficulty: DifficultyLevel,
        exDe: String,
        exRu: String,
        workshop: String = "",
        breakdown: String = "",
        schematic: String,
        nowMillis: Long
    ): WordEntity = WordEntity(
        germanWord = german,
        wordType = WordType.PHRASE.name,
        grammarForm = "Redewendung",
        russianTranslation = ru,
        category = WordCategory.PROCESSES.name,
        processStage = stage.stageNumber,
        termTag = TermTag.PRACTICE.name,
        difficultyLevel = difficulty.name,
        exampleDe = exDe,
        exampleRu = exRu,
        workshopTerm = workshop,
        breakdown = breakdown,
        imageSearchQuery = "",
        schematicKey = schematic,
        disableAutoImage = true,
        isBuiltIn = true,
        createdAt = nowMillis
    )
}
