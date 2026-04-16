package com.weicijia.studyenglish.data

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import com.weicijia.studyenglish.deepseek.DeepSeekClient
import com.weicijia.studyenglish.deepseek.DeepSeekDraftItem
import com.weicijia.studyenglish.dictionary.FreeDictionaryClient
import com.weicijia.studyenglish.dictionary.FreeDictionaryEntry
import com.weicijia.studyenglish.export.DeepSeekExportFormatter
import com.weicijia.studyenglish.importer.DocumentTextExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class StudyRepository(
    private val database: StudyDatabase,
    private val freeDictionaryClient: FreeDictionaryClient = FreeDictionaryClient(),
    private val deepSeekClient: DeepSeekClient = DeepSeekClient()
) {
    private val courseDao = database.courseDao()
    private val vocabDao = database.vocabDao()

    fun observeCourseSummaries(now: Long): Flow<List<CourseSummary>> = courseDao.observeCourseSummaries(now)

    fun observeCourseSummary(courseId: Long, now: Long): Flow<CourseSummary?> =
        courseDao.observeCourseSummary(courseId, now)

    fun observeDraftItems(courseId: Long): Flow<List<VocabItemEntity>> = vocabDao.observeDraftItems(courseId)

    fun observeAcceptedItems(courseId: Long): Flow<List<VocabItemEntity>> = vocabDao.observeAcceptedItems(courseId)

    fun observeFavoriteItems(): Flow<List<VocabItemEntity>> = vocabDao.observeFavoriteItems()

    fun observeAllAcceptedWordOverviews(): Flow<List<WordOverview>> = vocabDao.observeAllAcceptedWordOverviews()

    fun observeReviewItems(courseId: Long, now: Long): Flow<List<VocabItemEntity>> =
        vocabDao.observeDueReviewItems(courseId, now)

    fun observeAllReviewItems(now: Long): Flow<List<VocabItemEntity>> =
        vocabDao.observeAllDueReviewItems(now)

    fun observeNewItems(courseId: Long): Flow<List<VocabItemEntity>> = vocabDao.observeNewItems(courseId)

    fun observeItem(itemId: Long): Flow<VocabItemEntity?> = vocabDao.observeItem(itemId)

    suspend fun lookupWord(term: String): FreeDictionaryEntry? = withContext(Dispatchers.IO) {
        freeDictionaryClient.lookup(term)
    }

    suspend fun buildDeepSeekDraftExport(contentResolver: ContentResolver, courseId: Long): String = withContext(Dispatchers.IO) {
        val course = courseDao.getCourse(courseId) ?: error("找不到对应课程。")
        val draftItems = vocabDao.getDraftItems(courseId)
        require(draftItems.isNotEmpty()) { "当前课程没有待整理词条。"}

        val rawText = course.sourceUri
            ?.takeIf { it.isNotBlank() }
            ?.let { sourceUri ->
                runCatching {
                    DocumentTextExtractor.importDocument(contentResolver, Uri.parse(sourceUri)).text
                }.getOrDefault("")
            }
            .orEmpty()

        DeepSeekExportFormatter.buildDraftPrompt(
            course = course,
            rawText = rawText,
            draftItems = draftItems
        )
    }

    suspend fun processDraftWithDeepSeek(
        contentResolver: ContentResolver,
        courseId: Long,
        apiKey: String
    ) = withContext(Dispatchers.IO) {
        val prompt = buildDeepSeekDraftExport(contentResolver, courseId)
        val items = deepSeekClient.cleanDraftVocabulary(apiKey = apiKey, prompt = prompt)
        replaceDraftItems(courseId, items)
    }

    suspend fun importDocument(contentResolver: ContentResolver, uri: Uri, apiKey: String): Long = withContext(Dispatchers.IO) {
        val importedDocument = DocumentTextExtractor.importDocument(contentResolver, uri)
        val prompt = DeepSeekExportFormatter.buildImportPrompt(
            documentName = importedDocument.displayName,
            rawText = importedDocument.text
        )
        val candidates = deepSeekClient.cleanDraftVocabulary(apiKey = apiKey, prompt = prompt)
        require(candidates.isNotEmpty()) { "DeepSeek 没有返回可学习词条，请检查文档内容。" }

        database.withTransaction {
            val courseId = courseDao.insertCourse(
                CourseEntity(
                    title = importedDocument.displayName.substringBeforeLast('.'),
                    sourceName = importedDocument.displayName,
                    sourceUri = uri.toString(),
                    status = CourseStatus.Draft
                )
            )

            vocabDao.insertItems(
                candidates.map { candidate ->
                    VocabItemEntity(
                        courseId = courseId,
                        term = candidate.term,
                        normalizedTerm = candidate.term.lowercase(),
                        translation = candidate.translation,
                        alternativeTranslation = candidate.alternativeTranslation,
                        ipa = candidate.ipa,
                        partOfSpeech = candidate.partOfSpeech,
                        grammarHint = candidate.note,
                        exampleSentence = candidate.exampleSentence,
                        sourceLine = importedDocument.displayName,
                        parseConfidence = 0.99,
                        isAccepted = false
                    )
                }
            )

            courseId
        }
    }

    suspend fun updateDraftItem(item: VocabItemEntity) = withContext(Dispatchers.IO) {
        vocabDao.updateItem(
            item.copy(
                normalizedTerm = item.term.lowercase().trim()
            )
        )
    }

    suspend fun acceptDraftItem(itemId: Long, courseId: Long) = withContext(Dispatchers.IO) {
        vocabDao.acceptItem(itemId)
        activateCourseIfReady(courseId)
    }

    suspend fun acceptAllDraftItems(courseId: Long) = withContext(Dispatchers.IO) {
        vocabDao.acceptAllItems(courseId)
        activateCourseIfReady(courseId)
    }

    suspend fun deleteDraftItem(itemId: Long, courseId: Long) = withContext(Dispatchers.IO) {
        vocabDao.markDeleted(itemId)
        activateCourseIfReady(courseId)
    }

    suspend fun discardDraftCourse(courseId: Long) = withContext(Dispatchers.IO) {
        database.withTransaction {
            vocabDao.deleteItemsForCourse(courseId)
            courseDao.deleteCourse(courseId)
        }
    }

    suspend fun deleteCourse(courseId: Long) = withContext(Dispatchers.IO) {
        database.withTransaction {
            vocabDao.deleteItemsForCourse(courseId)
            courseDao.deleteCourse(courseId)
        }
    }

    suspend fun setFavorite(itemId: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        vocabDao.updateFavorite(itemId, isFavorite)
    }

    suspend fun markNewWordLearned(itemId: Long) = withContext(Dispatchers.IO) {
        val item = vocabDao.getItem(itemId) ?: return@withContext
        val now = System.currentTimeMillis()
        vocabDao.updateItem(
            item.copy(
                learningState = LearningState.Learning,
                dueAt = ReviewScheduler.dueAfterLearning(now),
                lastReviewedAt = now,
                rememberCount = item.rememberCount + 1
            )
        )
    }

    suspend fun postponeNewWord(itemId: Long) = withContext(Dispatchers.IO) {
        val item = vocabDao.getItem(itemId) ?: return@withContext
        val now = System.currentTimeMillis()
        vocabDao.updateItem(
            item.copy(
                learningState = LearningState.Learning,
                dueAt = ReviewScheduler.dueAfterForget(now),
                lastReviewedAt = now,
                forgetCount = item.forgetCount + 1
            )
        )
    }

    suspend fun markRemembered(itemId: Long) = withContext(Dispatchers.IO) {
        val item = vocabDao.getItem(itemId) ?: return@withContext
        val now = System.currentTimeMillis()
        val nextCount = item.rememberCount + 1
        vocabDao.updateItem(
            item.copy(
                learningState = if (nextCount >= 4) LearningState.Mastered else LearningState.Review,
                rememberCount = nextCount,
                dueAt = if (nextCount >= 4) Long.MAX_VALUE else ReviewScheduler.dueAfterRemember(now, item.rememberCount),
                lastReviewedAt = now
            )
        )
    }

    suspend fun markForgotten(itemId: Long) = withContext(Dispatchers.IO) {
        val item = vocabDao.getItem(itemId) ?: return@withContext
        val now = System.currentTimeMillis()
        vocabDao.updateItem(
            item.copy(
                learningState = LearningState.Learning,
                forgetCount = item.forgetCount + 1,
                dueAt = ReviewScheduler.dueAfterForget(now),
                lastReviewedAt = now
            )
        )
    }

    private suspend fun activateCourseIfReady(courseId: Long) {
        if (vocabDao.countPending(courseId) == 0) {
            courseDao.updateStatus(courseId, CourseStatus.Active)
        }
    }

    private suspend fun replaceDraftItems(courseId: Long, items: List<DeepSeekDraftItem>) {
        database.withTransaction {
            vocabDao.deleteDraftItemsForCourse(courseId)
            vocabDao.insertItems(
                items.map { item ->
                    VocabItemEntity(
                        courseId = courseId,
                        term = item.term,
                        normalizedTerm = item.term.lowercase().trim(),
                        translation = item.translation,
                        alternativeTranslation = item.alternativeTranslation,
                        ipa = item.ipa,
                        partOfSpeech = item.partOfSpeech,
                        grammarHint = item.note,
                        exampleSentence = item.exampleSentence,
                        sourceLine = item.note,
                        parseConfidence = 0.99,
                        isAccepted = false
                    )
                }
            )
        }
    }
}
