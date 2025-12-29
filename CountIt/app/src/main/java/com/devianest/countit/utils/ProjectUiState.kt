package com.devianest.countit.utils

import com.devianest.countit.model.*
import kotlin.math.*

// Extension functions untuk ProjectUiState
fun ProjectUiState.isValidForCalculation(): Boolean {
    return title.isNotBlank() &&
            method != null &&
            categories.isNotEmpty() &&
            alternatives.isNotEmpty() &&
            matrix.isNotEmpty() &&
            weights.isNotEmpty() &&
            weights.all { it > 0.0 } &&
            matrix.all { row -> row.all { it >= 0.0 } } &&
            abs(weights.sum() - 1.0) < 0.001
}

fun ProjectUiState.getCompletionPercentage(): Float {
    var completed = 0f
    val totalSteps = 5f

    if (title.isNotBlank()) completed += 1f
    if (method != null) completed += 1f
    if (categories.isNotEmpty()) completed += 1f
    if (alternatives.isNotEmpty()) completed += 1f
    if (matrix.isNotEmpty() && weights.isNotEmpty()) completed += 1f

    return completed / totalSteps
}

fun ProjectUiState.getValidationErrors(): List<String> {
    val errors = mutableListOf<String>()

    if (title.isBlank()) errors.add("Judul project belum diisi")
    if (method == null) errors.add("Metode SPK belum dipilih")
    if (categories.isEmpty()) errors.add("Belum ada kriteria yang ditambahkan")
    if (alternatives.isEmpty()) errors.add("Belum ada alternatif yang ditambahkan")

    if (categories.isNotEmpty() && alternatives.isNotEmpty()) {
        if (matrix.isEmpty()) {
            errors.add("Matrix keputusan belum diisi")
        } else {
            if (matrix.size != alternatives.size) {
                errors.add("Jumlah baris matrix tidak sesuai dengan jumlah alternatif")
            }
            matrix.forEachIndexed { rowIndex, row ->
                if (row.size != categories.size) {
                    errors.add("Baris ${rowIndex + 1} matrix tidak lengkap")
                }
            }
        }

        // Validasi weights
        if (weights.isEmpty()) {
            errors.add("Bobot kriteria belum diisi")
        } else {
            if (weights.size != categories.size) {
                errors.add("Jumlah bobot tidak sesuai dengan jumlah kriteria")
            }
            if (weights.any { it <= 0.0 }) {
                errors.add("Semua bobot harus bernilai positif")
            }
            if (abs(weights.sum() - 1.0) >= 0.001) {
                errors.add("Total bobot harus sama dengan 1.0 (saat ini: ${String.format("%.3f", weights.sum())})")
            }
        }

        // Validasi matrix values
        matrix.forEachIndexed { rowIndex, row ->
            row.forEachIndexed { colIndex, value ->
                if (value < 0.0) {
                    errors.add("Nilai matrix pada baris ${rowIndex + 1}, kolom ${colIndex + 1} tidak boleh negatif")
                }
            }
        }
    }

    return errors
}

// Extension function tambahan untuk mendapatkan status validasi yang lebih detail
fun ProjectUiState.getValidationStatus(): ValidationStatus {
    val errors = getValidationErrors()
    val completionPercentage = getCompletionPercentage()

    return ValidationStatus(
        isValid = errors.isEmpty(),
        errors = errors,
        completionPercentage = completionPercentage,
        canCalculate = isValidForCalculation()
    )
}

// Data class untuk status validasi
data class ValidationStatus(
    val isValid: Boolean,
    val errors: List<String>,
    val completionPercentage: Float,
    val canCalculate: Boolean
)

// Extension function untuk mendapatkan ringkasan project
fun ProjectUiState.getSummary(): ProjectSummary {
    return ProjectSummary(
        title = title,
        method = method?.name ?: "Belum dipilih",
        criteriaCount = categories.size,
        alternativeCount = alternatives.size,
        completionPercentage = getCompletionPercentage(),
        isReadyForCalculation = isValidForCalculation()
    )
}

// Data class untuk ringkasan project
data class ProjectSummary(
    val title: String,
    val method: String,
    val criteriaCount: Int,
    val alternativeCount: Int,
    val completionPercentage: Float,
    val isReadyForCalculation: Boolean
)