package com.weicijia.studyenglish.dictionary

data class FreeDictionaryEntry(
    val word: String,
    val phonetic: String,
    val origin: String,
    val pronunciations: List<PronunciationVariant>,
    val meanings: List<DictionaryMeaning>
)

data class PronunciationVariant(
    val label: String,
    val phonetic: String,
    val audioUrl: String
)

data class DictionaryMeaning(
    val partOfSpeech: String,
    val definitions: List<DictionaryDefinition>
)

data class DictionaryDefinition(
    val definition: String,
    val example: String
)
