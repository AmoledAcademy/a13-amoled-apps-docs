package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.pow

class WPCalculator : SPKCalculator {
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
                explanation = "Data input untuk perhitungan Weighted Product"
            )
        )

        // Step 2: Weight Adjustment
        val adjustedWeights = adjustWeights(weights, criteriaTypes)
        val weightMatrix = listOf(adjustedWeights)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Penyesuaian Bobot",
                title = "Langkah 2: Penyesuaian Bobot Kriteria",
                description = "Bobot untuk kriteria cost dibuat negatif",
                matrix = weightMatrix,
                columnHeaders = criteria,
                rowHeaders = listOf("Bobot Disesuaikan"),
                explanation = "Untuk kriteria cost: wj = -wj"
            )
        )

        // Step 3: Calculate S values
        val sValues = calculateSValues(matrix, adjustedWeights, alternatives)
        val sMatrix = sValues.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Nilai S",
                title = "Langkah 3: Perhitungan Nilai S",
                description = "Nilai S untuk setiap alternatif menggunakan perkalian berbobot",
                matrix = sMatrix,
                columnHeaders = listOf("Nilai S"),
                rowHeaders = alternatives,
                explanation = "Si = ∏(xij^wj) untuk semua j"
            )
        )

        // Step 4: Calculate V values (relative preference)
        val totalS = sValues.sumOf { it.second }
        val finalScores = sValues.map { (name, s) ->
            name to (s / totalS)
        }
        val vMatrix = finalScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Nilai V",
                title = "Langkah 4: Perhitungan Nilai V (Preferensi Relatif)",
                description = "Nilai preferensi relatif untuk setiap alternatif",
                matrix = vMatrix,
                columnHeaders = listOf("Nilai V"),
                rowHeaders = alternatives,
                explanation = "Vi = Si / ΣSi"
            )
        )

        val ranking = finalScores.sortedByDescending { it.second }
        val conclusion = "Berdasarkan metode Weighted Product, alternatif terbaik adalah '${ranking.first().first}' " +
                "dengan nilai preferensi ${String.format("%.4f", ranking.first().second)}"

        return CalculationResult(
            method = SPKMethod.WP,
            steps = steps,
            ranking = ranking,
            conclusion = conclusion
        )
    }

    private fun adjustWeights(weights: List<Double>, criteriaTypes: List<CriteriaType>): List<Double> {
        return weights.mapIndexed { index, weight ->
            when (criteriaTypes[index]) {
                CriteriaType.BENEFIT -> weight
                CriteriaType.COST -> -weight
            }
        }
    }

    private fun calculateSValues(matrix: List<List<Double>>, weights: List<Double>, alternatives: List<String>): List<Pair<String, Double>> {
        return matrix.mapIndexed { index, row ->
            val s = row.mapIndexed { colIndex, value ->
                if (value > 0) value.pow(weights[colIndex]) else 0.0
            }.reduce { acc, value -> acc * value }
            alternatives[index] to s
        }
    }
}