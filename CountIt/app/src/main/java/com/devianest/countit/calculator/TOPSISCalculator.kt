// TOPSISCalculator.kt
package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.*

class TOPSISCalculator : SPKCalculator {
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
                explanation = "Data input untuk perhitungan TOPSIS"
            )
        )

        // Step 2: Normalized Matrix
        val normalizedMatrix = normalizeMatrix(matrix)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Matriks Normalisasi",
                title = "Langkah 2: Normalisasi Matriks",
                description = "Normalisasi menggunakan rumus rij = xij / √(Σxij²)",
                matrix = normalizedMatrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "Setiap elemen dibagi dengan akar kuadrat jumlah kuadrat kolom"
            )
        )

        // Step 3: Weighted Matrix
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
                explanation = "vij = wj × rij"
            )
        )

        // Step 4: Ideal Solutions
        val (idealPositive, idealNegative) = calculateIdealSolutions(weightedMatrix, criteriaTypes)
        val idealMatrix = listOf(idealPositive, idealNegative)
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Solusi Ideal",
                title = "Langkah 4: Solusi Ideal Positif dan Negatif",
                description = "Menentukan solusi ideal positif (A+) dan ideal negatif (A-)",
                matrix = idealMatrix,
                columnHeaders = criteria,
                rowHeaders = listOf("A+ (Ideal Positif)", "A- (Ideal Negatif)"),
                explanation = "A+ = nilai terbaik tiap kriteria, A- = nilai terburuk tiap kriteria"
            )
        )

        // Step 5: Calculate Distances
        val distances = calculateDistances(weightedMatrix, idealPositive, idealNegative,alternatives)
        val distanceMatrix = distances.map { listOf(it.second, it.third) }
        steps.add(
            CalculationStep(
                stepNumber = 5,
                name = "Jarak Alternatif",
                title = "Langkah 5: Perhitungan Jarak",
                description = "Jarak setiap alternatif ke solusi ideal positif dan negatif",
                matrix = distanceMatrix,
                columnHeaders = listOf("Di+ (Jarak ke A+)", "Di- (Jarak ke A-)"),
                rowHeaders = alternatives,
                explanation = "Di+ = √Σ(vij - A+j)², Di- = √Σ(vij - A-j)²"
            )
        )

        // Step 6: Closeness Coefficient
        val finalScores = distances.map { (alt, dPos, dNeg) ->
            val closeness = if (dPos + dNeg != 0.0) dNeg / (dPos + dNeg) else 0.0
            alt to closeness
        }
        val scoreMatrix = finalScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 6,
                name = "Koefisien Kedekatan",
                title = "Langkah 6: Perhitungan Closeness Coefficient",
                description = "Nilai preferensi relatif dari setiap alternatif",
                matrix = scoreMatrix,
                columnHeaders = listOf("Ci (Closeness Coefficient)"),
                rowHeaders = alternatives,
                explanation = "Ci = Di- / (Di+ + Di-), semakin mendekati 1 semakin baik"
            )
        )

        val ranking = finalScores.sortedByDescending { it.second }
        val conclusion = "Berdasarkan metode TOPSIS, alternatif terbaik adalah '${ranking.first().first}' " +
                "dengan nilai closeness coefficient ${String.format("%.4f", ranking.first().second)}"

        return CalculationResult(
            method = SPKMethod.TOPSIS,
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

    private fun calculateIdealSolutions(
        matrix: List<List<Double>>,
        criteriaTypes: List<CriteriaType>
    ): Pair<List<Double>, List<Double>> {
        val idealPositive = mutableListOf<Double>()
        val idealNegative = mutableListOf<Double>()

        for (colIndex in matrix[0].indices) {
            val columnValues = matrix.map { it[colIndex] }
            when (criteriaTypes[colIndex]) {
                CriteriaType.BENEFIT -> {
                    idealPositive.add(columnValues.maxOrNull() ?: 0.0)
                    idealNegative.add(columnValues.minOrNull() ?: 0.0)
                }
                CriteriaType.COST -> {
                    idealPositive.add(columnValues.minOrNull() ?: 0.0)
                    idealNegative.add(columnValues.maxOrNull() ?: 0.0)
                }
            }
        }
        return Pair(idealPositive, idealNegative)
    }

    private fun calculateDistances(
        matrix: List<List<Double>>,
        idealPositive: List<Double>,
        idealNegative: List<Double>,
        alternatives: List<String>
    ): List<Triple<String, Double, Double>> {
        return matrix.mapIndexed { index, row ->
            val distancePositive = sqrt(row.mapIndexed { colIndex, value ->
                (value - idealPositive[colIndex]).pow(2)
            }.sum())

            val distanceNegative = sqrt(row.mapIndexed { colIndex, value ->
                (value - idealNegative[colIndex]).pow(2)
            }.sum())

            Triple(alternatives[index], distancePositive, distanceNegative)
        }
    }
}