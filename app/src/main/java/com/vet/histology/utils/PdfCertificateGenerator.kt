package com.vet.histology.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.itextpdf.io.image.ImageDataFactory
import com.itextpdf.kernel.colors.ColorConstants
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Canvas
import com.itextpdf.layout.element.Image
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PdfCertificateGenerator(private val context: Context) {

    companion object {
        private const val QR_SIZE_PX = 200
        private const val QR_SIZE_PT = 60f
        private const val QR_POS_X = 30f
        private const val QR_POS_Y = 30f
    }

    suspend fun generateCertificate(
        userName: String,
        sectionName: String,
        score: Int,
        total: Int,
        fileName: String = "Certificate_${userName.replace(" ", "_")}.pdf"
    ): File = withContext(Dispatchers.IO) {
        val outputFile = File(context.getExternalFilesDir(null), fileName)

        try {
            Log.d("CertificateDebug", "userName='$userName', sectionName='$sectionName'")

            val templateStream = context.assets.open("certificate_template.pdf")
            val reader = PdfReader(templateStream)
            val writer = PdfWriter(outputFile)
            val pdfDoc = PdfDocument(reader, writer)

            val page = pdfDoc.getPage(1)
            val pageSize = page.pageSize
            val pageWidth = pageSize.width
            val pageHeight = pageSize.height

            Log.d("PDFGenerator", "Размер страницы: ${pageWidth}x$pageHeight")

            // Загружаем шрифт
            val fontBytes = try {
                context.assets.open("fonts/arial.ttf").use { it.readBytes() }
            } catch (_: Exception) {
                null
            }
            val font = if (fontBytes != null) {
                PdfFontFactory.createFont(fontBytes, "Identity-H")
            } else {
                Log.w("PDFGenerator", "Шрифт arial.ttf не найден, используем Times-Roman с Identity-H")
                PdfFontFactory.createFont("Times-Roman", "Identity-H")
            }
            val fontBold = if (fontBytes != null) {
                PdfFontFactory.createFont(fontBytes, "Identity-H")
            } else {
                PdfFontFactory.createFont("Times-Bold", "Identity-H")
            }

            val canvas = Canvas(page, pageSize)

            // ===== 1. ВОДЯНОЙ ЗНАК =====
            val watermark = Paragraph("ОРИГИНАЛ")
                .setFont(fontBold)
                .setFontSize(60f)
                .setFontColor(ColorConstants.LIGHT_GRAY)
                .setOpacity(0.25f)
                .setRotationAngle(Math.PI / 4)
                .setTextAlignment(TextAlignment.CENTER)
            canvas.showTextAligned(watermark, pageWidth / 2, pageHeight / 2, TextAlignment.CENTER)

            // ===== 2. QR-КОД =====
            val serialNumber = UUID.randomUUID().toString().take(8).uppercase()
            val qrData = """
                Сертификат HistoMentor
                Серийный номер: $serialNumber
                ФИО: $userName
                Раздел: $sectionName
                Результат: $score из $total (${if (total > 0) (score * 100 / total) else 0}%)
                Дата: ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())}
            """.trimIndent()

            val qrBitmap = generateQRCode(qrData)
            val qrImageBytes = bitmapToPngBytes(qrBitmap)

            val imageData = ImageDataFactory.create(qrImageBytes)
            val qrImage = Image(imageData)
                .setWidth(QR_SIZE_PT)
                .setHeight(QR_SIZE_PT)
                .setFixedPosition(QR_POS_X, QR_POS_Y)
            canvas.add(qrImage)

            val serialParagraph = Paragraph("Сертификат № $serialNumber")
                .setFont(font)
                .setFontSize(8f)
                .setFontColor(ColorConstants.DARK_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
            canvas.showTextAligned(serialParagraph, QR_POS_X + QR_SIZE_PT / 2, QR_POS_Y - 10f, TextAlignment.CENTER)

            // ===== 3. ОСНОВНОЙ ТЕКСТ =====
            val nameX = 216f
            val nameY = 164f
            canvas.showTextAligned(
                Paragraph(userName)
                    .setFont(fontBold)
                    .setFontSize(20f)
                    .setTextAlignment(TextAlignment.CENTER),
                nameX, nameY, TextAlignment.CENTER
            )

            val sectionX = 216f
            val sectionY = 121f
            canvas.showTextAligned(
                Paragraph(sectionName)
                    .setFont(font)
                    .setFontSize(13f)
                    .setTextAlignment(TextAlignment.CENTER),
                sectionX, sectionY, TextAlignment.CENTER
            )

            val percent = if (total > 0) (score * 100 / total) else 0
            val resultText = "$score из $total ($percent%)"
            val resultX = 248f
            val resultY = 98f
            canvas.showTextAligned(
                Paragraph(resultText)
                    .setFont(fontBold)
                    .setFontSize(14f)
                    .setTextAlignment(TextAlignment.CENTER),
                resultX, resultY, TextAlignment.CENTER
            )

            val dateFormat = SimpleDateFormat("dd MMMM yyyy", Locale.forLanguageTag("ru"))
            val dateStr = dateFormat.format(Date())
            val dateX = 352f
            val dateY = 68f
            canvas.showTextAligned(
                Paragraph(dateStr)
                    .setFont(font)
                    .setFontSize(12f)
                    .setTextAlignment(TextAlignment.CENTER),
                dateX, dateY, TextAlignment.CENTER
            )

            canvas.close()
            pdfDoc.close()

            Log.d("PDFGenerator", "Сертификат создан: ${outputFile.absolutePath}")

        } catch (e: Exception) {
            Log.e("PDFGenerator", "Ошибка при создании сертификата", e)
            throw e
        }
        outputFile
    }

    private fun generateQRCode(data: String): Bitmap {
        val bitMatrix: BitMatrix = MultiFormatWriter().encode(data, BarcodeFormat.QR_CODE, QR_SIZE_PX, QR_SIZE_PX)
        val bitmap = createBitmap(QR_SIZE_PX, QR_SIZE_PX, Bitmap.Config.ARGB_8888)
        for (x in 0 until QR_SIZE_PX) {
            for (y in 0 until QR_SIZE_PX) {
                bitmap[x, y] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        return bitmap
    }

    private fun bitmapToPngBytes(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }
}