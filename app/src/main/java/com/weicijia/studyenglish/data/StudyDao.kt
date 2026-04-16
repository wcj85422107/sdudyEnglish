package com.weicijia.studyenglish.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Query(
        """
        SELECT c.id, c.title, c.sourceName, c.status, c.createdAt,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0) AS totalCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0 AND v.learningState = 'NEW') AS newCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 0 AND v.isDeleted = 0) AS pendingCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0 AND v.learningState != 'NEW' AND v.dueAt <= :now) AS reviewCount
        FROM courses c
        ORDER BY c.createdAt DESC
        """
    )
    fun observeCourseSummaries(now: Long): Flow<List<CourseSummary>>

    @Query(
        """
        SELECT c.id, c.title, c.sourceName, c.status, c.createdAt,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0) AS totalCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0 AND v.learningState = 'NEW') AS newCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 0 AND v.isDeleted = 0) AS pendingCount,
               (SELECT COUNT(*) FROM vocab_items v WHERE v.courseId = c.id AND v.isAccepted = 1 AND v.isDeleted = 0 AND v.learningState != 'NEW' AND v.dueAt <= :now) AS reviewCount
        FROM courses c
        WHERE c.id = :courseId
        """
    )
    fun observeCourseSummary(courseId: Long, now: Long): Flow<CourseSummary?>

    @Query("UPDATE courses SET status = :status WHERE id = :courseId")
    suspend fun updateStatus(courseId: Long, status: String)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourse(courseId: Long)

    @Query("SELECT * FROM courses WHERE id = :courseId")
    suspend fun getCourse(courseId: Long): CourseEntity?
}

@Dao
interface VocabDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<VocabItemEntity>)

    @Update
    suspend fun updateItem(item: VocabItemEntity)

    @Query("SELECT * FROM vocab_items WHERE courseId = :courseId AND isDeleted = 0 AND isAccepted = 0 ORDER BY parseConfidence DESC, id ASC")
    fun observeDraftItems(courseId: Long): Flow<List<VocabItemEntity>>

    @Query("SELECT * FROM vocab_items WHERE courseId = :courseId AND isDeleted = 0 AND isAccepted = 0 ORDER BY parseConfidence DESC, id ASC")
    suspend fun getDraftItems(courseId: Long): List<VocabItemEntity>

    @Query("SELECT * FROM vocab_items WHERE courseId = :courseId AND isDeleted = 0 AND isAccepted = 1 ORDER BY term ASC")
    fun observeAcceptedItems(courseId: Long): Flow<List<VocabItemEntity>>

    @Query("SELECT * FROM vocab_items WHERE isDeleted = 0 AND isAccepted = 1 AND isFavorite = 1 ORDER BY term COLLATE NOCASE ASC")
    fun observeFavoriteItems(): Flow<List<VocabItemEntity>>

    @Query(
        """
        SELECT v.id, v.courseId, c.title AS courseTitle, v.term, v.translation, v.alternativeTranslation, v.ipa, v.partOfSpeech, v.isFavorite, v.learningState, v.dueAt
        FROM vocab_items v
        INNER JOIN courses c ON c.id = v.courseId
        WHERE v.isDeleted = 0 AND v.isAccepted = 1
        ORDER BY v.term COLLATE NOCASE ASC
        """
    )
    fun observeAllAcceptedWordOverviews(): Flow<List<WordOverview>>

    @Query("SELECT * FROM vocab_items WHERE courseId = :courseId AND isDeleted = 0 AND isAccepted = 1 AND learningState != 'NEW' AND dueAt <= :now ORDER BY dueAt ASC, id ASC")
    fun observeDueReviewItems(courseId: Long, now: Long): Flow<List<VocabItemEntity>>

    @Query("SELECT * FROM vocab_items WHERE isDeleted = 0 AND isAccepted = 1 AND learningState != 'NEW' AND learningState != 'MASTERED' AND dueAt <= :now ORDER BY dueAt ASC, id ASC")
    fun observeAllDueReviewItems(now: Long): Flow<List<VocabItemEntity>>

    @Query("SELECT * FROM vocab_items WHERE courseId = :courseId AND isDeleted = 0 AND isAccepted = 1 AND learningState = 'NEW' ORDER BY parseConfidence DESC, id ASC")
    fun observeNewItems(courseId: Long): Flow<List<VocabItemEntity>>

    @Query("SELECT * FROM vocab_items WHERE id = :itemId")
    suspend fun getItem(itemId: Long): VocabItemEntity?

    @Query("SELECT * FROM vocab_items WHERE id = :itemId")
    fun observeItem(itemId: Long): Flow<VocabItemEntity?>

    @Query("UPDATE vocab_items SET isAccepted = 1 WHERE id = :itemId")
    suspend fun acceptItem(itemId: Long)

    @Query("UPDATE vocab_items SET isAccepted = 1 WHERE courseId = :courseId AND isDeleted = 0")
    suspend fun acceptAllItems(courseId: Long)

    @Query("UPDATE vocab_items SET isFavorite = :isFavorite WHERE id = :itemId")
    suspend fun updateFavorite(itemId: Long, isFavorite: Boolean)

    @Query("UPDATE vocab_items SET isDeleted = 1 WHERE id = :itemId")
    suspend fun markDeleted(itemId: Long)

    @Query("SELECT COUNT(*) FROM vocab_items WHERE courseId = :courseId AND isAccepted = 0 AND isDeleted = 0")
    suspend fun countPending(courseId: Long): Int

    @Query("DELETE FROM vocab_items WHERE courseId = :courseId")
    suspend fun deleteItemsForCourse(courseId: Long)

    @Query("DELETE FROM vocab_items WHERE courseId = :courseId AND isAccepted = 0")
    suspend fun deleteDraftItemsForCourse(courseId: Long)
}
