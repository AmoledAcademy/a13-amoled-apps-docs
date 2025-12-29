package com.devianest.countit.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import com.devianest.countit.model.Alternative
import com.devianest.countit.model.Category
import com.devianest.countit.model.CriteriaType
import org.apache.poi.hssf.usermodel.HSSFWorkbook
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.ss.usermodel.Workbook
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream

import org.apache.poi.ss.usermodel.WorkbookFactory;


import org.apache.poi.ss.usermodel.*


object ExcelReader {

    fun readCategoriesFromExcel(context: Context, uri: Uri): List<Category>? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                if (inputStream.available() == 0) {
                    Log.w("CountIt", "Input stream is empty")
                    return null
                }

                val workbook = createWorkbook(inputStream, getFileExtension(uri))
                    ?: return null

                if (workbook.numberOfSheets == 0) {
                    workbook.close()
                    Log.w("CountIt", "Workbook has no sheets")
                    return null
                }

                val sheet = workbook.getSheetAt(0)
                val categories = readCategoriesFromSheet(sheet)

                workbook.close()

                if (categories.isEmpty()) {
                    Log.w("CountIt", "No valid categories found")
                    null
                } else {
                    categories
                }
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading categories from Excel", e)
            null
        }
    }

    fun readAlternativesFromExcel(context: Context, uri: Uri): List<Alternative>? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                if (inputStream.available() == 0) {
                    Log.w("CountIt", "Input stream is empty")
                    return null
                }

                val workbook = createWorkbook(inputStream, getFileExtension(uri))
                    ?: return null

                if (workbook.numberOfSheets == 0) {
                    workbook.close()
                    Log.w("CountIt", "Workbook has no sheets")
                    return null
                }

                val sheet = workbook.getSheetAt(0)
                val alternatives = readAlternativesFromSheet(sheet)

                workbook.close()

                if (alternatives.isEmpty()) {
                    Log.w("CountIt", "No valid alternatives found")
                    null
                } else {
                    alternatives
                }
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading alternatives from Excel", e)
            null
        }
    }

    fun readMatrixFromExcel(context: Context, uri: Uri): Triple<List<Category>, List<Alternative>, List<List<Double>>>? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                if (inputStream.available() == 0) {
                    Log.w("CountIt", "Input stream is empty")
                    return null
                }

                val workbook = createWorkbook(inputStream, getFileExtension(uri))
                    ?: return null

                if (workbook.numberOfSheets == 0) {
                    workbook.close()
                    Log.w("CountIt", "Workbook has no sheets")
                    return null
                }

                val sheet = workbook.getSheetAt(0)

                if (sheet.lastRowNum < 1) {
                    workbook.close()
                    Log.w("CountIt", "Sheet has insufficient data")
                    return null
                }

                val result = readMatrixFromSheet(sheet)
                workbook.close()
                result
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading matrix from Excel", e)
            null
        }
    }

    private fun readCategoriesFromSheet(sheet: Sheet): List<Category> {
        val categories = mutableListOf<Category>()

        try {
            var rowIndex = 1 // Skip header row

            while (rowIndex <= sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex)
                if (row == null) {
                    rowIndex++
                    continue
                }

                val nameCell = row.getCell(0)
                val typeCell = row.getCell(1)

                if (nameCell != null && typeCell != null) {
                    val name = getCellValueAsString(nameCell).trim()
                    val typeStr = getCellValueAsString(typeCell).trim().uppercase()

                    if (name.isNotBlank() && (typeStr == "BENEFIT" || typeStr == "COST")) {
                        val type = if (typeStr == "BENEFIT") CriteriaType.BENEFIT else CriteriaType.COST
                        categories.add(Category(rowIndex.toString(), name, type))
                    } else if (name.isNotBlank()) {
                        // If type is not specified or invalid, default to BENEFIT
                        Log.w("CountIt", "Invalid or missing type for category '$name', defaulting to BENEFIT")
                        categories.add(Category(rowIndex.toString(), name, CriteriaType.BENEFIT))
                    }
                } else if (nameCell != null) {
                    val name = getCellValueAsString(nameCell).trim()
                    if (name.isNotBlank()) {
                        // If only name is provided, default to BENEFIT
                        categories.add(Category(rowIndex.toString(), name, CriteriaType.BENEFIT))
                    }
                }
                rowIndex++
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading categories from sheet", e)
        }

        return categories
    }

    private fun readAlternativesFromSheet(sheet: Sheet): List<Alternative> {
        val alternatives = mutableListOf<Alternative>()

        try {
            var rowIndex = 1 // Skip header row

            while (rowIndex <= sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex)
                if (row == null) {
                    rowIndex++
                    continue
                }

                val nameCell = row.getCell(0)
                if (nameCell != null) {
                    val name = getCellValueAsString(nameCell).trim()
                    if (name.isNotBlank()) {
                        alternatives.add(Alternative(rowIndex.toString(), name))
                    }
                }
                rowIndex++
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading alternatives from sheet", e)
        }

        return alternatives
    }

    private fun readMatrixFromSheet(sheet: Sheet): Triple<List<Category>, List<Alternative>, List<List<Double>>>? {
        return try {
            // Read header row to get criteria names
            val headerRow = sheet.getRow(0) ?: return null
            val categories = mutableListOf<Category>()

            // Start from column 1 (skip first column which is for alternatives)
            for (colIndex in 1..headerRow.lastCellNum) {
                val cell = headerRow.getCell(colIndex)
                if (cell != null) {
                    val name = getCellValueAsString(cell).trim()
                    if (name.isNotBlank()) {
                        // Default to BENEFIT type, can be changed later
                        categories.add(Category(colIndex.toString(), name, CriteriaType.BENEFIT))
                    }
                }
            }

            if (categories.isEmpty()) {
                Log.w("CountIt", "No categories found in header row")
                return null
            }

            // Read data rows
            val alternatives = mutableListOf<Alternative>()
            val matrix = mutableListOf<List<Double>>()

            for (rowIndex in 1..sheet.lastRowNum) {
                val row = sheet.getRow(rowIndex) ?: continue

                // Read alternative name from first column
                val nameCell = row.getCell(0)
                if (nameCell != null) {
                    val alternativeName = getCellValueAsString(nameCell).trim()
                    if (alternativeName.isNotBlank()) {
                        alternatives.add(Alternative(rowIndex.toString(), alternativeName))

                        // Read matrix values
                        val rowValues = mutableListOf<Double>()
                        for (colIndex in 1..categories.size) {
                            val valueCell = row.getCell(colIndex)
                            val value = if (valueCell != null) {
                                getCellValueAsDouble(valueCell)
                            } else {
                                0.0
                            }
                            rowValues.add(value)
                        }

                        // Ensure row has correct number of values
                        while (rowValues.size < categories.size) {
                            rowValues.add(0.0)
                        }

                        matrix.add(rowValues.take(categories.size))
                    }
                }
            }

            if (alternatives.isEmpty() || matrix.isEmpty()) {
                Log.w("CountIt", "No valid data found in matrix")
                return null
            }

            Triple(categories, alternatives, matrix)
        } catch (e: Exception) {
            Log.e("CountIt", "Error reading matrix from sheet", e)
            null
        }
    }

    private fun createWorkbook(inputStream: InputStream, extension: String): Workbook? {
        return try {
            when (extension.lowercase()) {
                "xlsx" -> XSSFWorkbook(inputStream)
                "xls" -> HSSFWorkbook(inputStream)
                else -> {
                    Log.w("CountIt", "Unknown file extension: $extension, trying XLSX format")
                    XSSFWorkbook(inputStream)
                }
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error creating workbook with extension $extension", e)
            // Try alternative format
            try {
                inputStream.reset()
                when (extension.lowercase()) {
                    "xlsx" -> HSSFWorkbook(inputStream)
                    else -> XSSFWorkbook(inputStream)
                }
            } catch (e2: Exception) {
                Log.e("CountIt", "Failed to create workbook with alternative format", e2)
                null
            }
        }
    }

    private fun getFileExtension(uri: Uri): String {
        return try {
            val path = uri.path ?: ""
            val extension = path.substringAfterLast('.', "xlsx")
            if (extension.isBlank()) "xlsx" else extension
        } catch (e: Exception) {
            Log.w("CountIt", "Error getting file extension", e)
            "xlsx"
        }
    }

    private fun getCellValueAsString(cell: Cell): String {
        return try {
            when (cell.cellType) {
                CellType.STRING -> cell.stringCellValue ?: ""
                CellType.NUMERIC -> {
                    val numValue = cell.numericCellValue
                    if (numValue.isFinite()) {
                        // Check if it's a whole number
                        if (numValue == numValue.toLong().toDouble()) {
                            numValue.toLong().toString()
                        } else {
                            numValue.toString()
                        }
                    } else {
                        ""
                    }
                }
                CellType.BOOLEAN -> cell.booleanCellValue.toString()
                CellType.FORMULA -> {
                    try {
                        // Try to get cached formula result
                        when (cell.cachedFormulaResultType) {
                            CellType.STRING -> cell.stringCellValue ?: ""
                            CellType.NUMERIC -> {
                                val numValue = cell.numericCellValue
                                if (numValue.isFinite()) numValue.toString() else ""
                            }
                            else -> ""
                        }
                    } catch (e: Exception) {
                        try {
                            cell.stringCellValue ?: ""
                        } catch (e2: Exception) {
                            try {
                                val numValue = cell.numericCellValue
                                if (numValue.isFinite()) numValue.toString() else ""
                            } catch (e3: Exception) {
                                ""
                            }
                        }
                    }
                }
                CellType.BLANK -> ""
                else -> ""
            }
        } catch (e: Exception) {
            Log.w("CountIt", "Error getting cell value as string", e)
            ""
        }
    }

    private fun getCellValueAsDouble(cell: Cell): Double {
        return try {
            when (cell.cellType) {
                CellType.NUMERIC -> {
                    val value = cell.numericCellValue
                    if (value.isFinite() && value >= 0) value else 0.0
                }
                CellType.STRING -> {
                    val stringValue = cell.stringCellValue?.trim()?.replace(",", ".")
                    if (stringValue.isNullOrBlank()) {
                        0.0
                    } else {
                        try {
                            val doubleValue = stringValue.toDouble()
                            if (doubleValue.isFinite() && doubleValue >= 0) doubleValue else 0.0
                        } catch (e: NumberFormatException) {
                            Log.w("CountIt", "Invalid number format: $stringValue")
                            0.0
                        }
                    }
                }
                CellType.FORMULA -> {
                    try {
                        val value = cell.numericCellValue
                        if (value.isFinite() && value >= 0) value else 0.0
                    } catch (e: Exception) {
                        try {
                            val stringValue = cell.stringCellValue?.trim()?.replace(",", ".")
                            if (stringValue.isNullOrBlank()) {
                                0.0
                            } else {
                                val doubleValue = stringValue.toDouble()
                                if (doubleValue.isFinite() && doubleValue >= 0) doubleValue else 0.0
                            }
                        } catch (e2: Exception) {
                            0.0
                        }
                    }
                }
                CellType.BLANK -> 0.0
                else -> 0.0
            }
        } catch (e: Exception) {
            Log.w("CountIt", "Error getting cell value as double", e)
            0.0
        }
    }
}