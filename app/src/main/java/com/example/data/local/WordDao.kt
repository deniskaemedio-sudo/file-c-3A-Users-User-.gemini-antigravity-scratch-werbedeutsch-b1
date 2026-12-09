package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.WordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY isBuiltIn DESC, id ASC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words ORDER BY isBuiltIn DESC, id ASC")
    suspend fun getAllWordsOnce(): List<WordEntity>

    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    fun observeWordById(id: Long): Flow<WordEntity?>

    @Query("SELECT * FROM words WHERE id = :id LIMIT 1")
    suspend fun getWordById(id: Long): WordEntity?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(words: List<WordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(word: WordEntity): Long

    @Update
    suspend fun update(word: WordEntity)

    @Query("UPDATE words SET customImagePath = :path WHERE id = :id")
    suspend fun updateCustomImagePath(id: Long, path: String?)

    @Query("UPDATE words SET remoteImageUrl = :url WHERE id = :id")
    suspend fun updateRemoteImageUrl(id: Long, url: String?)

    @Query("UPDATE words SET customImagePath = :localPath, remoteImageUrl = :remoteUrl WHERE id = :id")
    suspend fun updateImages(id: Long, localPath: String?, remoteUrl: String?)

    @Query("UPDATE words SET customImagePath = :localPath, remoteImageUrl = :remoteUrl, disableAutoImage = :disableAutoImage, aiImageChecked = :aiImageChecked WHERE id = :id")
    suspend fun updateImagesAndAutoFlag(
        id: Long,
        localPath: String?,
        remoteUrl: String?,
        disableAutoImage: Boolean,
        aiImageChecked: Boolean = true
    )

    @Query("UPDATE words SET remoteImageUrl = :remoteUrl, disableAutoImage = :disableAutoImage, aiImageChecked = :aiImageChecked WHERE id = :id")
    suspend fun updateAiImageOutcome(
        id: Long,
        remoteUrl: String?,
        disableAutoImage: Boolean,
        aiImageChecked: Boolean
    )

    @Query("UPDATE words SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE words SET hasMistake = :hasMistake WHERE id = :id")
    suspend fun updateMistake(id: Long, hasMistake: Boolean)

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteById(id: Long)
}
