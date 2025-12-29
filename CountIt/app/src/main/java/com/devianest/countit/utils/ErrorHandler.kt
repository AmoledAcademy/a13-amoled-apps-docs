package com.devianest.countit.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.devianest.countit.model.Alternative
import com.devianest.countit.model.Category
import java.io.ByteArrayOutputStream
import kotlin.math.* // Import semua fungsi math

object ErrorHandler {

    fun handleError(context: Context, error: Throwable, userMessage: String? = null) {
        Log.e("CountIt", "Error occurred", error)

        val message = userMessage ?: when {
            error.message?.contains("FileNotFoundException", ignoreCase = true) == true ->
                "File tidak ditemukan atau tidak dapat diakses"
            error.message?.contains("IOException", ignoreCase = true) == true ->
                "Terjadi kesalahan saat membaca/menulis file"
            error.message?.contains("SecurityException", ignoreCase = true) == true ->
                "Tidak memiliki permission untuk mengakses file"
            error.message?.contains("OutOfMemoryError", ignoreCase = true) == true ->
                "File terlalu besar untuk diproses"
            error.message?.contains("NumberFormatException", ignoreCase = true) == true ->
                "Format angka dalam file tidak valid"
            error.message?.contains("TimeoutException", ignoreCase = true) == true ->
                "Operasi timeout - coba lagi"
            else -> "Terjadi kesalahan: ${error.message ?: "Unknown error"}"
        }

        try {
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Log.e("CountIt", "Failed to show toast", e)
        }
    }

    fun validateExcelFile(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                if (inputStream.available() == 0) return false

                val buffer = ByteArray(8)
                val bytesRead = inputStream.read(buffer)

                // Check for Excel file signatures
                bytesRead >= 8 && (
                        // .xlsx files start with PK (ZIP format)
                        (buffer[0] == 0x50.toByte() && buffer[1] == 0x4B.toByte()) ||
                                // .xls files have different signature
                                (buffer[0] == 0xD0.toByte() && buffer[1] == 0xCF.toByte()) ||
                                // Alternative .xls signature
                                (buffer[2] == 0x06.toByte() && buffer[3] == 0x0E.toByte())
                        )
            } ?: false
        } catch (e: Exception) {
            Log.e("CountIt", "Error validating Excel file", e)
            false
        }
    }

    fun validateMatrixData(
        alternatives: List<Alternative>,
        categories: List<Category>,
        matrix: List<List<Double>>,
        weights: List<Double>
    ): ValidationResult {
        val errors = mutableListOf<String>()

        try {
            // Check if alternatives exist
            if (alternatives.isEmpty()) {
                errors.add("Belum ada alternatif yang ditambahkan")
            }

            // Check if categories exist
            if (categories.isEmpty()) {
                errors.add("Belum ada kriteria yang ditambahkan")
            }

            // Check matrix dimensions and content
            if (matrix.isEmpty()) {
                errors.add("Matrix keputusan belum diisi")
            } else {
                if (matrix.size != alternatives.size) {
                    errors.add("Jumlah baris matrix (${matrix.size}) tidak sesuai dengan jumlah alternatif (${alternatives.size})")
                }

                matrix.forEachIndexed { rowIndex, row ->
                    if (row.size != categories.size) {
                        errors.add("Baris ${rowIndex + 1} matrix tidak sesuai dengan jumlah kriteria (${row.size}/${categories.size})")
                    }

                    row.forEachIndexed { colIndex, value ->
                        when {
                            !value.isFinite() -> {
                                errors.add("Nilai matrix pada baris ${rowIndex + 1}, kolom ${colIndex + 1} tidak valid (NaN/Infinity)")
                            }
                            value < 0 -> {
                                errors.add("Nilai matrix pada baris ${rowIndex + 1}, kolom ${colIndex + 1} tidak boleh negatif")
                            }
                        }
                    }
                }
            }

            // Check weights
            if (weights.isEmpty()) {
                errors.add("Bobot kriteria belum diisi")
            } else {
                if (weights.size != categories.size) {
                    errors.add("Jumlah bobot (${weights.size}) tidak sesuai dengan jumlah kriteria (${categories.size})")
                }

                weights.forEachIndexed { index, weight ->
                    when {
                        !weight.isFinite() -> {
                            errors.add("Bobot kriteria ${index + 1} tidak valid (NaN/Infinity)")
                        }
                        weight <= 0 -> {
                            errors.add("Bobot kriteria ${index + 1} harus lebih besar dari 0")
                        }
                    }
                }

                val totalWeight = weights.sum()
                when {
                    !totalWeight.isFinite() -> {
                        errors.add("Total bobot kriteria tidak valid")
                    }
                    abs(totalWeight - 1.0) > 0.001 -> { // Menggunakan abs dari kotlin.math
                        errors.add("Total bobot kriteria harus sama dengan 1.0 (saat ini: ${String.format("%.3f", totalWeight)})")
                    }
                }
            }

            // Check for duplicate names
            validateDuplicateNames(alternatives, categories, errors)

        } catch (e: Exception) {
            errors.add("Error dalam validasi data: ${e.message}")
            Log.e("CountIt", "Error in validateMatrixData", e)
        }

        return ValidationResult(errors.isEmpty(), errors)
    }

    fun validateImportedData(
        categories: List<Category>?,
        alternatives: List<Alternative>?,
        matrix: List<List<Double>>?
    ): ValidationResult {
        val errors = mutableListOf<String>()

        try {
            categories?.let { cats ->
                if (cats.isEmpty()) {
                    errors.add("File tidak mengandung data kriteria yang valid")
                } else {
                    val duplicateNames = cats.groupBy { it.name.trim().lowercase() }
                        .filter { it.value.size > 1 }.keys
                    if (duplicateNames.isNotEmpty()) {
                        errors.add("Ditemukan nama kriteria duplikat: ${duplicateNames.joinToString(", ")}")
                    }

                    // Validate category names are not blank
                    cats.forEachIndexed { index, category ->
                        if (category.name.isBlank()) {
                            errors.add("Kriteria ${index + 1} memiliki nama kosong")
                        }
                    }
                }
            }

            alternatives?.let { alts ->
                if (alts.isEmpty()) {
                    errors.add("File tidak mengandung data alternatif yang valid")
                } else {
                    val duplicateNames = alts.groupBy { it.name.trim().lowercase() }
                        .filter { it.value.size > 1 }.keys
                    if (duplicateNames.isNotEmpty()) {
                        errors.add("Ditemukan nama alternatif duplikat: ${duplicateNames.joinToString(", ")}")
                    }

                    // Validate alternative names are not blank
                    alts.forEachIndexed { index, alternative ->
                        if (alternative.name.isBlank()) {
                            errors.add("Alternatif ${index + 1} memiliki nama kosong")
                        }
                    }
                }
            }

            matrix?.let { mat ->
                if (mat.isEmpty()) {
                    errors.add("File tidak mengandung data matrix yang valid")
                } else {
                    // Check if all rows have the same length
                    val expectedCols = mat.firstOrNull()?.size ?: 0
                    if (expectedCols == 0) {
                        errors.add("Matrix tidak memiliki kolom")
                    } else {
                        mat.forEachIndexed { index, row ->
                            when {
                                row.size != expectedCols -> {
                                    errors.add("Baris ${index + 1} matrix memiliki ${row.size} kolom, seharusnya $expectedCols")
                                }
                                row.any { !it.isFinite() } -> {
                                    errors.add("Baris ${index + 1} matrix mengandung nilai tidak valid")
                                }
                                row.any { it < 0 } -> {
                                    errors.add("Baris ${index + 1} matrix mengandung nilai negatif")
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            errors.add("Error dalam validasi data import: ${e.message}")
            Log.e("CountIt", "Error in validateImportedData", e)
        }

        return ValidationResult(errors.isEmpty(), errors)
    }

    private fun validateDuplicateNames(
        alternatives: List<Alternative>,
        categories: List<Category>,
        errors: MutableList<String>
    ) {
        try {
            // Check for duplicate category names
            val duplicateCategories = categories
                .groupBy { it.name.trim().lowercase() }
                .filter { it.value.size > 1 }
                .keys

            if (duplicateCategories.isNotEmpty()) {
                errors.add("Ditemukan nama kriteria duplikat: ${duplicateCategories.joinToString(", ")}")
            }

            // Check for duplicate alternative names
            val duplicateAlternatives = alternatives
                .groupBy { it.name.trim().lowercase() }
                .filter { it.value.size > 1 }
                .keys

            if (duplicateAlternatives.isNotEmpty()) {
                errors.add("Ditemukan nama alternatif duplikat: ${duplicateAlternatives.joinToString(", ")}")
            }
        } catch (e: Exception) {
            errors.add("Error dalam pengecekan nama duplikat: ${e.message}")
            Log.e("CountIt", "Error in validateDuplicateNames", e)
        }
    }
}

data class ValidationResult(
    val isValid: Boolean,
    val errors: List<String>
)

object FileUtils {

    fun isExcelFile(fileName: String): Boolean {
        return try {
            val extension = fileName.substringAfterLast('.', "").lowercase()
            extension in listOf("xls", "xlsx")
        } catch (e: Exception) {
            false
        }
    }

    fun isPdfFile(fileName: String): Boolean {
        return try {
            val extension = fileName.substringAfterLast('.', "").lowercase()
            extension == "pdf"
        } catch (e: Exception) {
            false
        }
    }

    fun generateFileName(prefix: String, extension: String): String {
        return try {
            val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
                .format(java.util.Date())
            "${prefix}_${timestamp}.${extension}"
        } catch (e: Exception) {
            "${prefix}_${System.currentTimeMillis()}.${extension}"
        }
    }

    fun formatFileSize(bytes: Long): String {
        return try {
            when {
                bytes < 0 -> "0 B"
                bytes < 1024 -> "$bytes B"
                bytes < 1024 * 1024 -> "${bytes / 1024} KB"
                bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
                else -> "${bytes / (1024 * 1024 * 1024)} GB"
            }
        } catch (e: Exception) {
            "Unknown size"
        }
    }
}

object MathUtils {

    fun roundToDecimalPlaces(value: Double, places: Int): Double {
        return try {
            if (!value.isFinite() || places < 0) return 0.0
            val factor = 10.0.pow(places.toDouble()) // Menggunakan extension function pow
            round(value * factor) / factor // round juga dari kotlin.math
        } catch (e: Exception) {
            0.0
        }
    }

    fun normalizeVector(vector: List<Double>): List<Double> {
        return try {
            val validVector = vector.filter { it.isFinite() && it >= 0 }
            if (validVector.isEmpty()) return vector

            val sum = validVector.sum()
            if (sum > 0) vector.map { if (it.isFinite() && it >= 0) it / sum else 0.0 }
            else vector
        } catch (e: Exception) {
            vector
        }
    }

    fun isValidDouble(value: String): Boolean {
        return try {
            val doubleValue = value.trim().replace(",", ".").toDouble()
            doubleValue.isFinite()
        } catch (e: NumberFormatException) {
            false
        }
    }

    fun safeDoubleConversion(value: String, defaultValue: Double = 0.0): Double {
        return try {
            val cleanValue = value.trim().replace(",", ".")
            val result = cleanValue.toDouble()
            if (result.isFinite()) result else defaultValue
        } catch (e: NumberFormatException) {
            defaultValue
        }
    }
}