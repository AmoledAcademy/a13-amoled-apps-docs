// MOORACalculator.kt
package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.*

class MOORACalculator : SPKCalculator {
    override suspend fun calculate(
        alternatives: List<String>,
        criteria: List<String>,
        matrix: List<List<Double>>,
        weights: List<Double>,
        criteriaTypes: List<CriteriaType>
    ): CalculationResult {
        val steps = mutableListOf<CalculationStep>()

        // Step 1: Original Matrix
        steps.add(
            CalculationStep(
                stepNumber = 1,
                name = "Matriks Keputusan",
                title = "Langkah 1: Matriks Keputusan Awal",
                description = "Matriks awal yang berisi nilai setiap alternatif terhadap kriteria",
                matrix = matrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "Data input untuk perhitungan MOORA"
            )
        )

        // Step 2: Normalized Matrix
        val normalizedMatrix = normalizeMatrix(matrix)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Matriks Normalisasi",
                title = "Langkah 2: Normalisasi Matriks",
                description = "Normalisasi menggunakan rumus xij* = xij / √(Σxij²)",
                matrix = normalizedMatrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "Setiap elemen dibagi dengan akar kuadrat jumlah kuadrat kolom"
            )
        )

        // Step 3: Weighted Normalized Matrix
        val weightedMatrix = applyWeights(normalizedMatrix, weights)
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Matriks Terbobot",
                title = "Langkah 3: Matriks Ternormalisasi Terbobot",
                description = "Matriks normalisasi dikalikan dengan bobot kriteria",
                matrix = weightedMatrix,
                columnHeaders = criteria.mapIndexed { i, name -> "$name (w=${weights[i]})" },
                rowHeaders = alternatives,
                explanation = "yij = wj × xij*"
            )
        )

        // Step 4: Calculate Yi values
        val finalScores = calculateYValues(weightedMatrix, criteriaTypes, alternatives)
        val yMatrix = finalScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Nilai Yi",
                title = "Langkah 4: Perhitungan Nilai Yi",
                description = "Nilai optimasi untuk setiap alternatif",
                matrix = yMatrix,
                columnHeaders = listOf("Nilai Yi"),
                rowHeaders = alternatives,
                explanation = "Yi = Σ(benefit criteria) - Σ(cost criteria)"
            )
        )

        val ranking = finalScores.sortedByDescending { it.second }
        val conclusion = "Berdasarkan metode MOORA, alternatif terbaik adalah '${ranking.first().first}' " +
                "dengan nilai Yi = ${String.format("%.4f", ranking.first().second)}"

        return CalculationResult(
            method = SPKMethod.MOORA,
            steps = steps,
            ranking = ranking,
            conclusion = conclusion
        )
    }

    private fun normalizeMatrix(matrix: List<List<Double>>): List<List<Double>> {
        val normalizedMatrix = mutableListOf<List<Double>>()

        for (rowIndex in matrix.indices) {
            val normalizedRow = mutableListOf<Double>()
            for (colIndex in matrix[rowIndex].indices) {
                val columnSum = matrix.sumOf { it[colIndex] * it[colIndex] }
                val normalizedValue = if (columnSum > 0) {
                    matrix[rowIndex][colIndex] / sqrt(columnSum)
                } else 0.0
                normalizedRow.add(normalizedValue)
            }
            normalizedMatrix.add(normalizedRow)
        }
        return normalizedMatrix
    }

    private fun applyWeights(matrix: List<List<Double>>, weights: List<Double>): List<List<Double>> {
        return matrix.map { row ->
            row.mapIndexed { index, value -> value * weights[index] }
        }
    }

    private fun calculateYValues(
        matrix: List<List<Double>>,
        criteriaTypes: List<CriteriaType>,
        alternatives: List<String>
    ): List<Pair<String, Double>> {
        return matrix.mapIndexed { index, row ->
            val benefitSum = row.mapIndexed { colIndex, value ->
                if (criteriaTypes[colIndex] == CriteriaType.BENEFIT) value else 0.0
            }.sum()

            val costSum = row.mapIndexed { colIndex, value ->
                if (criteriaTypes[colIndex] == CriteriaType.COST) value else 0.0
            }.sum()

            alternatives[index] to (benefitSum - costSum)
        }
    }
}