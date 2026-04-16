package com.weicijia.studyenglish.ui

import com.weicijia.studyenglish.dictionary.FreeDictionaryEntry

data class WordLookupUiState(
    val isLoading: Boolean = false,
    val entry: FreeDictionaryEntry? = null,
    val error: String? = null
)
