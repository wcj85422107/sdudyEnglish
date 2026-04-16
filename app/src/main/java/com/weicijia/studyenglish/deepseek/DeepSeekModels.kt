package com.weicijia.studyenglish.deepseek

data class DeepSeekDraftItem(
    val term: String,
    val translation: String,
    val alternativeTranslation: String,
    val partOfSpeech: String,
    val ipa: String,
    val exampleSentence: String,
    val note: String
)
