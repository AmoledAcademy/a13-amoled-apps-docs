package com.devianest.countit.utils

import android.content.Context
import android.content.Intent
import android.os.Environment
import androidx.core.content.FileProvider
import com.devianest.countit.model.CalculationResult
import com.devianest.countit.model.ProjectUiState
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.element.Table
import com.itextpdf.layout.element.Cell
import com.itextpdf.kernel.font.PdfFontFactory
import com.itextpdf.io.font.constants.StandardFonts
import com.itextpdf.layout.properties.TextAlignment
import com.itextpdf.layout.properties.UnitValue
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PDFExporter {

    fun exportToPDF(context: Context, result: CalculationResult, uiState: ProjectUiState) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "CountIt_Hasil_$timestamp.pdf"

        // Use app-specific external storage directory
        val documentsDir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "exports")
        if (!documentsDir.exists()) {
            documentsDir.mkdirs()
        }

        val file = File(documentsDir, fileName)

        var pdfWriter: PdfWriter? = null
        var pdfDocument: PdfDocument? = null
        var document: Document? = null

        try {
            pdfWriter = PdfWriter(FileOutputStream(file))
            pdfDocument = PdfDocument(pdfWriter)
            document = Document(pdfDocument)

            val font = PdfFontFactory.createFont(StandardFonts.HELVETICA)
            val boldFont = PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)

            // Title
            val title = Paragraph("Hasil Perhitungan SPK")
                .setFont(boldFont)
                .setFontSize(18f)
                .setTextAlignment(TextAlignment.CENTER)
            document.add(title)

            // Project Info
            val projectInfo = Paragraph()
                .add("Judul: ${uiState.title}\n")
                .add("Metode: ${result.method.displayName}\n")
                .add("Tanggal: ${SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())}\n")
                .setFont(font)
                .setFontSize(12f)
            document.add(projectInfo)

            // Ranking Section
            val rankingTitle = Paragraph("Peringkat Hasil")
                .setFont(boldFont)
                .setFontSize(14f)
                .setMarginTop(20f)
            document.add(rankingTitle)

            // Ranking Table
            val rankingTable = Table(3)
            rankingTable.setWidth(UnitValue.createPercentValue(100f))

            // Table headers
            rankingTable.addHeaderCell(Cell().add(Paragraph("Peringkat").setFont(boldFont)))
            rankingTable.addHeaderCell(Cell().add(Paragraph("Alternatif").setFont(boldFont)))
            rankingTable.addHeaderCell(Cell().add(Paragraph("Skor").setFont(boldFont)))

            // Table data
            result.ranking.forEachIndexed { index, (name, score) ->
                rankingTable.addCell(Cell().add(Paragraph("${index + 1}").setFont(font)))
                rankingTable.addCell(Cell().add(Paragraph(name).setFont(font)))
                rankingTable.addCell(Cell().add(Paragraph(String.format("%.4f", score)).setFont(font)))
            }

            document.add(rankingTable)

            // Criteria Section
            val criteriaTitle = Paragraph("Kriteria yang Digunakan")
                .setFont(boldFont)
                .setFontSize(14f)
                .setMarginTop(20f)
            document.add(criteriaTitle)

            // Criteria Table
            val criteriaTable = Table(4)
            criteriaTable.setWidth(UnitValue.createPercentValue(100f))

            // Table headers
            criteriaTable.addHeaderCell(Cell().add(Paragraph("No").setFont(boldFont)))
            criteriaTable.addHeaderCell(Cell().add(Paragraph("Nama Kriteria").setFont(boldFont)))
            criteriaTable.addHeaderCell(Cell().add(Paragraph("Tipe").setFont(boldFont)))
            criteriaTable.addHeaderCell(Cell().add(Paragraph("Bobot").setFont(boldFont)))

            // Table data
            uiState.categories.forEachIndexed { index, category ->
                criteriaTable.addCell(Cell().add(Paragraph("${index + 1}").setFont(font)))
                criteriaTable.addCell(Cell().add(Paragraph(category.name).setFont(font)))
                criteriaTable.addCell(Cell().add(Paragraph(category.type.name).setFont(font)))
                criteriaTable.addCell(Cell().add(Paragraph(String.format("%.3f", uiState.weights.getOrNull(index) ?: 0.0)).setFont(font)))
            }

            document.add(criteriaTable)

            // Conclusion Section
            val conclusionTitle = Paragraph("Kesimpulan")
                .setFont(boldFont)
                .setFontSize(14f)
                .setMarginTop(20f)
            document.add(conclusionTitle)

            val conclusion = Paragraph(result.conclusion)
                .setFont(font)
                .setFontSize(12f)
            document.add(conclusion)

            // Open PDF
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(Intent.createChooser(intent, "Buka PDF"))

        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Gagal mengekspor PDF: ${e.message}")
        } finally {
            try {
                document?.close()
                pdfDocument?.close()
                pdfWriter?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}