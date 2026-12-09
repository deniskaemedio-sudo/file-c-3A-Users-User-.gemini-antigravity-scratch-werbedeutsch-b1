package com.example.data.local

import com.example.data.model.WordEntity

/**
 * Central provider for the built-in WerbeDeutsch B1 vocabulary across all 7 production stages.
 * Modularized by stage in [SeedStage1] .. [SeedStage7] to keep every file clean and maintainable.
 */
object SeedData {
    fun initialWords(nowMillis: Long = System.currentTimeMillis()): List<WordEntity> =
        SeedStage1.words(nowMillis) +
            SeedStage2.words(nowMillis) +
            SeedStage3.words(nowMillis) +
            SeedStage4.words(nowMillis) +
            SeedStage5.words(nowMillis) +
            SeedStage6.words(nowMillis) +
            SeedStage7.words(nowMillis)
}
