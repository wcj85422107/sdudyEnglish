package com.weicijia.studyenglish.importer

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import org.apache.poi.hwpf.HWPFDocument
import org.apache.poi.hwpf.extractor.WordExtractor
import org.apache.poi.xwpf.extractor.XWPFWordExtractor
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.ByteArrayInputStream
import java.util.Locale

object DocumentTextExtractor {
    fun importDocument(contentResolver: ContentResolver, uri: Uri): ImportedDocument {
        val displayName = queryDisplayName(contentResolver, uri)
        val extension = displayName.substringAfterLast('.', "").lowercase(Locale.US)
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("无法读取文件内容")
        val text = extractText(extension, bytes)
        return ImportedDocument(displayName = displayName, extension = extension, text = text)
    }

    fun extractText(extension: String, bytes: ByteArray): String {
        return when (extension.lowercase(Locale.US)) {
            "docx" -> extractDocx(bytes)
            "doc" -> extractDoc(bytes)
            "pdf" -> extractPdf(bytes)
            else -> error("暂不支持 .$extension 文件")
        }.trim()
    }

    private fun extractDocx(bytes: ByteArray): String {
        return ByteArrayInputStream(bytes).use { input ->
            XWPFDocument(input).use { document ->
                XWPFWordExtractor(document).use { extractor ->
                    extractor.text.orEmpty()
                }
            }
        }
    }

    private fun extractDoc(bytes: ByteArray): String {
        return ByteArrayInputStream(bytes).use { input ->
            HWPFDocument(input).use { document ->
                WordExtractor(document).use { extractor ->
                    extractor.text.orEmpty()
                }
            }
        }
    }

    private fun extractPdf(bytes: ByteArray): String {
        return ByteArrayInputStream(bytes).use { input ->
            PDDocument.load(input).use { document ->
                PDFTextStripper().getText(document)
            }
        }
    }

    private fun queryDisplayName(contentResolver: ContentResolver, uri: Uri): String {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) {
                return cursor.getString(index)
            }
        }
        return uri.lastPathSegment ?: "imported_document"
    }
}
