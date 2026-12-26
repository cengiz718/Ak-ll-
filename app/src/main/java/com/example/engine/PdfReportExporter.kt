package com.example.engine

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfExportResult(
    val success: Boolean,
    val filePath: String? = null,
    val shareFile: File? = null,
    val message: String,
)

/**
 * Ek kütüphane gerektirmeyen yerel Android PdfDocument Veli Raporu dışa aktarıcısı.
 * Depolama izni istemez; uygulamaya özel klasöre kaydeder ve FileProvider ile paylaşır.
 */
object PdfReportExporter {
    fun exportReport(context: Context, report: ChildDevelopmentReport): PdfExportResult {
        return try {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir,
                "reports",
            ).apply { mkdirs() }

            val dateSlug = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(dir, "akilli_zeka_rapor_${report.child.id}_$dateSlug.pdf")

            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.parseColor("#0B1020")
                textSize = 20f
                isFakeBoldText = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#0284C7")
                textSize = 13f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1E293B")
                textSize = 11f
            }
            val mutedPaint = Paint().apply {
                color = Color.parseColor("#64748B")
                textSize = 9.5f
            }

            var y = 48f
            canvas.drawText("AKILLI ZEKA — Gelişim Raporu", 40f, y, titlePaint)
            y += 22f
            val dateReadable = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Tarih: $dateReadable • Çocuk: ${report.child.name} (${report.child.age} yaş)", 40f, y, subPaint)
            y += 24f

            canvas.drawText(
                "Toplam Gözlem: ${report.totalAttempts} | Doğruluk: %${report.overallAccuracyPercent} | Ort. Süre: ${report.avgResponseMs / 1000.0} sn | İpucu: %${report.hintUsagePercent}",
                40f,
                y,
                bodyPaint,
            )
            y += 22f
            canvas.drawText("Özet: ${report.summaryMessage}", 40f, y, bodyPaint)
            y += 28f

            canvas.drawText("15 Gelişim Alanı Detayı", 40f, y, subPaint)
            y += 18f
            report.domainReports.forEach { dr ->
                if (y > 760f) return@forEach
                val line = "${dr.domain.number}. ${dr.domain.title} — ${dr.status.labelTr} (${dr.totalAttempts} gözlem, %${dr.accuracyPercent})"
                canvas.drawText(line, 44f, y, bodyPaint)
                y += 16f
            }

            y += 16f
            if (y < 720f) {
                canvas.drawText("Önerilen Günlük Çalışma Programı", 40f, y, subPaint)
                y += 18f
                report.dailyPlan.forEach { block ->
                    if (y > 790f) return@forEach
                    canvas.drawText(
                        "• ${block.suggestedMinutes} dk ${block.domainTitle} (${block.suggestedDifficultyLabel}) — ${block.reason}",
                        44f,
                        y,
                        bodyPaint,
                    )
                    y += 15f
                }
            }

            canvas.drawText(
                "Not: Bu rapor yalnızca uygulama içi oyun gözlemlerine dayanır; tıbbi veya klinik tanı niteliği taşımaz.",
                40f,
                816f,
                mutedPaint,
            )

            pdf.finishPage(page)
            FileOutputStream(file).use { out ->
                pdf.writeTo(out)
            }
            pdf.close()

            PdfExportResult(
                success = true,
                filePath = file.absolutePath,
                shareFile = file,
                message = "PDF rapor kaydedildi: ${file.name}",
            )
        } catch (t: Throwable) {
            PdfExportResult(
                success = false,
                message = "PDF oluşturulamadı: ${t.message ?: "Bilinmeyen hata"}",
            )
        }
    }

    fun sharePdf(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Gelişim Raporunu Paylaş"))
        } catch (_: Throwable) {
        }
    }
}
