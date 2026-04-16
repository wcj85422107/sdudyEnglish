package com.weicijia.studyenglish.export

import com.weicijia.studyenglish.data.CourseEntity
import com.weicijia.studyenglish.data.VocabItemEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DeepSeekExportFormatter {
    fun buildImportPrompt(
        documentName: String,
        rawText: String
    ): String {
        val safeRawText = rawText.ifBlank { error("原始文档内容为空，无法交给 DeepSeek 解析。") }
        return """
            请把下面文档中的英语词汇整理成干净词条，并只输出 json 对象，不要解释。

            输出格式：
            {
              "items": [
                {
                  "term": "英文词条",
                  "translation": "文档里的主要中文释义",
                  "alternativeTranslation": "其他常见释义，没有就留空",
                  "partOfSpeech": "词性，没有就留空，优先用 n./v./adj./adv./phr.",
                  "ipa": "音标，没有就留空",
                  "exampleSentence": "一个简短英文例句，没有就留空",
                  "note": "缩写展开、搭配提醒或必要说明，没有就留空"
                }
              ]
            }

            处理规则：
            1. 直接根据 RAW_DOCUMENT 整理，不要参考任何本地预解析词条。
            2. 以真正的英文词条或英文全称作为 term，不要把 NM、ANM、SMCP 这类缩写单独当成英文词条，除非文档明确它本身就是学习目标。
            3. 如果左边是“缩写+中文”、右边是英文全称，要把英文全称作为 term，把中文作为 translation。
            4. 忽略页眉页脚、使用说明、打印店、水印、Lesson 标题、页码、序号噪音。
            5. 如果同一行或相邻行能明显配对，就合并成一个词条。
            6. 如果是短语或固定搭配，term 保留完整短语。
            7. translation 优先保留文档里已有的中文译文；如果还能补充其他常见中文义项，就写到 alternativeTranslation。
            8. 尽量补一个简短例句到 exampleSentence。
            9. 不要编造没有根据的中文或音标；没有就留空。

            DOCUMENT
            name: $documentName

            RAW_DOCUMENT
            ```text
            $safeRawText
            ```
        """.trimIndent()
    }

    fun buildDraftPrompt(
        course: CourseEntity,
        rawText: String,
        draftItems: List<VocabItemEntity>
    ): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val candidateLines = draftItems.joinToString(separator = "\n") { item ->
            buildString {
                append("- term=").append(item.term.ifBlank { "<empty>" })
                append(" | translation=").append(item.translation.ifBlank { "<empty>" })
                append(" | partOfSpeech=").append(item.partOfSpeech.ifBlank { "<empty>" })
                append(" | confidence=").append("%.2f".format(Locale.US, item.parseConfidence))
                append(" | sourceLine=").append(item.sourceLine.ifBlank { "<empty>" })
            }
        }

        val safeRawText = rawText.ifBlank { "原始抽取文本不可用，请主要参考 CURRENT_CANDIDATES 和 sourceLine。" }

        return """
            请帮我把下面这份英语词表整理成干净词条，并只输出 json 对象，不要解释。

            输出格式：
            {
              "items": [
                {
                  "term": "英文词条",
                  "translation": "当前文档里的主要中文释义",
                  "alternativeTranslation": "其他常见释义，没有就留空",
                  "partOfSpeech": "词性，没有就留空，优先用 n./v./adj./adv./phr.",
                  "ipa": "音标，没有就留空",
                  "exampleSentence": "一个简短英文例句，没有就留空",
                  "note": "缩写展开、搭配提醒或必要说明，没有就留空"
                }
              ]
            }

            处理规则：
            1. 以真正的英文词条作为 term，不要把 NM、ANM、SMCP 这类缩写单独当成英文词条。
            2. 如果左边是“缩写+中文”、右边是英文全称，要把英文全称作为 term，把中文作为 translation。
            3. 忽略页眉页脚、使用说明、打印店、水印、Lesson 标题、序号噪音。
            4. 如果同一行或相邻行能明显配对，就合并成一个词条。
            5. 如果是短语或固定搭配，term 保留完整短语。
            6. translation 优先保留文档里已有的中文译文；如果还能补充其他常见中文义项，就写到 alternativeTranslation。
            7. 尽量补一个简短例句到 exampleSentence。
            8. 不要编造没有根据的中文或音标；没有就留空。

            DOCUMENT
            name: ${course.sourceName}
            title: ${course.title}
            exported_at: $timestamp

            CURRENT_CANDIDATES
            $candidateLines

            RAW_EXTRACTED_TEXT
            ```text
            $safeRawText
            ```
        """.trimIndent()
    }
}
