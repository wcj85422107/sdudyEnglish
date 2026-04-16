package com.weicijia.studyenglish.importer

data class ImportedDocument(
    val displayName: String,
    val extension: String,
    val text: String
)

data class ParsedVocabularyCandidate(
    val term: String,
    val translation: String,
    val ipa: String = "",
    val partOfSpeech: String = "",
    val grammarHint: String = "",
    val exampleSentence: String = "",
    val sourceLine: String = "",
    val parseConfidence: Double = 0.0
)
