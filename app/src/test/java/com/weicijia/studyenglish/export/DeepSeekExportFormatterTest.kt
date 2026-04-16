package com.weicijia.studyenglish.export

import com.weicijia.studyenglish.data.CourseEntity
import com.weicijia.studyenglish.data.VocabItemEntity
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepSeekExportFormatterTest {

    @Test
    fun buildDraftPromptIncludesRawTextAndCandidates() {
        val prompt = DeepSeekExportFormatter.buildDraftPrompt(
            course = CourseEntity(
                id = 1,
                title = "航海英语单词",
                sourceName = "航海英语单词.docx",
                sourceUri = "content://example/doc/1"
            ),
            rawText = "NM海员通告\nNotices to mariners",
            draftItems = listOf(
                VocabItemEntity(
                    id = 10,
                    courseId = 1,
                    term = "NM",
                    normalizedTerm = "nm",
                    translation = "海员通告",
                    sourceLine = "NM海员通告",
                    parseConfidence = 0.94
                )
            )
        )

        assertTrue(prompt.contains("只输出 json 对象"))
        assertTrue(prompt.contains("RAW_EXTRACTED_TEXT"))
        assertTrue(prompt.contains("NM海员通告"))
        assertTrue(prompt.contains("Notices to mariners"))
        assertTrue(prompt.contains("term=NM"))
        assertTrue(prompt.contains("\"items\""))
    }
}
