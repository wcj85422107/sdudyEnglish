package com.weicijia.studyenglish.importer

import com.weicijia.studyenglish.data.ReviewScheduler
import org.junit.Assert.assertEquals
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType0Font
import org.apache.pdfbox.text.PDFTextStripper
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File

class StudyEnglishPipelineTest {

    @Test
    fun existingDocxFilesProduceVocabularyCandidates() {
        val projectDir = projectRoot()
        val docxFiles = listOf(
            File(projectDir, "航海英语单词.docx"),
            File(projectDir, "航海英语听力 词汇.docx")
        )

        docxFiles.forEach { file ->
            assertTrue("缺少测试文档: ${file.name}", file.exists())
            val text = DocumentTextExtractor.extractText("docx", file.readBytes())
            val candidates = VocabularyParser.parse(text)
            assertTrue("${file.name} 未识别出足够词条", candidates.size >= 20)
        }
    }

    @Test
    fun maritimeSamplesKeepKnownVocabulary() {
        val projectDir = projectRoot()
        val first = VocabularyParser.parse(
            DocumentTextExtractor.extractText("docx", File(projectDir, "航海英语单词.docx").readBytes())
        )
        val second = VocabularyParser.parse(
            DocumentTextExtractor.extractText("docx", File(projectDir, "航海英语听力 词汇.docx").readBytes())
        )

        assertTrue(first.any { it.term.contains("admiralty", ignoreCase = true) })
        assertTrue(second.any { it.term.contains("a la carte menu", ignoreCase = true) })
        assertTrue(second.any { it.translation.contains("点菜菜单") })
    }

    @Test
    fun syntheticPdfProducesIndependentGenericCourseCandidates() {
        val text = createPdfAndExtractText(
            """
            1, harbor master 港口管理员
            2, docked 停靠的
            3, emergency drill 紧急演练
            """.trimIndent()
        )

        val candidates = VocabularyParser.parse(text)
        assertTrue(candidates.size >= 3)
        assertTrue(candidates.any { it.term.contains("harbor master", ignoreCase = true) })
        assertTrue(candidates.any { it.translation.contains("紧急演练") })
    }

    @Test
    fun parserHandlesChineseBeforeEnglishOnSameLine() {
        val text = """
            NM 海员通告 Notices to mariners
            SMCP 标准海事通信语言（系统） Standard marine communication phrases
        """.trimIndent()

        val candidates = VocabularyParser.parse(text)

        assertTrue(candidates.any {
            it.term.contains("notices to mariners", ignoreCase = true) &&
                it.translation.contains("海员通告")
        })
        assertTrue(candidates.any {
            it.term.contains("standard marine communication phrases", ignoreCase = true) &&
                it.translation.contains("标准海事通信语言")
        })
    }

    @Test
    fun parserIgnoresHeaderAndUsageNoise() {
        val text = """
            渤大MASTER-英语小灶《航海英语》词汇与题库 made by 313打印店
            使用方法: learn it by heart
            1, admiralty
            1, 海军部
        """.trimIndent()

        val candidates = VocabularyParser.parse(text)

        assertTrue(candidates.any {
            it.term.equals("admiralty", ignoreCase = true) && it.translation == "海军部"
        })
        assertTrue(candidates.none { it.term.equals("made by", ignoreCase = true) })
        assertTrue(candidates.none { it.term.equals("learn it by heart", ignoreCase = true) })
    }

    @Test
    fun parserTreatsAcronymChineseColumnAsTranslationSide() {
        val text = """
            NM海员通告
            ANM海军部海员通告
            SMCP标准海事通信语言（系统）
            Notices to mariners
            Admiralty notices to mariners
            Standard marine communication phrases
        """.trimIndent()

        val candidates = VocabularyParser.parse(text)

        assertEquals("海员通告", candidates.first { it.term.equals("Notices to mariners", ignoreCase = true) }.translation)
        assertEquals("海军部海员通告", candidates.first { it.term.equals("Admiralty notices to mariners", ignoreCase = true) }.translation)
        assertEquals("标准海事通信语言（系统）", candidates.first {
            it.term.equals("Standard marine communication phrases", ignoreCase = true)
        }.translation)
        assertTrue(candidates.none { it.term.equals("NM", ignoreCase = true) })
        assertTrue(candidates.none { it.term.equals("ANM", ignoreCase = true) })
    }

    @Test
    fun parserPairsBilingualColumnsByIndexBeforeOrder() {
        val text = """
            13, hydrographic
            14, legend
            15, manual
            13, 水文的
            14, 图例
            15, 手册
        """.trimIndent()

        val candidates = VocabularyParser.parse(text)

        assertEquals("水文的", candidates.first { it.term.equals("hydrographic", ignoreCase = true) }.translation)
        assertEquals("图例", candidates.first { it.term.equals("legend", ignoreCase = true) }.translation)
        assertEquals("手册", candidates.first { it.term.equals("manual", ignoreCase = true) }.translation)
    }

    @Test
    fun forgottenCardsComeBackSoonerThanRememberedCards() {
        val now = 1_000_000L
        val rememberedDue = ReviewScheduler.dueAfterRemember(now, rememberCount = 1)
        val forgottenDue = ReviewScheduler.dueAfterForget(now)

        assertTrue(forgottenDue < rememberedDue)
        assertTrue(ReviewScheduler.dueAfterLearning(now) > now)
    }

    private fun createPdfAndExtractText(content: String): String {
        val bytes = ByteArrayOutputStream().use { output ->
            PDDocument().use { document ->
                val page = PDPage(PDRectangle.A4)
                document.addPage(page)
                val fontFile = File("/System/Library/Fonts/Supplemental/Arial Unicode.ttf")
                require(fontFile.exists()) { "缺少可生成中文 PDF 的系统字体" }
                val font = PDType0Font.load(document, fontFile)
                PDPageContentStream(document, page).use { stream ->
                    stream.beginText()
                    stream.setFont(font, 12f)
                    stream.setLeading(16f)
                    stream.newLineAtOffset(56f, 760f)
                    content.lines().forEach { line ->
                        stream.showText(line)
                        stream.newLine()
                    }
                    stream.endText()
                }
                document.save(output)
            }
            output.toByteArray()
        }

        PDDocument.load(bytes).use { document ->
            return PDFTextStripper().getText(document)
        }
    }

    private fun projectRoot(): File {
        val current = File(requireNotNull(System.getProperty("user.dir")))
        return if (current.name == "app") requireNotNull(current.parentFile) else current
    }
}
