package com.weicijia.studyenglish.ui

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.weicijia.studyenglish.data.CourseSummary
import com.weicijia.studyenglish.data.StudyDatabase
import com.weicijia.studyenglish.data.StudyRepository
import com.weicijia.studyenglish.data.VocabItemEntity
import com.weicijia.studyenglish.data.WordOverview
import com.weicijia.studyenglish.deepseek.DeepSeekSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class StudyEnglishViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudyRepository(StudyDatabase.getInstance(application))
    private val deepSeekSettings = DeepSeekSettings(application)

    var isImporting by mutableStateOf(false)
        private set

    var isAiProcessing by mutableStateOf(false)
        private set

    var notice by mutableStateOf<String?>(null)
        private set

    private val wordLookupStates = mutableStateMapOf<String, WordLookupUiState>()

    fun courseSummaries(): Flow<List<CourseSummary>> = repository.observeCourseSummaries(System.currentTimeMillis())

    fun courseSummary(courseId: Long): Flow<CourseSummary?> =
        repository.observeCourseSummary(courseId, System.currentTimeMillis())

    fun draftItems(courseId: Long): Flow<List<VocabItemEntity>> = repository.observeDraftItems(courseId)

    fun acceptedItems(courseId: Long): Flow<List<VocabItemEntity>> = repository.observeAcceptedItems(courseId)

    fun favoriteItems(): Flow<List<VocabItemEntity>> = repository.observeFavoriteItems()

    fun allAcceptedWordOverviews(): Flow<List<WordOverview>> = repository.observeAllAcceptedWordOverviews()

    fun reviewItems(courseId: Long): Flow<List<VocabItemEntity>> =
        repository.observeReviewItems(courseId, System.currentTimeMillis())

    fun allReviewItems(): Flow<List<VocabItemEntity>> =
        repository.observeAllReviewItems(System.currentTimeMillis())

    fun newItems(courseId: Long): Flow<List<VocabItemEntity>> = repository.observeNewItems(courseId)

    fun item(itemId: Long): Flow<VocabItemEntity?> = repository.observeItem(itemId)

    fun wordLookupState(term: String): WordLookupUiState = wordLookupStates[term.lookupKey()].orDefault()

    fun lookupWord(term: String, forceRefresh: Boolean = false) {
        val key = term.lookupKey()
        if (key.isBlank()) return
        val existing = wordLookupStates[key]
        if (!forceRefresh && (existing?.entry != null || existing?.isLoading == true)) return

        wordLookupStates[key] = WordLookupUiState(isLoading = true)
        viewModelScope.launch {
            runCatching {
                repository.lookupWord(term)
            }.onSuccess { entry ->
                wordLookupStates[key] = if (entry != null) {
                    WordLookupUiState(entry = entry)
                } else {
                    WordLookupUiState(error = "未查到网络词典结果")
                }
            }.onFailure { throwable ->
                wordLookupStates[key] = WordLookupUiState(error = throwable.message ?: "查询失败")
            }
        }
    }

    fun importDocument(contentResolver: ContentResolver, uri: Uri, onSuccess: (Long) -> Unit) {
        val apiKey = deepSeekSettings.getApiKey()
        if (apiKey.isBlank()) {
            notice = "请先填写 DeepSeek API key。"
            return
        }
        viewModelScope.launch {
            isImporting = true
            runCatching {
                repository.importDocument(contentResolver, uri, apiKey)
            }.onSuccess { courseId ->
                notice = "文档已交给 DeepSeek 生成词条，请继续确认结果。"
                onSuccess(courseId)
            }.onFailure { throwable ->
                notice = throwable.message ?: "导入失败"
            }
            isImporting = false
        }
    }

    fun exportDraftCourseForDeepSeek(
        contentResolver: ContentResolver,
        courseId: Long,
        onReady: (String) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                repository.buildDeepSeekDraftExport(contentResolver, courseId)
            }.onSuccess { payload ->
                notice = "已生成 DeepSeek 导出内容。"
                onReady(payload)
            }.onFailure { throwable ->
                notice = throwable.message ?: "导出失败"
            }
        }
    }

    fun deepSeekApiKey(): String = deepSeekSettings.getApiKey()

    fun saveDeepSeekApiKey(apiKey: String) {
        deepSeekSettings.saveApiKey(apiKey)
    }

    fun processDraftCourseWithDeepSeek(contentResolver: ContentResolver, courseId: Long) {
        val apiKey = deepSeekSettings.getApiKey()
        if (apiKey.isBlank()) {
            notice = "请先填写 DeepSeek API key。"
            return
        }

        viewModelScope.launch {
            isAiProcessing = true
            runCatching {
                repository.processDraftWithDeepSeek(contentResolver, courseId, apiKey)
            }.onSuccess {
                notice = "DeepSeek 已重新整理当前草稿词条。"
            }.onFailure { throwable ->
                notice = throwable.message ?: "DeepSeek 处理失败"
            }
            isAiProcessing = false
        }
    }

    fun updateDraftItem(item: VocabItemEntity) {
        viewModelScope.launch {
            repository.updateDraftItem(item)
        }
    }

    fun acceptDraftItem(itemId: Long, courseId: Long) {
        viewModelScope.launch {
            repository.acceptDraftItem(itemId, courseId)
        }
    }

    fun acceptAllDraftItems(courseId: Long) {
        viewModelScope.launch {
            repository.acceptAllDraftItems(courseId)
            notice = "已接受当前课程的可用词条。"
        }
    }

    fun deleteDraftItem(itemId: Long, courseId: Long) {
        viewModelScope.launch {
            repository.deleteDraftItem(itemId, courseId)
        }
    }

    fun discardDraftCourse(courseId: Long) {
        viewModelScope.launch {
            repository.discardDraftCourse(courseId)
        }
    }

    fun deleteCourse(courseId: Long) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            notice = "课程已删除。"
        }
    }

    fun setFavorite(itemId: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(itemId, isFavorite)
        }
    }

    fun markNewWordLearned(itemId: Long) {
        viewModelScope.launch {
            repository.markNewWordLearned(itemId)
        }
    }

    fun postponeNewWord(itemId: Long) {
        viewModelScope.launch {
            repository.postponeNewWord(itemId)
        }
    }

    fun markRemembered(itemId: Long) {
        viewModelScope.launch {
            repository.markRemembered(itemId)
        }
    }

    fun markForgotten(itemId: Long) {
        viewModelScope.launch {
            repository.markForgotten(itemId)
        }
    }

    fun consumeNotice() {
        notice = null
    }

    private fun String.lookupKey(): String = trim().lowercase()

    private fun WordLookupUiState?.orDefault(): WordLookupUiState = this ?: WordLookupUiState()
}
