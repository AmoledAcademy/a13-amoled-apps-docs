package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.*

class VIKORCalculator : SPKCalculator {

    override suspend fun calculate(
        alternatives: List<String>,
        criteria: List<String>,
        matrix: List<List<Double>>,
        weights: List<Double>,
        criteriaTypes: List<CriteriaType>
    ): CalculationResult {

        val steps = mutableListOf<CalculationStep>()

        // Step 1
        steps.add(
            CalculationStep(
                stepNumber = 1,
                name = "Matriks Awal",
                title = "Langkah 1: Matriks Keputusan",
                description = "Nilai setiap alternatif terhadap kriteria.",
                matrix = matrix,
                columnHeaders = criteria,
                rowHeaders = alternatives
            )
        )

        // Step 2: Normalisasi
        val normalizedMatrix = normalizeMatrixSmart(matrix, criteriaTypes)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Normalisasi",
                title = "Langkah 2: Normalisasi Data",
                description = "Menyesuaikan skala nilai agar semua kriteria bisa dibandingkan.",
                matrix = normalizedMatrix,
                columnHeaders = criteria,
                rowHeaders = alternatives
            )
        )

        // Step 3: Nilai terbaik & terburuk
        val (bestValues, worstValues) = calculateBestWorstValues(normalizedMatrix, criteriaTypes)
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Nilai f* & f-",
                title = "Langkah 3: Nilai Terbaik & Terburuk",
                description = "Menentukan nilai terbaik (f*) dan terburuk (f−) tiap kriteria.",
                matrix = listOf(bestValues, worstValues),
                columnHeaders = criteria,
                rowHeaders = listOf("f* (Terbaik)", "f− (Terburuk)")
            )
        )

        // Step 4: Hitung S dan R
        val (sValues, rValues) = calculateSAndRValues(normalizedMatrix, bestValues, worstValues, weights, alternatives)
        val srMatrix = alternatives.mapIndexed { i, _ -> listOf(sValues[i].second, rValues[i].second) }

        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Nilai S dan R",
                title = "Langkah 4: Hitung S dan R",
                description = "S adalah jarak total, R adalah jarak terburuk tiap alternatif.",
                matrix = srMatrix,
                columnHeaders = listOf("Si", "Ri"),
                rowHeaders = alternatives
            )
        )

        // Step 5: Hitung Q
        val qValues = calculateQValues(sValues, rValues, alternatives)
        val qMatrix = qValues.map { listOf(it.second) }

        steps.add(
            CalculationStep(
                stepNumber = 5,
                name = "Nilai Q",
                title = "Langkah 5: Nilai Q",
                description = "Nilai Q digunakan untuk menentukan alternatif terbaik (semakin kecil semakin baik).",
                matrix = qMatrix,
                columnHeaders = listOf("Qi"),
                rowHeaders = alternatives
            )
        )

        val sortedByQ = qValues.sortedBy { it.second }
        val bestAlt = sortedByQ.first()

        val conclusion = buildString {
            appendLine("🏆 Alternatif terbaik: ${bestAlt.first}")
            appendLine("Dengan nilai Q = ${"%.4f".format(bestAlt.second)}")
            appendLine()
            appendLine("💡 VIKOR mencari solusi kompromi antara total kepuasan (S) dan kekecewaan terbesar (R).")
            appendLine("Semakin kecil nilai Q, semakin seimbang dan optimal alternatif tersebut.")
        }

        return CalculationResult(
            method = SPKMethod.VIKOR,
            steps = steps,
            ranking = sortedByQ.map { it.first to (1.0 - it.second) },
            conclusion = conclusion
        )
    }

    // 🔧 Normalisasi adaptif + anti-0
    private fun normalizeMatrixSmart(
        matrix: List<List<Double>>,
        criteriaTypes: List<CriteriaType>
    ): List<List<Double>> {
        val normalized = matrix.map { it.toMutableList() }
        val epsilon = 1e-6

        for (j in matrix[0].indices) {
            val col = matrix.map { it[j] }
            val max = col.maxOrNull() ?: 1.0
            val min = col.minOrNull() ?: 0.0
            val alreadyNormalized = max <= 1.0 && min >= 0.0

            if (!alreadyNormalized) {
                val range = (max - min).takeIf { it > 1e-9 } ?: epsilon
                for (i in matrix.indices) {
                    val value = when (criteriaTypes[j]) {
                        CriteriaType.BENEFIT -> (matrix[i][j] - min) / range
                        CriteriaType.COST -> (max - matrix[i][j]) / range
                    }
                    normalized[i][j] = max(value, epsilon) // pastikan gak 0 banget
                }
            } else if (criteriaTypes[j] == CriteriaType.COST) {
                for (i in matrix.indices) {
                    normalized[i][j] = max(1 - matrix[i][j], epsilon)
                }
            }
        }
        return normalized
    }

    private fun calculateBestWorstValues(
        matrix: List<List<Double>>,
        criteriaTypes: List<CriteriaType>
    ): Pair<List<Double>, List<Double>> {
        val best = mutableListOf<Double>()
        val worst = mutableListOf<Double>()
        for (j in matrix[0].indices) {
            val col = matrix.map { it[j] }
            if (criteriaTypes[j] == CriteriaType.BENEFIT) {
                best.add(col.maxOrNull() ?: 0.0)
                worst.add(col.minOrNull() ?: 0.0)
            } else {
                best.add(col.minOrNull() ?: 0.0)
                worst.add(col.maxOrNull() ?: 0.0)
            }
        }
        return best to worst
    }

    private fun calculateSAndRValues(
        matrix: List<List<Double>>,
        bestValues: List<Double>,
        worstValues: List<Double>,
        weights: List<Double>,
        alternatives: List<String>
    ): Pair<List<Pair<String, Double>>, List<Pair<String, Double>>> {
        val epsilon = 1e-6
        val sValues = mutableListOf<Pair<String, Double>>()
        val rValues = mutableListOf<Pair<String, Double>>()

        for (i in matrix.indices) {
            var s = 0.0
            var r = 0.0
            for (j in matrix[i].indices) {
                val range = (bestValues[j] - worstValues[j]).takeIf { it > 1e-9 } ?: epsilon
                val diff = (bestValues[j] - matrix[i][j]) / range
                val weighted = weights[j] * diff
                s += weighted
                r = max(r, weighted)
            }
            sValues.add(alternatives[i] to max(s, epsilon))
            rValues.add(alternatives[i] to max(r, epsilon))
        }
        return sValues to rValues
    }

    private fun calculateQValues(
        sValues: List<Pair<String, Double>>,
        rValues: List<Pair<String, Double>>,
        alternatives: List<String>
    ): List<Pair<String, Double>> {
        val epsilon = 1e-6
        val sMin = sValues.minOf { it.second }
        val sMax = sValues.maxOf { it.second }
        val rMin = rValues.minOf { it.second }
        val rMax = rValues.maxOf { it.second }
        val v = 0.5

        return alternatives.mapIndexed { i, name ->
            val s = sValues[i].second
            val r = rValues[i].second
            val sRange = (sMax - sMin).takeIf { it > 1e-9 } ?: epsilon
            val rRange = (rMax - rMin).takeIf { it > 1e-9 } ?: epsilon
            val q = v * (s - sMin) / sRange + (1 - v) * (r - rMin) / rRange
            name to max(q, epsilon)
        }
    }
}
