package com.devianest.countit.utils

import android.content.Context
import android.net.Uri
import com.devianest.countit.model.*
import com.devianest.countit.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Helper class untuk mengintegrasikan semua functionality import/export
 */
object IntegrationHelper {

    suspend fun importCategoriesWithValidation(
        context: Context,
        uri: Uri,
        viewModel: MainViewModel
    ): ImportResult {
        return withContext(Dispatchers.IO) {
            try {
                // Validate file
                if (!ErrorHandler.validateExcelFile(context, uri)) {
                    return@withContext ImportResult.Error("File bukan format Excel yang valid")
                }

                // Read categories - assuming ExcelReader exists
                val categories = try {
                    ExcelReader.readCategoriesFromExcel(context, uri)
                } catch (e: Exception) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data kriteria dari file: ${e.message}")
                }

                if (categories == null || categories.isEmpty()) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data kriteria dari file")
                }

                // Validate imported data
                val validationResult = ErrorHandler.validateImportedData(categories, null, null)
                if (!validationResult.isValid) {
                    return@withContext ImportResult.Error(validationResult.errors.joinToString("\n"))
                }

                // Import to ViewModel
                withContext(Dispatchers.Main) {
                    viewModel.importCategories(categories)
                }

                ImportResult.Success("Berhasil mengimport ${categories.size} kriteria")
            } catch (e: Exception) {
                ImportResult.Error("Gagal mengimport kriteria: ${e.message}")
            }
        }
    }

    suspend fun importAlternativesWithValidation(
        context: Context,
        uri: Uri,
        viewModel: MainViewModel
    ): ImportResult {
        return withContext(Dispatchers.IO) {
            try {
                // Validate file
                if (!ErrorHandler.validateExcelFile(context, uri)) {
                    return@withContext ImportResult.Error("File bukan format Excel yang valid")
                }

                // Read alternatives
                val alternatives = try {
                    ExcelReader.readAlternativesFromExcel(context, uri)
                } catch (e: Exception) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data alternatif dari file: ${e.message}")
                }

                if (alternatives == null || alternatives.isEmpty()) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data alternatif dari file")
                }

                // Validate imported data
                val validationResult = ErrorHandler.validateImportedData(null, alternatives, null)
                if (!validationResult.isValid) {
                    return@withContext ImportResult.Error(validationResult.errors.joinToString("\n"))
                }

                // Import to ViewModel
                withContext(Dispatchers.Main) {
                    viewModel.importAlternatives(alternatives)
                }

                ImportResult.Success("Berhasil mengimport ${alternatives.size} alternatif")
            } catch (e: Exception) {
                ImportResult.Error("Gagal mengimport alternatif: ${e.message}")
            }
        }
    }

    suspend fun importCompleteMatrixWithValidation(
        context: Context,
        uri: Uri,
        viewModel: MainViewModel
    ): ImportResult {
        return withContext(Dispatchers.IO) {
            try {
                // Validate file
                if (!ErrorHandler.validateExcelFile(context, uri)) {
                    return@withContext ImportResult.Error("File bukan format Excel yang valid")
                }

                // Read complete matrix data
                val matrixData = try {
                    ExcelReader.readMatrixFromExcel(context, uri)
                } catch (e: Exception) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data matrix dari file: ${e.message}")
                }

                if (matrixData == null) {
                    return@withContext ImportResult.Error("Tidak dapat membaca data matrix dari file")
                }

                val (categories, alternatives, matrix) = matrixData

                // Validate imported data
                val validationResult = ErrorHandler.validateImportedData(categories, alternatives, matrix)
                if (!validationResult.isValid) {
                    return@withContext ImportResult.Error(validationResult.errors.joinToString("\n"))
                }

                // Import to ViewModel
                withContext(Dispatchers.Main) {
                    viewModel.importCategories(categories)
                    viewModel.importAlternatives(alternatives)
                    viewModel.updateMatrix(matrix)
                    // Initialize equal weights
                    val equalWeights = List(categories.size) { 1.0 / categories.size }
                    viewModel.updateWeights(equalWeights)
                }

                ImportResult.Success("Berhasil mengimport ${categories.size} kriteria, ${alternatives.size} alternatif, dan matrix keputusan")
            } catch (e: Exception) {
                ImportResult.Error("Gagal mengimport matrix: ${e.message}")
            }
        }
    }

    suspend fun exportToPDFWithValidation(
        context: Context,
        result: CalculationResult,
        uiState: ProjectUiState
    ): ExportResult {
        return withContext(Dispatchers.IO) {
            try {
                // Validate data before export
                val validationResult = ErrorHandler.validateMatrixData(
                    uiState.alternatives,
                    uiState.categories,
                    uiState.matrix,
                    uiState.weights
                )

                if (!validationResult.isValid) {
                    return@withContext ExportResult.Error("Data tidak valid untuk ekspor: ${validationResult.errors.joinToString("\n")}")
                }

                // Export PDF
                PDFExporter.exportToPDF(context, result, uiState)
                ExportResult.Success("PDF berhasil diekspor dan dibuka")
            } catch (e: Exception) {
                ExportResult.Error("Gagal mengekspor PDF: ${e.message}")
            }
        }
    }

    suspend fun exportToExcelWithValidation(
        context: Context,
        result: CalculationResult,
        uiState: ProjectUiState
    ): ExportResult {
        return withContext(Dispatchers.IO) {
            try {
                // Validate data before export
                val validationResult = ErrorHandler.validateMatrixData(
                    uiState.alternatives,
                    uiState.categories,
                    uiState.matrix,
                    uiState.weights
                )

                if (!validationResult.isValid) {
                    return@withContext ExportResult.Error("Data tidak valid untuk ekspor: ${validationResult.errors.joinToString("\n")}")
                }

                // Export Excel
                ExcelExporter.exportToExcel(context, result, uiState)
                ExportResult.Success("Excel berhasil diekspor dan dibuka")
            } catch (e: Exception) {
                ExportResult.Error("Gagal mengekspor Excel: ${e.message}")
            }
        }
    }

    fun validateProjectData(uiState: ProjectUiState): ValidationResult {
        return ErrorHandler.validateMatrixData(
            uiState.alternatives,
            uiState.categories,
            uiState.matrix,
            uiState.weights
        )
    }

    fun generateSampleData(): ProjectUiState {
        val sampleCategories = listOf(
            Category("1", "Harga", CriteriaType.COST),
            Category("2", "Kualitas", CriteriaType.BENEFIT),
            Category("3", "Pelayanan", CriteriaType.BENEFIT),
            Category("4", "Lokasi", CriteriaType.BENEFIT)
        )

        val sampleAlternatives = listOf(
            Alternative("1", "Smartphone A"),
            Alternative("2", "Smartphone B"),
            Alternative("3", "Smartphone C")
        )

        val sampleMatrix = listOf(
            listOf(3500000.0, 8.5, 8.0, 9.0),  // Smartphone A
            listOf(2800000.0, 7.5, 9.0, 7.5),  // Smartphone B
            listOf(4200000.0, 9.0, 7.0, 8.5)   // Smartphone C
        )

        val sampleWeights = listOf(0.35, 0.30, 0.20, 0.15)  // Total = 1.0

        return ProjectUiState(
            title = "Pemilihan Smartphone Terbaik",
            method = SPKMethod.SAW,
            categories = sampleCategories,
            alternatives = sampleAlternatives,
            matrix = sampleMatrix,
            weights = sampleWeights
        )
    }

    fun createTemplateExcelData(): Triple<List<String>, List<String>, String> {
        val categoriesTemplate = listOf(
            "Nama Kriteria,Tipe (BENEFIT/COST)",
            "Harga,COST",
            "Kualitas,BENEFIT",
            "Pelayanan,BENEFIT",
            "Lokasi,BENEFIT"
        )

        val alternativesTemplate = listOf(
            "Nama Alternatif",
            "Alternatif A",
            "Alternatif B",
            "Alternatif C"
        )

        val matrixTemplate = """
            Format Matrix Excel:
            
            Kolom A: Nama Alternatif
            Kolom B-N: Nilai untuk setiap kriteria
            
            Contoh:
            Alternatif,Kriteria 1,Kriteria 2,Kriteria 3
            Alt A,100,8.5,7.0
            Alt B,80,9.0,8.0
            Alt C,120,7.5,9.0
            
            Pastikan:
            - Baris pertama berisi header
            - Nilai harus berupa angka
            - Tidak ada sel kosong
        """.trimIndent()

        return Triple(categoriesTemplate, alternativesTemplate, matrixTemplate)
    }

    /**
     * Create a simple Excel template file for users
     */
    suspend fun createExcelTemplate(context: Context, type: TemplateType): ExportResult {
        return withContext(Dispatchers.IO) {
            try {
                val workbook = org.apache.poi.xssf.usermodel.XSSFWorkbook()

                when (type) {
                    TemplateType.CATEGORIES -> {
                        val sheet = workbook.createSheet("Kriteria")
                        val headerRow = sheet.createRow(0)
                        headerRow.createCell(0).setCellValue("Nama Kriteria")
                        headerRow.createCell(1).setCellValue("Tipe (BENEFIT/COST)")

                        // Add sample data
                        val sampleData = listOf(
                            listOf("Harga", "COST"),
                            listOf("Kualitas", "BENEFIT"),
                            listOf("Pelayanan", "BENEFIT")
                        )

                        sampleData.forEachIndexed { index, data ->
                            val row = sheet.createRow(index + 1)
                            data.forEachIndexed { cellIndex, value ->
                                row.createCell(cellIndex).setCellValue(value)
                            }
                        }

                        sheet.autoSizeColumn(0)
                        sheet.autoSizeColumn(1)
                    }

                    TemplateType.ALTERNATIVES -> {
                        val sheet = workbook.createSheet("Alternatif")
                        val headerRow = sheet.createRow(0)
                        headerRow.createCell(0).setCellValue("Nama Alternatif")

                        // Add sample data
                        val sampleData = listOf("Alternatif A", "Alternatif B", "Alternatif C")
                        sampleData.forEachIndexed { index, name ->
                            val row = sheet.createRow(index + 1)
                            row.createCell(0).setCellValue(name)
                        }

                        sheet.autoSizeColumn(0)
                    }

                    TemplateType.MATRIX -> {
                        val sheet = workbook.createSheet("Matrix")
                        val headerRow = sheet.createRow(0)
                        headerRow.createCell(0).setCellValue("Alternatif")
                        headerRow.createCell(1).setCellValue("Kriteria 1")
                        headerRow.createCell(2).setCellValue("Kriteria 2")
                        headerRow.createCell(3).setCellValue("Kriteria 3")

                        // Add sample data
                        val sampleMatrix = listOf(
                            listOf("Alt A", "100", "8.5", "7.0"),
                            listOf("Alt B", "80", "9.0", "8.0"),
                            listOf("Alt C", "120", "7.5", "9.0")
                        )

                        sampleMatrix.forEachIndexed { index, row ->
                            val dataRow = sheet.createRow(index + 1)
                            row.forEachIndexed { cellIndex, value ->
                                dataRow.createCell(cellIndex).setCellValue(value)
                            }
                        }

                        (0..3).forEach { sheet.autoSizeColumn(it) }
                    }
                }

                // Save template
                val fileName = "Template_${type.name}_${System.currentTimeMillis()}.xlsx"
                val templatesDir = FilePathHelper.getTemplatesDirectory(context)
                val file = java.io.File(templatesDir, fileName)

                java.io.FileOutputStream(file).use { outputStream ->
                    workbook.write(outputStream)
                }
                workbook.close()

                ExportResult.Success("Template berhasil dibuat: ${file.absolutePath}")
            } catch (e: Exception) {
                ExportResult.Error("Gagal membuat template: ${e.message}")
            }
        }
    }
}

enum class TemplateType {
    CATEGORIES, ALTERNATIVES, MATRIX
}

sealed class ImportResult {
    data class Success(val message: String) : ImportResult()
    data class Error(val message: String) : ImportResult()
}

sealed class ExportResult {
    data class Success(val message: String) : ExportResult()
    data class Error(val message: String) : ExportResult()
}