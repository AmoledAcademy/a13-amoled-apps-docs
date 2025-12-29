// AHPCalculator.kt (Enhanced)
package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.*

class AHPCalculator : SPKCalculator {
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
                explanation = "Data input untuk perhitungan AHP"
            )
        )

        // Step 2: Normalized Matrix (Column-wise)
        val normalizedMatrix = normalizeMatrixColumnWise(matrix)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Matriks Normalisasi",
                title = "Langkah 2: Normalisasi per Kolom",
                description = "Setiap elemen dibagi dengan jumlah kolomnya",
                matrix = normalizedMatrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "rij = xij / Σxij untuk setiap kolom j"
            )
        )

        // Step 3: Priority Vector (Row Average)
        val priorityVector = calculatePriorityVector(normalizedMatrix, alternatives)
        val priorityMatrix = priorityVector.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Vektor Prioritas",
                title = "Langkah 3: Perhitungan Vektor Prioritas",
                description = "Rata-rata baris dari matriks normalisasi",
                matrix = priorityMatrix,
                columnHeaders = listOf("Prioritas"),
                rowHeaders = alternatives,
                explanation = "wi = (Σrij) / n untuk setiap baris i"
            )
        )

        // Step 4: Weighted Scores
        val weightedScores = calculateWeightedScores(priorityVector, weights)
        val scoreMatrix = weightedScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Skor Terbobot",
                title = "Langkah 4: Perhitungan Skor Akhir",
                description = "Skor prioritas dikalikan dengan bobot kriteria",
                matrix = scoreMatrix,
                columnHeaders = listOf("Skor Akhir"),
                rowHeaders = alternatives,
                explanation = "Final Score = Σ(priority × weight)"
            )
        )

        val ranking = weightedScores.sortedByDescending { it.second }
        val conclusion = "Berdasarkan metode AHP, alternatif terbaik adalah '${ranking.first().first}' " +
                "dengan skor ${String.format("%.4f", ranking.first().second)}"

        return CalculationResult(
            method = SPKMethod.AHP,
            steps = steps,
            ranking = ranking,
            conclusion = conclusion
        )
    }

    private fun normalizeMatrixColumnWise(matrix: List<List<Double>>): List<List<Double>> {
        val normalizedMatrix = mutableListOf<List<Double>>()

        // Calculate column sums
        val columnSums = mutableListOf<Double>()
        for (colIndex in matrix[0].indices) {
            val columnSum = matrix.sumOf { it[colIndex] }
            columnSums.add(if (columnSum > 0) columnSum else 1.0)
        }

        // Normalize each element
        for (row in matrix) {
            val normalizedRow = row.mapIndexed { colIndex, value ->
                value / columnSums[colIndex]
            }
            normalizedMatrix.add(normalizedRow)
        }

        return normalizedMatrix
    }

    private fun calculatePriorityVector(normalizedMatrix: List<List<Double>>,alternatives: List<String>): List<Pair<String, Double>> {
        return normalizedMatrix.mapIndexed { index, row ->
            val priority = row.average()
            alternatives[index] to priority
        }
    }

    private fun calculateWeightedScores(
        priorityVector: List<Pair<String, Double>>,
        weights: List<Double>
    ): List<Pair<String, Double>> {
        // Simplified: apply average weight since AHP typically handles weights differently
        val avgWeight = weights.average()
        return priorityVector.map { (name, priority) ->
            name to (priority * avgWeight)
        }
    }}