package com.weicijia.studyenglish.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object CourseStatus {
    const val Draft = "DRAFT"
    const val Active = "ACTIVE"
}

object LearningState {
    const val New = "NEW"
    const val Learning = "LEARNING"
    const val Review = "REVIEW"
    const val Mastered = "MASTERED"
}

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceName: String,
    val sourceUri: String?,
    val status: String = CourseStatus.Draft,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocab_items")
data class VocabItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val term: String,
    val normalizedTerm: String,
    val translation: String = "",
    val alternativeTranslation: String = "",
    val ipa: String = "",
    val partOfSpeech: String = "",
    val grammarHint: String = "",
    val exampleSentence: String = "",
    val sourceLine: String = "",
    val parseConfidence: Double = 0.0,
    val isFavorite: Boolean = false,
    val isAccepted: Boolean = false,
    val isDeleted: Boolean = false,
    val learningState: String = LearningState.New,
    val rememberCount: Int = 0,
    val forgetCount: Int = 0,
    val dueAt: Long = 0L,
    val lastReviewedAt: Long = 0L
)

data class CourseSummary(
    val id: Long,
    val title: String,
    val sourceName: String,
    val status: String,
    val createdAt: Long,
    val totalCount: Int,
    val newCount: Int,
    val pendingCount: Int,
    val reviewCount: Int
)

data class WordOverview(
    val id: Long,
    val courseId: Long,
    val courseTitle: String,
    val term: String,
    val translation: String,
    val alternativeTranslation: String,
    val ipa: String,
    val partOfSpeech: String,
    val isFavorite: Boolean,
    val learningState: String,
    val dueAt: Long
)
