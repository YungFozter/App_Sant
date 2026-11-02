package com.example.detalle_sant.util

import android.content.Context
import android.content.ClipData
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.detalle_sant.data.Detail
import com.example.detalle_sant.data.InvoiceItem
import com.example.detalle_sant.data.SignatureRepository
import com.example.detalle_sant.data.SignatureRole
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale
import kotlin.math.max

class PdfGenerator(private val context: Context) {

    private val blackColor = Color.BLACK
    private val whiteColor = Color.WHITE
    private val creamColor = Color.rgb(255, 250, 205)
    private val orangeColor = Color.rgb(255, 183, 77)
    private val greenColor = Color.rgb(124, 179, 66)

    // Dimensiones Carta (US Letter: 8.5 x 11 pulgadas -> 612 x 792 puntos a 72 dpi)
    private val pageWidth = 612
    private val pageHeight = 792
    private val margin = 40f
    private val footerHeight = 60f
    private val signatureSectionHeight = 130f // Altura estimada del bloque completo de firmas
    private val totalSectionHeight = 45f
    
    private val signatureRepository = SignatureRepository.getInstance(context)

    // Variables de estado para la generación actual
    private var pdfDocument: PdfDocument? = null
    private var currentPage: PdfDocument.Page? = null
    private var canvas: Canvas? = null
    private var currentY = 0f
    private var pageNumber = 0

    fun generatePdf(detail: Detail, customTitle: String, customFileName: String) {
        pdfDocument = PdfDocument()
        pageNumber = 0
        
        val textPaint = Paint().apply { color = blackColor; textSize = 9f; typeface = Typeface.DEFAULT }
        val headerTextPaint = Paint().apply { color = blackColor; textSize = 8f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        val titlePaint = Paint().apply { color = blackColor; textSize = 22f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val subtitlePaint = Paint().apply { color = blackColor; textSize = 14f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val labelPaint = Paint().apply { color = blackColor; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
        val strokePaint = Paint().apply { color = Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 0.5f }

        val colWidths = calculateDynamicColumnWidths(detail, textPaint, headerTextPaint)

        // Iniciar Primera Página
        startNewPage()
        
        // --- ENCABEZADO Y DATOS (Solo primera página) ---
        currentY = drawHeader(canvas!!, customTitle, currentY, titlePaint)
        currentY = drawServiceInfo(canvas!!, detail, currentY, subtitlePaint, labelPaint, textPaint, strokePaint)
        currentY = drawContactInfo(canvas!!, detail, currentY, textPaint, strokePaint)
        
        currentY = drawSectionHeader(canvas!!, "DETALLES DE REPARACIÓN", currentY) + 15f
        currentY = drawTableHeader(canvas!!, colWidths, currentY, headerTextPaint, strokePaint)

        // --- TABLA DE ITEMS ---
        for (item in detail.items) {
            val rowHeight = calculateRowHeight(item, colWidths, textPaint)
            
            // Si la fila no cabe, saltar de página
            if (currentY + rowHeight + footerHeight > pageHeight - margin) {
                finishCurrentPage()
                startNewPage()
                currentY = drawTableHeader(canvas!!, colWidths, currentY, headerTextPaint, strokePaint)
            }
            
            drawItemRow(canvas!!, item, colWidths, currentY, rowHeight, textPaint, strokePaint)
            currentY += rowHeight
        }

        // --- SECCIÓN TOTAL ---
        // Comprobar si cabe la sección de total
        if (currentY + totalSectionHeight + footerHeight > pageHeight - margin) {
            finishCurrentPage()
            startNewPage()
        }
        drawTotal(canvas!!, detail, currentY, labelPaint, subtitlePaint, strokePaint)
        currentY += totalSectionHeight

        // --- SECCIÓN NOTA ---
        if (detail.noteEnabled && detail.noteComment.isNotBlank()) {
            currentY = drawNoteSectionPaged(detail.noteComment, currentY, textPaint, strokePaint)
        }

        // --- SECCIÓN FIRMAS ---
        if (detail.signaturesEnabled && (detail.senderSignatureId != null || detail.customerSignatureId != null)) {
            // Si el bloque de firmas no cabe entero, saltar de página para no cortarlo
            if (currentY + signatureSectionHeight + footerHeight > pageHeight - margin) {
                finishCurrentPage()
                startNewPage()
            }
            currentY = drawSignatureSection(canvas!!, detail, currentY + 12f, labelPaint, strokePaint)
        }

        // Finalizar y Guardar
        finishCurrentPage()
        savePdf(pdfDocument!!, customFileName)
    }

    private fun startNewPage() {
        pageNumber++
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        currentPage = pdfDocument?.startPage(pageInfo)
        canvas = currentPage?.canvas
        currentY = margin
    }

    private fun finishCurrentPage() {
        currentPage?.let {
            drawFooter(canvas!!)
            pdfDocument?.finishPage(it)
        }
    }

    private fun drawHeader(canvas: Canvas, title: String, y: Float, paint: Paint): Float {
        val textWidth = paint.measureText(title)
        val x = (pageWidth - textWidth) / 2f
        canvas.drawText(title, x, y + 20, paint)
        canvas.drawLine(margin, y + 35, pageWidth - margin, y + 35, Paint().apply { color = blackColor; strokeWidth = 1.5f })
        return y + 60f
    }

    private fun drawServiceInfo(canvas: Canvas, detail: Detail, y: Float, subPaint: Paint, labelPaint: Paint, textPaint: Paint, strokePaint: Paint): Float {
        canvas.drawText("Datos del Servicio", margin, y, subPaint)
        val dateY1 = y + 25f
        val dateValueX = margin + 140f
        canvas.drawText("FECHA DE RECEPCION:", margin, dateY1, labelPaint)
        canvas.drawText(detail.receptionDate, dateValueX + 5, dateY1, textPaint)
        canvas.drawLine(dateValueX, dateY1 + 2, pageWidth - margin, dateY1 + 2, strokePaint)
        
        val dateY2 = dateY1 + 25f
        canvas.drawText("FECHA DE ENTREGA:", margin, dateY2, labelPaint)
        canvas.drawText(detail.deliveryDate, dateValueX + 5, dateY2, textPaint)
        canvas.drawLine(dateValueX, dateY2 + 2, pageWidth - margin, dateY2 + 2, strokePaint)
        return dateY2 + 30f
    }

    private fun drawContactInfo(canvas: Canvas, detail: Detail, y: Float, textPaint: Paint, strokePaint: Paint): Float {
        var localY = drawSectionHeader(canvas, "INFORMACIÓN DE CONTACTO", y) + 35f
        val boxWidth = 80f
        val boxHeight = 20f
        val lineStartX = margin + boxWidth + 10f

        // Cliente
        drawLabelBox(canvas, "CLIENTE", margin, localY, boxWidth, boxHeight)
        canvas.drawText(detail.client, lineStartX + 5, localY + 14, textPaint)
        canvas.drawLine(lineStartX, localY + 16, pageWidth - margin, localY + 16, strokePaint)
        
        localY += 30f
        // NIT
        drawLabelBox(canvas, "NIT", margin, localY, boxWidth, boxHeight)
        canvas.drawText(detail.clientNit, lineStartX + 5, localY + 14, textPaint)
        canvas.drawLine(lineStartX, localY + 16, margin + 250f, localY + 16, strokePaint)
        
        localY += 30f
        // Telefono
        drawLabelBox(canvas, "TELEFONO", margin, localY, boxWidth, boxHeight)
        canvas.drawText(detail.clientPhone, lineStartX + 5, localY + 14, textPaint)
        canvas.drawLine(lineStartX, localY + 16, pageWidth - margin, localY + 16, strokePaint)
        
        return localY + 30f
    }

    private fun drawTableHeader(canvas: Canvas, widths: FloatArray, y: Float, paint: Paint, stroke: Paint): Float {
        val headers = arrayOf("EQUIPO ELECTRÓNICO", "MARCA", "MODELO", "FALLA", "REPARACIÓN")
        val colors = intArrayOf(creamColor, creamColor, creamColor, orangeColor, greenColor)
        var currentX = margin
        for (i in headers.indices) {
            val rect = RectF(currentX, y, currentX + widths[i], y + 30f)
            canvas.drawRect(rect, Paint().apply { color = colors[i]; style = Paint.Style.FILL })
            canvas.drawRect(rect, stroke)
            val p = Paint(paint).apply { color = if (i >= 3) whiteColor else blackColor }
            centerTextInRect(canvas, headers[i], rect, p)
            currentX += widths[i]
        }
        return y + 30f
    }

    private fun drawItemRow(canvas: Canvas, item: InvoiceItem, widths: FloatArray, y: Float, h: Float, paint: Paint, stroke: Paint) {
        var currentX = margin
        val data = arrayOf(item.equipment, item.brand, item.model, item.fault, item.repair)
        for (i in data.indices) {
            val cellRect = RectF(currentX, y, currentX + widths[i], y + h)
            canvas.drawRect(cellRect, stroke)
            drawCenteredMultilineText(canvas, data[i], cellRect, paint)
            currentX += widths[i]
        }
    }

    private fun drawTotal(canvas: Canvas, detail: Detail, y: Float, labelPaint: Paint, subPaint: Paint, stroke: Paint) {
        val totalY = y + 20f
        val totalLabelWidth = 100f
        val totalLineStartX = margin + totalLabelWidth + 10f
        canvas.drawRect(margin, totalY, margin + totalLabelWidth, totalY + 25f, Paint().apply { color = orangeColor })
        centerTextInRect(canvas, "TOTAL", RectF(margin, totalY, margin + totalLabelWidth, totalY + 25f), labelPaint)
        
        val totalAmount = detail.items.sumOf { it.totalAmount.toDoubleOrNull() ?: 0.0 }
        canvas.drawText("Bs $totalAmount", totalLineStartX + 5, totalY + 17, subPaint)
        canvas.drawLine(totalLineStartX, totalY + 20, pageWidth - margin, totalY + 20, stroke)
    }

    private fun drawNoteSectionPaged(note: String, y: Float, textPaint: Paint, stroke: Paint): Float {
        var localY = y + 10f
        
        // Comprobar si cabe al menos el encabezado de Nota
        if (localY + 40f + footerHeight > pageHeight - margin) {
            finishCurrentPage()
            startNewPage()
            localY = margin
        }
        
        val headerBottom = drawOutlineSectionHeader(canvas!!, "NOTA / COMENTARIOS", localY, stroke)
        localY = headerBottom + 8f
        
        val horizontalPadding = 14f
        val textX = margin + horizontalPadding
        val notePaint = Paint(textPaint).apply {
            textSize = 9.5f
            typeface = Typeface.DEFAULT
            color = blackColor
        }
        val lineHeight = notePaint.textSize + 4.5f
        val maxWidth = pageWidth - (2 * margin) - (2 * horizontalPadding)
        val formattedNote = PdfNoteFormatter.normalizeNote(note)
        val lines = splitText(formattedNote, notePaint, maxWidth)
        
        var currentBoxStartY = localY
        var textY = currentBoxStartY + 14f + notePaint.textSize

        for (line in lines) {
            // Si la línea no cabe, cerrar página y continuar en nueva
            if (textY + lineHeight + footerHeight > pageHeight - margin) {
                val currentBoxRect = RectF(
                    margin, 
                    currentBoxStartY, 
                    pageWidth - margin, 
                    maxOf(textY - notePaint.textSize + 6f, currentBoxStartY + 30f)
                )
                canvas?.drawRoundRect(currentBoxRect, 6f, 6f, stroke)
                
                finishCurrentPage()
                startNewPage()
                currentBoxStartY = margin
                textY = currentBoxStartY + 14f + notePaint.textSize
            }
            if (line.isNotEmpty()) {
                canvas?.drawText(line, textX, textY, notePaint)
            }
            textY += lineHeight
        }
        
        // Dibujar el borde final de la caja de nota con esquina redondeada y padding adecuado
        val finalBoxBottom = maxOf(textY + 6f, currentBoxStartY + 45f)
        val finalBoxRect = RectF(margin, currentBoxStartY, pageWidth - margin, finalBoxBottom)
        canvas?.drawRoundRect(finalBoxRect, 6f, 6f, stroke)
        
        return finalBoxBottom + 12f
    }

    private fun drawSignatureSection(canvas: Canvas, detail: Detail, y: Float, labelPaint: Paint, stroke: Paint): Float {
        val sectionY = y + 10f
        val startX = margin
        val availableWidth = pageWidth - (margin * 2)
        val gap = 20f
        val boxWidth = (availableWidth - gap) / 2f
        val boxHeight = 90f
        val titlePaint = Paint().apply {
            color = blackColor
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        canvas.drawText("FIRMAS", startX, sectionY, titlePaint)

        val sender = detail.senderSignatureId?.let { signatureRepository.getSignatureById(it) }
        val customer = detail.customerSignatureId?.let { signatureRepository.getSignatureById(it) }

        drawSignatureBox(
            canvas = canvas,
            title = SignatureRole.REMITENTE.displayName,
            signature = sender,
            x = startX,
            y = sectionY + 15f,
            width = boxWidth,
            height = boxHeight,
            labelPaint = labelPaint,
            stroke = stroke
        )
        drawSignatureBox(
            canvas = canvas,
            title = SignatureRole.CLIENTE_DESTINATARIO.displayName,
            signature = customer,
            x = startX + boxWidth + gap,
            y = sectionY + 15f,
            width = boxWidth,
            height = boxHeight,
            labelPaint = labelPaint,
            stroke = stroke
        )

        return sectionY + 115f
    }

    private fun drawSignatureBox(
        canvas: Canvas,
        title: String,
        signature: com.example.detalle_sant.data.SavedSignature?,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        labelPaint: Paint,
        stroke: Paint
    ) {
        val titlePaint = Paint(labelPaint).apply {
            textSize = 9f
        }
        canvas.drawText(title, x, y, titlePaint)
        val rectTop = y + 8f
        val rect = RectF(x, rectTop, x + width, rectTop + height)
        canvas.drawRect(rect, stroke)

        if (signature != null) {
            val file = signatureRepository.getSignatureFile(signature)
            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                if (bitmap != null) {
                    val maxWidth = width - 20f
                    val maxHeight = height - 20f
                    val scale = minOf(maxWidth / bitmap.width, maxHeight / bitmap.height)
                    val drawWidth = bitmap.width * scale
                    val drawHeight = bitmap.height * scale
                    val left = rect.centerX() - (drawWidth / 2f)
                    val top = rect.centerY() - (drawHeight / 2f)
                    val dst = RectF(left, top, left + drawWidth, top + drawHeight)
                    canvas.drawBitmap(bitmap, null, dst, null)
                    bitmap.recycle()
                    return
                }
            }
        }
    }

    private fun drawFooter(canvas: Canvas) {
        val y = pageHeight - margin - 15f
        val footerPaint = Paint().apply { color = Color.GRAY; textSize = 8f; textAlign = Paint.Align.CENTER }
        canvas.drawText("Barrio: El Trompillo. Calle: José Mercado Aguado #156 - Cel. 6900173", pageWidth / 2f, y, footerPaint)
        canvas.drawText("Email: ieeimendoza@gmail.com - Santa Cruz, Bolivia", pageWidth / 2f, y + 12f, footerPaint)
        
        // Indicador de página
        val pageNumberPaint = Paint().apply { color = Color.BLACK; textSize = 8f; textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC) }
        canvas.drawText("Página $pageNumber", pageWidth - margin, pageHeight - margin, pageNumberPaint)
    }

    private fun drawSectionHeader(canvas: Canvas, title: String, y: Float): Float {
        val rect = RectF(margin, y, pageWidth - margin, y + 25f)
        canvas.drawRoundRect(rect, 8f, 8f, Paint().apply { color = Color.BLACK })
        val p = Paint().apply { color = Color.WHITE; textSize = 10f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        canvas.drawText(title, pageWidth / 2f, y + 17f, p)
        return y + 25f
    }

    private fun drawOutlineSectionHeader(canvas: Canvas, title: String, y: Float, stroke: Paint): Float {
        val rect = RectF(margin, y, pageWidth - margin, y + 25f)
        canvas.drawRoundRect(rect, 8f, 8f, stroke)
        val p = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, pageWidth / 2f, y + 17f, p)
        return y + 25f
    }

    private fun drawLabelBox(canvas: Canvas, text: String, x: Float, y: Float, w: Float, h: Float) {
        canvas.drawRect(x, y, x + w, y + h, Paint().apply { color = Color.BLACK })
        val p = Paint().apply { color = Color.WHITE; textSize = 9f; typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD); textAlign = Paint.Align.CENTER }
        centerTextInRect(canvas, text, RectF(x, y, x + w, y + h), p)
    }

    private fun centerTextInRect(canvas: Canvas, text: String, rect: RectF, paint: Paint) {
        val fontMetrics = paint.fontMetrics
        val y = rect.centerY() + ((fontMetrics.descent - fontMetrics.ascent) / 2) - fontMetrics.descent
        canvas.drawText(text, rect.centerX(), y, paint)
    }

    private fun drawCenteredMultilineText(canvas: Canvas, text: String, rect: RectF, paint: Paint) {
        val padding = 6f
        val maxWidth = rect.width() - (padding * 2)
        val lines = splitText(text, paint, maxWidth)
        val lineHeight = paint.textSize + 3
        val totalHeight = lines.size * lineHeight
        var startY = rect.centerY() - (totalHeight / 2) + paint.textSize
        
        val p = Paint(paint).apply { textAlign = Paint.Align.CENTER }
        for (line in lines) {
            canvas.drawText(line, rect.centerX(), startY, p)
            startY += lineHeight
        }
    }

    private fun calculateDynamicColumnWidths(detail: Detail, paint: Paint, headerPaint: Paint): FloatArray {
        val headers = arrayOf("EQUIPO ELECTRÓNICO", "MARCA", "MODELO", "FALLA", "REPARACIÓN")
        val widths = FloatArray(headers.size)
        for (i in headers.indices) widths[i] = headerPaint.measureText(headers[i]) + 25f
        for (item in detail.items) {
            val data = arrayOf(item.equipment, item.brand, item.model, item.fault, item.repair)
            for (i in data.indices) {
                val textWidth = paint.measureText(data[i]) + 15f
                val maxLimit = if (i < 3) 150f else 200f 
                if (textWidth > widths[i]) widths[i] = Math.min(textWidth, maxLimit)
            }
        }
        val scaleFactor = (pageWidth - 2 * margin) / widths.sum()
        for (i in widths.indices) widths[i] *= scaleFactor
        return widths
    }

    private fun calculateRowHeight(item: InvoiceItem, colWidths: FloatArray, paint: Paint): Float {
        var maxLines = 1
        val data = arrayOf(item.equipment, item.brand, item.model, item.fault, item.repair)
        for (i in data.indices) {
            val lines = splitText(data[i], paint, colWidths[i] - 12f).size
            if (lines > maxLines) maxLines = lines
        }
        return (maxLines * (paint.textSize + 3)) + 15f
    }

    private fun splitText(text: String, paint: Paint, maxWidth: Float): List<String> {
        if (text.isBlank()) return listOf("")
        val paragraphs = text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
        val allLines = mutableListOf<String>()
        for (paragraph in paragraphs) {
            val trimmedParagraph = paragraph.trimEnd()
            if (trimmedParagraph.isEmpty()) {
                allLines.add("")
                continue
            }
            val words = trimmedParagraph.split(Regex("\\s+"))
            var currentLine = ""
            for (word in words) {
                if (word.isEmpty()) continue
                val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(testLine) <= maxWidth) {
                    currentLine = testLine
                } else {
                    if (currentLine.isNotEmpty()) allLines.add(currentLine)
                    currentLine = word
                    while (paint.measureText(currentLine) > maxWidth) {
                        var sub = currentLine
                        while (sub.isNotEmpty() && paint.measureText(sub) > maxWidth) {
                            sub = sub.dropLast(1)
                        }
                        if (sub.isNotEmpty()) {
                            allLines.add(sub)
                            currentLine = currentLine.substring(sub.length)
                        } else {
                            allLines.add(currentLine.take(1))
                            currentLine = currentLine.drop(1)
                        }
                    }
                }
            }
            if (currentLine.isNotEmpty()) allLines.add(currentLine)
        }
        return allLines
    }

    private fun savePdf(pdfDocument: PdfDocument, customFileName: String) {
        val finalFileName = if (customFileName.lowercase().endsWith(".pdf")) customFileName else "$customFileName.pdf"
        val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), finalFileName)
        try {
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            Toast.makeText(context, "PDF Generado: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            sharePdf(file)
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        } finally {
            pdfDocument.close()
        }
    }

    private fun sharePdf(file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newRawUri("PDF", uri)
        }

        val chooser = Intent.createChooser(shareIntent, "Compartir PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(chooser)
        } catch (e: android.content.ActivityNotFoundException) {
            Toast.makeText(context, "No hay apps disponibles para compartir el PDF", Toast.LENGTH_SHORT).show()
        }
    }
}
