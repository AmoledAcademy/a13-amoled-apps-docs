// PROMETHEECalculator.kt
package com.devianest.countit.calculator

import com.devianest.countit.model.*
import kotlin.math.*

class PROMETHEECalculator : SPKCalculator {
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
                explanation = "Data input untuk perhitungan PROMETHEE"
            )
        )

        // Step 2: Preference Functions (simplified - using linear function)
        val preferenceMatrix = calculatePreferenceMatrix(matrix, criteriaTypes)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Fungsi Preferensi",
                title = "Langkah 2: Perhitungan Fungsi Preferensi",
                description = "Fungsi preferensi antar alternatif menggunakan fungsi linear",
                matrix = preferenceMatrix,
                columnHeaders = alternatives,
                rowHeaders = alternatives,
                explanation = "P(a,b) = fungsi preferensi alternatif a terhadap b"
            )
        )

        // Step 3: Weighted Preference Matrix
        val weightedPreferenceMatrix = applyWeightsToPreference(preferenceMatrix, weights, matrix[0].size)
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Preferensi Terbobot",
                title = "Langkah 3: Matriks Preferensi Terbobot",
                description = "Matriks preferensi dikalikan dengan bobot kriteria",
                matrix = weightedPreferenceMatrix,
                columnHeaders = alternatives,
                rowHeaders = alternatives,
                explanation = "π(a,b) = Σ[wj × Pj(a,b)]"
            )
        )

        // Step 4: Positive and Negative Flows
        val (positiveFlows, negativeFlows) = calculateFlows(weightedPreferenceMatrix, alternatives)
        val flowMatrix = alternatives.indices.map { i ->
            listOf(positiveFlows[i].second, negativeFlows[i].second)
        }
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Aliran Positif dan Negatif",
                title = "Langkah 4: Perhitungan Positive dan Negative Flows",
                description = "Φ+ (outgoing flow) dan Φ- (incoming flow) untuk setiap alternatif",
                matrix = flowMatrix,
                columnHeaders = listOf("Φ+ (Positive Flow)", "Φ- (Negative Flow)"),
                rowHeaders = alternatives,
                explanation = "Φ+(a) = Σπ(a,x), Φ-(a) = Σπ(x,a)"
            )
        )

        // Step 5: Net Flows (PROMETHEE II)
        val netFlows = calculateNetFlows(positiveFlows, negativeFlows)
        val netFlowMatrix = netFlows.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 5,
                name = "Net Flow",
                title = "Langkah 5: Perhitungan Net Flow (PROMETHEE II)",
                description = "Net flow untuk ranking akhir alternatif",
                matrix = netFlowMatrix,
                columnHeaders = listOf("Φ (Net Flow)"),
                rowHeaders = alternatives,
                explanation = "Φ(a) = Φ+(a) - Φ-(a)"
            )
        )

        val ranking = netFlows.sortedByDescending { it.second }
        val conclusion = "Berdasarkan metode PROMETHEE II, alternatif terbaik adalah '${ranking.first().first}' " +
                "dengan net flow = ${String.format("%.4f", ranking.first().second)}"

        return CalculationResult(
            method = SPKMethod.PROMETHEE,
            steps = steps,
            ranking = ranking,
            conclusion = conclusion
        )
    }

    private fun calculatePreferenceMatrix(
        matrix: List<List<Double>>,
        criteriaTypes: List<CriteriaType>
    ): List<List<Double>> {
        val n = matrix.size
        val preferenceMatrix = MutableList(n) { MutableList(n) { 0.0 } }

        for (i in 0 until n) {
            for (j in 0 until n) {
                if (i != j) {
                    var totalPreference = 0.0

                    for (k in matrix[i].indices) {
                        val diff = when (criteriaTypes[k]) {
                            CriteriaType.BENEFIT -> matrix[i][k] - matrix[j][k]
                            CriteriaType.COST -> matrix[j][k] - matrix[i][k]
                        }

                        // Simple linear preference function
                        val preference = maxOf(0.0, diff) // Linear function with threshold = 0
                        totalPreference += preference
                    }

                    preferenceMatrix[i][j] = totalPreference / matrix[i].size
                }
            }
        }

        return preferenceMatrix
    }

    private fun applyWeightsToPreference(
        preferenceMatrix: List<List<Double>>,
        weights: List<Double>,
        criteriaCount: Int
    ): List<List<Double>> {
        // Simplified: apply average weight to preference matrix
        val avgWeight = weights.average()
        return preferenceMatrix.map { row ->
            row.map { it * avgWeight }
        }
    }

    private fun calculateFlows(
        preferenceMatrix: List<List<Double>>,
        alternatives: List<String>
    ): Pair<List<Pair<String, Double>>, List<Pair<String, Double>>> {
        val n = alternatives.size
        val positiveFlows = mutableListOf<Pair<String, Double>>()
        val negativeFlows = mutableListOf<Pair<String, Double>>()

        for (i in 0 until n) {
            // Positive flow: outgoing flow
            val positiveFlow = preferenceMatrix[i].sum() / (n - 1)
            positiveFlows.add(alternatives[i] to positiveFlow)

            // Negative flow: incoming flow
            val negativeFlow = preferenceMatrix.indices.sumOf { j ->
                preferenceMatrix[j][i]
            } / (n - 1)
            negativeFlows.add(alternatives[i] to negativeFlow)
        }

        return Pair(positiveFlows, negativeFlows)
    }

    private fun calculateNetFlows(
        positiveFlows: List<Pair<String, Double>>,
        negativeFlows: List<Pair<String, Double>>
    ): List<Pair<String, Double>> {
        return positiveFlows.mapIndexed { index, (name, posFlow) ->
            val negFlow = negativeFlows[index].second
            name to (posFlow - negFlow)
        }
    }
}