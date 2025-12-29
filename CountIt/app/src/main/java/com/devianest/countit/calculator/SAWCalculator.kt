package com.devianest.countit.calculator

import com.devianest.countit.model.*

class SAWCalculator : SPKCalculator {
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
                name = "Matriks Keputusan Awal",
                title = "Langkah 1: Matriks Keputusan Awal",
                description = "Matriks awal yang berisi nilai setiap alternatif terhadap kriteria",
                matrix = matrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "Data input yang akan diproses dengan metode SAW"
            )
        )

        // Step 2: Normalization
        val normalizedMatrix = normalizeMatrix(matrix, criteriaTypes)
        steps.add(
            CalculationStep(
                stepNumber = 2,
                name = "Matriks Normalisasi",
                title = "Langkah 2: Normalisasi",
                description = "Matriks yang telah dinormalisasi menggunakan rumus SAW",
                matrix = normalizedMatrix,
                columnHeaders = criteria,
                rowHeaders = alternatives,
                explanation = "Normalisasi untuk benefit: rij = xij/max(xij), untuk cost: rij = min(xij)/xij"
            )
        )

        // Step 3: Weighted Matrix
        val weightedMatrix = applyWeights(normalizedMatrix, weights)
        steps.add(
            CalculationStep(
                stepNumber = 3,
                name = "Matriks Terbobot",
                title = "Langkah 3: Penerapan Bobot",
                description = "Matriks normalisasi dikalikan dengan bobot masing-masing kriteria",
                matrix = weightedMatrix,
                columnHeaders = criteria.mapIndexed { i, name -> "$name (w=${weights[i]})" },
                rowHeaders = alternatives,
                explanation = "Setiap nilai normalisasi dikalikan dengan bobot kriteria"
            )
        )

        // Step 4: Final Scores
        val finalScores = calculateFinalScores(weightedMatrix, alternatives)
        val finalScoreMatrix = finalScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Nilai Preferensi",
                title = "Langkah 4: Perhitungan Nilai Preferensi",
                description = "Hasil penjumlahan nilai terbobot untuk setiap alternatif",
                matrix = finalScoreMatrix,
                columnHeaders = listOf("Nilai Preferensi"),
                rowHeaders = alternatives,
                explanation = "Nilai preferensi Vi = ∑(wj × rij) untuk setiap alternatif"
            )
        )

        // Ranking
        val ranking = finalScores.sortedByDescending { it.second }

        // Generate conclusion with manual example
        val conclusion = generateConclusion(ranking, alternatives.size, matrix, normalizedMatrix, weights, criteriaTypes)

        return CalculationResult(
            method = SPKMethod.SAW,
            steps = steps,
            ranking = ranking,
            conclusion = conclusion
        )
    }

    private fun generateConclusion(
        ranking: List<Pair<String, Double>>,
        totalAlternatives: Int,
        originalMatrix: List<List<Double>>,
        normalizedMatrix: List<List<Double>>,
        weights: List<Double>,
        criteriaTypes: List<CriteriaType>
    ): String {
        val best = ranking.first()
        val worst = ranking.last()

        return buildString {
            appendLine("📊 HASIL ANALISIS METODE SAW")
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine()
            appendLine("🏆 ALTERNATIF TERBAIK:")
            appendLine("   ${best.first}")
            appendLine("   Nilai: ${String.format("%.4f", best.second)}")
            appendLine()

            if (totalAlternatives > 1) {
                appendLine("📉 Alternatif Terburuk:")
                appendLine("   ${worst.first}")
                appendLine("   Nilai: ${String.format("%.4f", worst.second)}")
                appendLine()
            }

            appendLine("🎯 PERINGKAT LENGKAP:")
            ranking.forEachIndexed { index, (alt, score) ->
                val medal = when (index) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> "  "
                }
                appendLine("   $medal ${index + 1}. $alt - ${String.format("%.4f", score)}")
            }
            appendLine()
            appendLine("💡 KESIMPULAN:")
            appendLine("   Berdasarkan metode SAW (Simple Additive Weighting),")
            appendLine("   alternatif '${best.first}' merupakan pilihan terbaik")
            appendLine("   dengan mempertimbangkan semua kriteria dan bobot")
            appendLine("   yang telah ditentukan.")
            appendLine()
            appendLine("📖 CARA KERJA METODE SAW:")
            appendLine("   1. Normalisasi nilai (benefit: xij/max, cost: min/xij)")
            appendLine("   2. Kalikan nilai normalisasi dengan bobot kriteria")
            appendLine("   3. Jumlahkan semua nilai terbobot")
            appendLine("   4. Alternatif dengan nilai tertinggi = terbaik")
            appendLine()
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine()
            appendLine("📝 CONTOH PERHITUNGAN MANUAL (SAW):")
            appendLine()

            // Ambil contoh perhitungan dari alternatif pertama
            if (originalMatrix.isNotEmpty() && normalizedMatrix.isNotEmpty()) {
                val exampleAlt = ranking.first().first
                val exampleIndex = ranking.indexOfFirst { it.first == exampleAlt }

                if (exampleIndex >= 0 && exampleIndex < originalMatrix.size) {
                    appendLine("Contoh untuk: $exampleAlt")
                    appendLine()

                    // 1. Normalisasi
                    appendLine("1️⃣ NORMALISASI:")
                    originalMatrix[exampleIndex].forEachIndexed { colIndex, value ->
                        val normalized = normalizedMatrix[exampleIndex][colIndex]
                        val type = if (criteriaTypes[colIndex] == CriteriaType.BENEFIT) "benefit" else "cost"

                        if (criteriaTypes[colIndex] == CriteriaType.BENEFIT) {
                            val maxVal = originalMatrix.maxOf { it[colIndex] }
                            appendLine("   Kriteria ${colIndex + 1} ($type): rij = $value / $maxVal = ${String.format("%.4f", normalized)}")
                        } else {
                            val minVal = originalMatrix.minOf { it[colIndex] }
                            appendLine("   Kriteria ${colIndex + 1} ($type): rij = $minVal / $value = ${String.format("%.4f", normalized)}")
                        }
                    }
                    appendLine()

                    // 2. Perkalian bobot
                    appendLine("2️⃣ PERKALIAN DENGAN BOBOT:")
                    var calculation = "   Vi = "
                    val terms = mutableListOf<String>()
                    normalizedMatrix[exampleIndex].forEachIndexed { colIndex, normalized ->
                        val weighted = normalized * weights[colIndex]
                        terms.add("(${String.format("%.4f", normalized)} × ${weights[colIndex]})")
                    }
                    calculation += terms.joinToString(" + ")
                    appendLine(calculation)
                    appendLine()

                    // 3. Hasil akhir
                    appendLine("3️⃣ HASIL AKHIR:")
                    val finalScore = ranking.first { it.first == exampleAlt }.second
                    appendLine("   Vi = ${String.format("%.4f", finalScore)}")
                    appendLine()
                    appendLine("✅ Semakin tinggi nilai Vi, semakin baik alternatif tersebut.")
                }
            }
        }
    }

    private fun normalizeMatrix(matrix: List<List<Double>>, criteriaTypes: List<CriteriaType>): List<List<Double>> {
        val normalizedMatrix = mutableListOf<List<Double>>()

        for (row in matrix) {
            val normalizedRow = mutableListOf<Double>()
            for (colIndex in row.indices) {
                val columnValues = matrix.map { it[colIndex] }
                val normalizedValue = when (criteriaTypes[colIndex]) {
                    CriteriaType.BENEFIT -> {
                        val maxValue = columnValues.maxOrNull() ?: 1.0
                        if (maxValue != 0.0) row[colIndex] / maxValue else 0.0
                    }
                    CriteriaType.COST -> {
                        val minValue = columnValues.minOrNull() ?: 1.0
                        if (row[colIndex] != 0.0) minValue / row[colIndex] else 0.0
                    }
                }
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

    private fun calculateFinalScores(weightedMatrix: List<List<Double>>, alternatives: List<String>): List<Pair<String, Double>> {
        return weightedMatrix.mapIndexed { index, row ->
            alternatives[index] to row.sum()
        }
    }
}