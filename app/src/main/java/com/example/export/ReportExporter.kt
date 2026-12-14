package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.compose.ui.geometry.Offset
import androidx.core.content.FileProvider
import com.example.data.SignatureCodec
import com.example.data.StockItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExportedFileResult(
    val file: File,
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
    val format: String,
)

object ReportExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 32f

    fun formattedDate(): String =
        SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

    private fun fileStamp(): String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun uriForFile(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    suspend fun generateCutePdfReport(
        context: Context,
        reportTitle: String,
        items: List<StockItem>,
        defaultScannedBy: String,
        fallbackSignatureName: String,
        fallbackStrokes: List<List<Offset>>,
    ): Result<ExportedFileResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = reportTitle.trim().ifEmpty { "Cozy Stock Count" }
            val safeFilePrefix = cleanTitle.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(30)
            val fileName = "${safeFilePrefix}_${fileStamp()}.pdf"
            val outFile = File(exportsDir(context), fileName)

            val pdf = PdfDocument()
            val dateText = formattedDate()
            val totalUnits = items.sumOf { it.quantity }

            val creamBg = Paint().apply { color = 0xFFFBF8F3.toInt(); style = Paint.Style.FILL }
            val gridPaint = Paint().apply { color = 0xFFEDE4D8.toInt(); strokeWidth = 0.8f }
            val peachFill = Paint().apply { color = 0xFFFFE4CC.toInt(); style = Paint.Style.FILL }
            val pinkFill = Paint().apply { color = 0xFFFCE4EC.toInt(); style = Paint.Style.FILL }
            val mintFill = Paint().apply { color = 0xFFDDF4E8.toInt(); style = Paint.Style.FILL }
            val cardFill = Paint().apply { color = 0xFFFFFDF9.toInt(); style = Paint.Style.FILL }
            val brownStroke = Paint().apply {
                color = 0xFF5A3E36.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 2f
                isAntiAlias = true
            }
            val thinBorder = Paint().apply {
                color = 0xFFD9C7B8.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 1f
                isAntiAlias = true
            }
            val titlePaint = Paint().apply {
                color = 0xFF5A3E36.toInt()
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val headingPaint = Paint().apply {
                color = 0xFF5A3E36.toInt()
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = 0xFF5A3E36.toInt()
                textSize = 10.5f
                isAntiAlias = true
            }
            val mutedPaint = Paint().apply {
                color = 0xFF8A6D62.toInt()
                textSize = 9.5f
                isAntiAlias = true
            }
            val sigInkPaint = Paint().apply {
                color = 0xFF5A3E36.toInt()
                style = Paint.Style.STROKE
                strokeWidth = 2f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                isAntiAlias = true
            }

            fun drawGraphPaper(canvas: Canvas) {
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), creamBg)
                var x = 0f
                while (x <= PAGE_WIDTH) {
                    canvas.drawLine(x, 0f, x, PAGE_HEIGHT.toFloat(), gridPaint)
                    x += 20f
                }
                var y = 0f
                while (y <= PAGE_HEIGHT) {
                    canvas.drawLine(0f, y, PAGE_WIDTH.toFloat(), y, gridPaint)
                    y += 20f
                }
            }

            fun drawCuteMiniCat(canvas: Canvas, cx: Float, cy: Float) {
                val earPaint = Paint().apply { color = 0xFFA97C5E.toInt(); style = Paint.Style.FILL; isAntiAlias = true }
                val facePaint = Paint().apply { color = 0xFFFFFBF7.toInt(); style = Paint.Style.FILL; isAntiAlias = true }
                val blushPaint = Paint().apply { color = 0xFFF7A6B2.toInt(); style = Paint.Style.FILL; isAntiAlias = true }

                val lEar = Path().apply {
                    moveTo(cx - 14f, cy - 2f)
                    lineTo(cx - 11f, cy - 18f)
                    lineTo(cx - 2f, cy - 9f)
                    close()
                }
                val rEar = Path().apply {
                    moveTo(cx + 14f, cy - 2f)
                    lineTo(cx + 11f, cy - 18f)
                    lineTo(cx + 2f, cy - 9f)
                    close()
                }
                canvas.drawPath(lEar, facePaint)
                canvas.drawPath(rEar, earPaint)
                canvas.drawPath(lEar, brownStroke)
                canvas.drawPath(rEar, brownStroke)

                val oval = RectF(cx - 16f, cy - 10f, cx + 16f, cy + 12f)
                canvas.drawOval(oval, facePaint)
                canvas.drawOval(oval, brownStroke)
                canvas.drawCircle(cx - 6f, cy, 1.8f, bodyPaint)
                canvas.drawCircle(cx + 6f, cy, 1.8f, bodyPaint)
                canvas.drawCircle(cx - 9f, cy + 4f, 2.5f, blushPaint)
                canvas.drawCircle(cx + 9f, cy + 4f, 2.5f, blushPaint)
            }

            fun drawTableHeader(canvas: Canvas, topY: Float): Float {
                val col1X = MARGIN
                val col2X = MARGIN + 170f
                val col3X = PAGE_WIDTH - MARGIN - 80f
                val rowH = 26f
                val headerRect = RectF(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + rowH)
                canvas.drawRoundRect(headerRect, 8f, 8f, pinkFill)
                canvas.drawRoundRect(headerRect, 8f, 8f, brownStroke)
                canvas.drawText("Barcode", col1X + 10f, topY + 17f, headingPaint)
                canvas.drawText("Remarks", col2X + 10f, topY + 17f, headingPaint)
                canvas.drawText("Quantity", col3X + 10f, topY + 17f, headingPaint)
                return topY + rowH + 4f
            }

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            var canvas = page.canvas
            drawGraphPaper(canvas)

            // Header Banner
            val bannerRect = RectF(MARGIN, MARGIN + 8f, PAGE_WIDTH - MARGIN, MARGIN + 78f)
            canvas.drawRoundRect(bannerRect, 16f, 16f, peachFill)
            canvas.drawRoundRect(bannerRect, 16f, 16f, brownStroke)
            drawCuteMiniCat(canvas, MARGIN + 34f, MARGIN + 44f)
            canvas.drawText(cleanTitle, MARGIN + 66f, MARGIN + 38f, titlePaint)
            canvas.drawText(
                "Date: $dateText   |   Items: ${items.size}   |   Total Units: $totalUnits",
                MARGIN + 66f,
                MARGIN + 58f,
                mutedPaint,
            )

            var y = MARGIN + 94f
            y = drawTableHeader(canvas, y)

            val col1X = MARGIN
            val col2X = MARGIN + 170f
            val col3X = PAGE_WIDTH - MARGIN - 80f
            val rowH = 24f

            if (items.isEmpty()) {
                val emptyRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 36f)
                canvas.drawRoundRect(emptyRect, 8f, 8f, cardFill)
                canvas.drawRoundRect(emptyRect, 8f, 8f, thinBorder)
                canvas.drawText("No stock items recorded yet.", MARGIN + 14f, y + 22f, mutedPaint)
                y += 46f
            } else {
                items.forEachIndexed { index, item ->
                    if (y + rowH > PAGE_HEIGHT - 160f) {
                        pdf.finishPage(page)
                        pageNum++
                        page = pdf.startPage(
                            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                        )
                        canvas = page.canvas
                        drawGraphPaper(canvas)
                        y = MARGIN
                        y = drawTableHeader(canvas, y)
                    }

                    val rowRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH)
                    canvas.drawRoundRect(rowRect, 6f, 6f, if (index % 2 == 0) cardFill else mintFill)
                    canvas.drawRoundRect(rowRect, 6f, 6f, thinBorder)

                    val barcodeText = item.barcode.take(22)
                    val remarksText = item.exportRemarks().take(34)
                    val qtyText = item.quantity.toString()

                    canvas.drawText(barcodeText, col1X + 10f, y + 16f, bodyPaint)
                    canvas.drawText(remarksText, col2X + 10f, y + 16f, bodyPaint)
                    canvas.drawText(qtyText, col3X + 14f, y + 16f, headingPaint)
                    y += rowH + 3f
                }
            }

            // Signatures Section
            if (y + 125f > PAGE_HEIGHT - MARGIN) {
                pdf.finishPage(page)
                pageNum++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                drawGraphPaper(canvas)
                y = MARGIN
            }

            y += 10f
            val sigSectionTop = y
            val sigBoxRect = RectF(MARGIN, sigSectionTop, PAGE_WIDTH - MARGIN, sigSectionTop + 108f)
            canvas.drawRoundRect(sigBoxRect, 14f, 14f, cardFill)
            canvas.drawRoundRect(sigBoxRect, 14f, 14f, brownStroke)

            canvas.drawText("Verification & Handwritten Signature", MARGIN + 14f, sigSectionTop + 20f, headingPaint)

            val latestWithSig = items.firstOrNull { it.signatureStrokes.isNotBlank() }
            val sigStrokes: List<List<Offset>> = when {
                fallbackStrokes.isNotEmpty() -> fallbackStrokes
                latestWithSig != null -> SignatureCodec.decodeFromString(latestWithSig.signatureStrokes)
                else -> emptyList()
            }
            val signerDisplay = defaultScannedBy.ifBlank {
                latestWithSig?.scannedBy?.ifBlank { latestWithSig.signatureName }
                    ?: fallbackSignatureName.ifBlank { "Counter Staff" }
            }

            canvas.drawText("Scanned By: $signerDisplay", MARGIN + 14f, sigSectionTop + 42f, bodyPaint)
            canvas.drawText("Date: $dateText", MARGIN + 14f, sigSectionTop + 60f, mutedPaint)

            val padRect = RectF(PAGE_WIDTH - MARGIN - 220f, sigSectionTop + 26f, PAGE_WIDTH - MARGIN - 14f, sigSectionTop + 92f)
            canvas.drawRoundRect(padRect, 10f, 10f, pinkFill)
            canvas.drawRoundRect(padRect, 10f, 10f, thinBorder)

            if (sigStrokes.isNotEmpty()) {
                sigStrokes.forEach { pts ->
                    if (pts.size == 1) {
                        canvas.drawCircle(
                            padRect.left + pts[0].x * padRect.width(),
                            padRect.top + pts[0].y * padRect.height(),
                            1.5f,
                            sigInkPaint,
                        )
                    } else if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(
                                padRect.left + pts[0].x * padRect.width(),
                                padRect.top + pts[0].y * padRect.height(),
                            )
                            for (i in 1 until pts.size) {
                                lineTo(
                                    padRect.left + pts[i].x * padRect.width(),
                                    padRect.top + pts[i].y * padRect.height(),
                                )
                            }
                        }
                        canvas.drawPath(path, sigInkPaint)
                    }
                }
            } else {
                canvas.drawText("Signed: $signerDisplay", padRect.left + 12f, padRect.centerY() + 4f, mutedPaint)
            }

            pdf.finishPage(page)
            FileOutputStream(outFile).use { fos -> pdf.writeTo(fos) }
            pdf.close()

            ExportedFileResult(
                file = outFile,
                uri = uriForFile(context, outFile),
                mimeType = "application/pdf",
                fileName = fileName,
                format = "PDF",
            )
        }
    }

    /**
     * Plain, unstyled .xlsx spreadsheet containing Report Title, Date,
     * and the exact 3 columns: Barcode, Remarks (defaults to Barcode if empty), Quantity.
     */
    suspend fun generatePlainExcelReport(
        context: Context,
        reportTitle: String,
        items: List<StockItem>,
    ): Result<ExportedFileResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanTitle = reportTitle.trim().ifEmpty { "Cozy Stock Count" }
            val cleanPrefix = cleanTitle.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(30)
            val fileName = "${cleanPrefix}_${fileStamp()}.xlsx"
            val outFile = File(exportsDir(context), fileName)
            val dateText = formattedDate()

            val sheetRows = buildString {
                // Row 1: Report Title
                append("""<row r="1">""")
                append(inlineStringCell("A1", "Report Title"))
                append(inlineStringCell("B1", cleanTitle))
                append("</row>")

                // Row 2: Date
                append("""<row r="2">""")
                append(inlineStringCell("A2", "Date"))
                append(inlineStringCell("B2", dateText))
                append("</row>")

                // Row 4: Plain 3-Column Table Header
                append("""<row r="4">""")
                append(inlineStringCell("A4", "Barcode"))
                append(inlineStringCell("B4", "Remarks"))
                append(inlineStringCell("C4", "Quantity"))
                append("</row>")

                items.forEachIndexed { idx, item ->
                    val r = idx + 5
                    append("""<row r="$r">""")
                    append(inlineStringCell("A$r", item.barcode))
                    append(inlineStringCell("B$r", item.exportRemarks()))
                    append("""<c r="C$r"><v>${item.quantity}</v></c>""")
                    append("</row>")
                }
            }

            val sheetXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <cols>
                    <col min="1" max="1" width="22" customWidth="1"/>
                    <col min="2" max="2" width="32" customWidth="1"/>
                    <col min="3" max="3" width="14" customWidth="1"/>
                  </cols>
                  <sheetData>$sheetRows</sheetData>
                </worksheet>
            """.trimIndent()

            val contentTypes = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
                  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
                </Types>
            """.trimIndent()

            val rootRels = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
                </Relationships>
            """.trimIndent()

            val workbookXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <workbook xmlns="http://schemas.openxmlformats.org/package/2006/main"
                          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <sheets>
                    <sheet name="StockCount" sheetId="1" r:id="rId1"/>
                  </sheets>
                </workbook>
            """.trimIndent()

            val workbookRels = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
                </Relationships>
            """.trimIndent()

            ZipOutputStream(FileOutputStream(outFile)).use { zos ->
                writeZipEntry(zos, "[Content_Types].xml", contentTypes)
                writeZipEntry(zos, "_rels/.rels", rootRels)
                writeZipEntry(zos, "xl/workbook.xml", workbookXml)
                writeZipEntry(zos, "xl/_rels/workbook.xml.rels", workbookRels)
                writeZipEntry(zos, "xl/worksheets/sheet1.xml", sheetXml)
            }

            ExportedFileResult(
                file = outFile,
                uri = uriForFile(context, outFile),
                mimeType = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                fileName = fileName,
                format = "EXCEL",
            )
        }
    }

    private fun writeZipEntry(zos: ZipOutputStream, name: String, content: String) {
        zos.putNextEntry(ZipEntry(name))
        zos.write(content.toByteArray(Charsets.UTF_8))
        zos.closeEntry()
    }

    private fun inlineStringCell(ref: String, value: String): String {
        val escaped = value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
        return """<c r="$ref" t="inlineStr"><is><t>$escaped</t></is></c>"""
    }

    fun buildShareIntent(result: ExportedFileResult): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = result.mimeType
            putExtra(Intent.EXTRA_STREAM, result.uri)
            putExtra(Intent.EXTRA_SUBJECT, result.fileName)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun buildViewIntent(result: ExportedFileResult): Intent {
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(result.uri, result.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
