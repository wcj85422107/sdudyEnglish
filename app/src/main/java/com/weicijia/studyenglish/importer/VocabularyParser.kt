package com.weicijia.studyenglish.importer

import java.util.Locale

object VocabularyParser {
    private val chineseRegex = Regex("[\\u4e00-\\u9fff]")
    private val englishRegex = Regex("[A-Za-z]")
    private val leadingIndexRegex = Regex("^([A-Za-z]*\\s*)?(lesson\\s*\\d+|词汇表?\\S*|词汇\\S*)$", RegexOption.IGNORE_CASE)
    private val numberedPrefixRegex = Regex("^\\s*[•·‣\\-–—]*\\s*(\\d+)[、,，.)）\\s-]*")
    private val partOfSpeechRegex = Regex("\\b(n\\.|v\\.|vt\\.|vi\\.|adj\\.|adv\\.|ad\\.|prep\\.|phr\\.|pron\\.)\\b", RegexOption.IGNORE_CASE)
    private val englishChunkRegex = Regex("[A-Za-z][A-Za-z0-9&'./()\\- ]*[A-Za-z)]")
    private val chineseChunkRegex = Regex("[\\u4e00-\\u9fff][\\u4e00-\\u9fff0-9，。、《》；：（）()、·\\-\\s]*")
    private val metadataMarkers = listOf(
        "made by",
        "learn it by heart",
        "使用方法",
        "打印店"
    )

    fun parse(rawText: String): List<ParsedVocabularyCandidate> {
        val cleanLines = rawText
            .lines()
            .map(::normalizeLine)
            .filter { it.isNotBlank() && !leadingIndexRegex.matches(it) && !looksLikeMetadata(it) }

        val directCandidates = mutableListOf<ParsedVocabularyCandidate>()
        val englishOnly = mutableListOf<LineFragment>()
        val chineseOnly = mutableListOf<LineFragment>()

        cleanLines.forEach { original ->
            val fragment = parseLineFragment(original)
            val line = fragment.content
            when {
                hasEnglish(line) && hasChinese(line) -> {
                    if (shouldTreatAsChineseColumn(line)) {
                        chineseOnly += fragment.copy(content = normalizeChineseColumnText(line))
                    } else {
                        parseDirectLine(fragment)?.let(directCandidates::add)
                    }
                }

                hasEnglish(line) && looksLikeTerm(line) -> englishOnly += fragment
                hasChinese(line) -> chineseOnly += fragment
            }
        }

        val paired = pairSeparatedLists(englishOnly, chineseOnly)

        return (directCandidates + paired)
            .filter { it.term.isNotBlank() }
            .distinctBy { "${normalizeTerm(it.term)}|${it.translation}" }
            .sortedByDescending { it.parseConfidence }
    }

    private fun parseDirectLine(fragment: LineFragment): ParsedVocabularyCandidate? {
        val line = fragment.content
        val englishSegments = englishChunkRegex.findAll(line)
            .map { normalizeEnglishChunk(it.value) }
            .filter { hasEnglish(it) }
            .toList()
        val chineseSegments = chineseChunkRegex.findAll(line)
            .map { normalizeChineseChunk(it.value) }
            .filter { hasChinese(it) }
            .toList()

        val englishPart = chooseEnglishSegment(englishSegments)
        val chinesePart = chooseChineseSegment(chineseSegments)
        if (englishPart.isBlank() || chinesePart.isBlank()) return null

        val partOfSpeech = partOfSpeechRegex.find(englishPart)?.value?.lowercase(Locale.US).orEmpty()
        val term = normalizeTermText(englishPart)
        if (term.isBlank()) return null

        return ParsedVocabularyCandidate(
            term = term,
            translation = chinesePart,
            partOfSpeech = partOfSpeech,
            grammarHint = grammarHint(partOfSpeech),
            exampleSentence = if (term.contains(' ') && term.length > 12) line else "",
            sourceLine = line,
            parseConfidence = if (fragment.index != null) 0.96 else 0.94
        )
    }

    private fun pairSeparatedLists(
        englishOnly: List<LineFragment>,
        chineseOnly: List<LineFragment>
    ): List<ParsedVocabularyCandidate> {
        if (englishOnly.isEmpty() || chineseOnly.isEmpty()) return emptyList()
        val usedEnglish = mutableSetOf<Int>()
        val usedChinese = mutableSetOf<Int>()
        val results = mutableListOf<ParsedVocabularyCandidate>()

        val englishByIndex = englishOnly
            .mapIndexedNotNull { idx, fragment -> fragment.index?.let { Triple(it, idx, fragment) } }
            .groupBy({ it.first }, { it.second to it.third })
        val chineseByIndex = chineseOnly
            .mapIndexedNotNull { idx, fragment -> fragment.index?.let { Triple(it, idx, fragment) } }
            .groupBy({ it.first }, { it.second to it.third })

        englishByIndex.keys.intersect(chineseByIndex.keys).sorted().forEach { index ->
            val englishMatch = englishByIndex[index]?.firstOrNull() ?: return@forEach
            val chineseMatch = chineseByIndex[index]?.firstOrNull() ?: return@forEach
            usedEnglish += englishMatch.first
            usedChinese += chineseMatch.first
            buildPairedCandidate(englishMatch.second, chineseMatch.second, 0.88)?.let(results::add)
        }

        val remainingEnglish = englishOnly.filterIndexed { idx, _ -> idx !in usedEnglish }
        val remainingChinese = chineseOnly.filterIndexed { idx, _ -> idx !in usedChinese }
        val pairedCount = minOf(remainingEnglish.size, remainingChinese.size)
        repeat(pairedCount) { index ->
            buildPairedCandidate(remainingEnglish[index], remainingChinese[index], 0.72)?.let(results::add)
        }

        return results
    }

    private fun grammarHint(partOfSpeech: String): String {
        return when (partOfSpeech.lowercase(Locale.US)) {
            "v.", "vt.", "vi." -> "动词，复习时优先回想动作或行为。"
            "n." -> "名词，优先记住它指代的对象。"
            "adj." -> "形容词，优先联想它通常修饰什么。"
            "adv.", "ad." -> "副词，优先联想它修饰动作的方式。"
            "prep." -> "介词，优先记住固定搭配。"
            "phr." -> "短语，优先整体记忆，不拆开背。"
            else -> ""
        }
    }

    private fun looksLikeTerm(line: String): Boolean {
        return line.length in 2..80 &&
            !line.contains("http", ignoreCase = true) &&
            !line.contains("www.", ignoreCase = true)
    }

    private fun looksLikeMetadata(line: String): Boolean {
        return metadataMarkers.any { marker -> line.contains(marker, ignoreCase = true) }
    }

    private fun normalizeLine(line: String): String {
        return line
            .replace('\t', ' ')
            .replace(Regex("\\s+"), " ")
            .replace("•", "")
            .replace("·", "")
            .trim()
    }

    private fun parseLineFragment(line: String): LineFragment {
        val match = numberedPrefixRegex.find(line)
        val index = match?.groupValues?.getOrNull(1)?.toIntOrNull()
        val content = line.replace(numberedPrefixRegex, "").trim()
        return LineFragment(index = index, content = content)
    }

    private fun hasChinese(line: String): Boolean = chineseRegex.containsMatchIn(line)

    private fun hasEnglish(line: String): Boolean = englishRegex.containsMatchIn(line)

    private fun normalizeTerm(term: String): String =
        term.lowercase(Locale.US).replace(Regex("[^a-z0-9 ]"), "").trim()

    private fun buildPairedCandidate(
        englishFragment: LineFragment,
        chineseFragment: LineFragment,
        confidence: Double
    ): ParsedVocabularyCandidate? {
        val englishLine = englishFragment.content
        val chineseLine = chineseFragment.content
        val partOfSpeech = partOfSpeechRegex.find(englishLine)?.value?.lowercase(Locale.US).orEmpty()
        val term = normalizeTermText(englishLine)
        if (term.isBlank()) return null

        return ParsedVocabularyCandidate(
            term = term,
            translation = normalizeChineseChunk(chineseLine),
            partOfSpeech = partOfSpeech,
            grammarHint = grammarHint(partOfSpeech),
            sourceLine = "$englishLine => $chineseLine",
            parseConfidence = confidence
        )
    }

    private fun normalizeTermText(text: String): String {
        return text
            .replace(partOfSpeechRegex, "")
            .replace(Regex("\\s+"), " ")
            .trim(' ', ',', '，', ':', '：')
    }

    private fun normalizeEnglishChunk(text: String): String {
        return text
            .replace(Regex("\\s+"), " ")
            .trim(' ', ',', '，', ':', '：')
    }

    private fun normalizeChineseChunk(text: String): String {
        return text
            .replace(Regex("\\s+"), " ")
            .trim(' ', ',', '，', ':', '：')
    }

    private fun shouldTreatAsChineseColumn(line: String): Boolean {
        val englishSegments = englishChunkRegex.findAll(line)
            .map { normalizeEnglishChunk(it.value) }
            .filter { hasEnglish(it) }
            .toList()
        if (englishSegments.isEmpty()) return false
        return englishSegments.all(::isAbbreviationLike)
    }

    private fun normalizeChineseColumnText(line: String): String {
        return line
            .replace(Regex("^[A-Z][A-Z0-9&./()\\- ]{0,20}"), "")
            .replace(Regex("\\s+"), " ")
            .trim(' ', ',', '，', ':', '：')
    }

    private fun chooseEnglishSegment(segments: List<String>): String {
        return segments.maxByOrNull { englishSegmentScore(it) }.orEmpty()
    }

    private fun chooseChineseSegment(segments: List<String>): String {
        return segments.maxByOrNull { it.length }.orEmpty()
    }

    private fun englishSegmentScore(segment: String): Int {
        val words = segment.split(Regex("\\s+")).count { it.isNotBlank() }
        val isShortAcronym = segment.length <= 6 && segment.all { !it.isLetter() || it.isUpperCase() }
        return segment.length + words * 24 + if (' ' in segment) 18 else 0 - if (isShortAcronym) 40 else 0
    }

    private fun isAbbreviationLike(segment: String): Boolean {
        val letters = segment.filter { it.isLetter() }
        return letters.isNotEmpty() && letters.all { it.isUpperCase() }
    }

    private data class LineFragment(
        val index: Int?,
        val content: String
    )
}
