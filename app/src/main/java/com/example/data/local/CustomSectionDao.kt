package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CustomSectionEntity
import com.example.data.model.SectionWordCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomSectionDao {
    @Query("SELECT * FROM custom_sections ORDER BY createdAt DESC, id DESC")
    fun observeAllSections(): Flow<List<CustomSectionEntity>>

    @Query("SELECT * FROM section_word_cross_ref")
    fun observeAllCrossRefs(): Flow<List<SectionWordCrossRef>>

    @Query("SELECT * FROM custom_sections WHERE id = :sectionId LIMIT 1")
    suspend fun getSectionById(sectionId: Long): CustomSectionEntity?

    @Query("SELECT * FROM custom_sections ORDER BY createdAt DESC, id DESC")
    suspend fun getAllSectionsOnce(): List<CustomSectionEntity>

    @Query("SELECT wordId FROM section_word_cross_ref WHERE sectionId = :sectionId")
    suspend fun getWordIdsForSection(sectionId: Long): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSection(section: CustomSectionEntity): Long

    @Update
    suspend fun updateSection(section: CustomSectionEntity)

    @Query("DELETE FROM custom_sections WHERE id = :sectionId")
    suspend fun deleteSectionById(sectionId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRefs(refs: List<SectionWordCrossRef>)

    @Query("DELETE FROM section_word_cross_ref WHERE sectionId = :sectionId AND wordId = :wordId")
    suspend fun deleteCrossRef(sectionId: Long, wordId: Long)
}
