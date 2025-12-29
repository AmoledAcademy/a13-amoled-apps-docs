package com.devianest.countit.utils

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.devianest.countit.model.CalculationResult
import com.devianest.countit.model.ProjectUiState
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExcelExporter {

    fun exportToExcel(context: Context, result: CalculationResult, uiState: ProjectUiState) {
        var workbook: XSSFWorkbook? = null
        try {
            workbook = XSSFWorkbook()

            createResultsSheet(workbook, result, uiState)
            createCriteriaSheet(workbook, uiState)

            if (uiState.matrix.isNotEmpty() && uiState.alternatives.isNotEmpty()) {
                createMatrixSheet(workbook, uiState)
            }

            if (result.steps.isNotEmpty()) {
                createCalculationStepsSheet(workbook, result)
            }

            saveAndOpenExcelFile(context, workbook)

        } catch (e: Exception) {
            e.printStackTrace()
            throw Exception("Gagal mengekspor Excel: ${e.message}")
        } finally {
            try {
                workbook?.close()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // ===================== SHEET HASIL =====================
    private fun createResultsSheet(workbook: XSSFWorkbook, result: CalculationResult, uiState: ProjectUiState) {
        val sheet = workbook.createSheet("Hasil Perhitungan")
        var row = 0

        val titleRow = sheet.createRow(row++)
        titleRow.createCell(0).setCellValue("Hasil Perhitungan SPK")

        val info = listOf(
            "Judul" to uiState.title,
            "Metode" to result.method.displayName,
            "Tanggal" to SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        )

        info.forEach { (label, value) ->
            val r = sheet.createRow(row++)
            r.createCell(0).setCellValue(label)
            r.createCell(1).setCellValue(value)
        }

        row++
        val header = sheet.createRow(row++)
        val headers = listOf("Peringkat", "Alternatif", "Skor")
        headers.forEachIndexed { i, h -> header.createCell(i).setCellValue(h) }

        result.ranking.forEachIndexed { i, (name, score) ->
            val r = sheet.createRow(row++)
            r.createCell(0).setCellValue((i + 1).toDouble())
            r.createCell(1).setCellValue(name)
            r.createCell(2).setCellValue(score)
        }

        autoSizeColumns(sheet, 3)
    }

    // ===================== SHEET KRITERIA =====================
    private fun createCriteriaSheet(workbook: XSSFWorkbook, uiState: ProjectUiState) {
        val sheet = workbook.createSheet("Kriteria")
        var row = 0

        val header = sheet.createRow(row++)
        val headers = listOf("No", "Nama Kriteria", "Tipe", "Bobot")
        headers.forEachIndexed { i, h -> header.createCell(i).setCellValue(h) }

        uiState.categories.forEachIndexed { i, c ->
            val r = sheet.createRow(row++)
            r.createCell(0).setCellValue((i + 1).toDouble())
            r.createCell(1).setCellValue(c.name)
            r.createCell(2).setCellValue(c.type.name)
            r.createCell(3).setCellValue(uiState.weights.getOrNull(i) ?: 0.0)
        }

        autoSizeColumns(sheet, 4)
    }

    // ===================== SHEET MATRIKS =====================
    private fun createMatrixSheet(workbook: XSSFWorkbook, uiState: ProjectUiState) {
        val sheet = workbook.createSheet("Matriks Keputusan")
        var row = 0

        val header = sheet.createRow(row++)
        header.createCell(0).setCellValue("Alternatif")
        uiState.categories.forEachIndexed { i, c ->
            header.createCell(i + 1).setCellValue(c.name)
        }

        uiState.alternatives.forEachIndexed { altIndex, alt ->
            val r = sheet.createRow(row++)
            r.createCell(0).setCellValue(alt.name)
            if (altIndex < uiState.matrix.size) {
                val rowData = uiState.matrix[altIndex]
                rowData.forEachIndexed { critIndex, value ->
                    r.createCell(critIndex + 1).setCellValue(value)
                }
            }
        }

        autoSizeColumns(sheet, uiState.categories.size + 1)
    }

    // ===================== SHEET LANGKAH =====================
    private fun createCalculationStepsSheet(workbook: XSSFWorkbook, result: CalculationResult) {
        val sheet = workbook.createSheet("Langkah Perhitungan")
        var row = 0

        result.steps.forEach { step ->
            val titleRow = sheet.createRow(row++)
            titleRow.createCell(0).setCellValue("${step.stepNumber}. ${step.title}")

            if (step.description.isNotEmpty()) {
                val descRow = sheet.createRow(row++)
                descRow.createCell(0).setCellValue(step.description)
            }

            if (step.explanation.isNotEmpty()) {
                val explRow = sheet.createRow(row++)
                explRow.createCell(0).setCellValue(step.explanation)
            }

            if (step.matrix.isNotEmpty()) {
                row++
                step.matrix.forEachIndexed { i, rowVals ->
                    val dataRow = sheet.createRow(row++)
                    dataRow.createCell(0).setCellValue("Row ${i + 1}")
                    rowVals.forEachIndexed { j, v ->
                        dataRow.createCell(j + 1).setCellValue(v)
                    }
                }
            }

            if (step.data.isNotEmpty()) {
                row++
                step.data.forEach { (key, value) ->
                    val dataRow = sheet.createRow(row++)
                    dataRow.createCell(0).setCellValue(key)
                    when (value) {
                        is Double -> dataRow.createCell(1).setCellValue(value)
                        is List<*> -> dataRow.createCell(1).setCellValue(value.joinToString(", "))
                        else -> dataRow.createCell(1).setCellValue(value.toString())
                    }
                }
            }

            row += 2
        }

        autoSizeColumns(sheet, 10)
    }

    // ===================== AUTO SIZE (AMAN UNTUK ANDROID) =====================
    private fun autoSizeColumns(sheet: org.apache.poi.ss.usermodel.Sheet, columnCount: Int) {
        for (i in 0 until columnCount) {
            try {
                // Hindari autoSizeColumn karena butuh AWT (tidak ada di Android)
                val defaultWidth = when (i) {
                    0 -> 256 * 15
                    else -> 256 * 20
                }
                sheet.setColumnWidth(i, defaultWidth)
            } catch (e: Exception) {
                sheet.setColumnWidth(i, 256 * 20)
            }
        }
    }

    // ===================== SIMPAN & BUKA FILE =====================
    private fun saveAndOpenExcelFile(context: Context, workbook: XSSFWorkbook) {
        try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            if (dir != null && !dir.exists()) dir.mkdirs()

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val file = File(dir, "HasilSPK_$timeStamp.xlsx")

            FileOutputStream(file).use { out ->
                workbook.write(out)
            }

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            val intent = Intent(Intent.ACTION_VIEW)
            intent.setDataAndType(uri, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("ExcelExporter", "Gagal menyimpan/membuka file: ${e.message}")
            Toast.makeText(context, "Gagal membuka file Excel", Toast.LENGTH_SHORT).show()
        }
    }
}
