// ELECTRECalculator.kt
package com.devianest.countit.calculator

import com.devianest.countit.model.*

class ELECTRECalculator : SPKCalculator {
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
                explanation = "Data input untuk perhitungan ELECTRE"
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
                explanation = "yij = wj × rij"
            )
        )

        // Step 4: Concordance Matrix
        val concordanceMatrix = calculateConcordanceMatrix(weightedMatrix, weights, criteriaTypes)
        steps.add(
            CalculationStep(
                stepNumber = 4,
                name = "Matriks Concordance",
                title = "Langkah 4: Matriks Concordance",
                description = "Indeks concordance untuk setiap pasangan alternatif",
                matrix = concordanceMatrix,
                columnHeaders = alternatives,
                rowHeaders = alternatives,
                explanation = "C(a,b) = Σwj untuk j dimana aj ≥ bj"
            )
        )

        // Step 5: Discordance Matrix
        val discordanceMatrix = calculateDiscordanceMatrix(weightedMatrix)
        steps.add(
            CalculationStep(
                stepNumber = 5,
                name = "Matriks Discordance",
                title = "Langkah 5: Matriks Discordance",
                description = "Indeks discordance untuk setiap pasangan alternatif",
                matrix = discordanceMatrix,
                columnHeaders = alternatives,
                rowHeaders = alternatives,
                explanation = "D(a,b) = max|aj-bj| / max|ai-bi| untuk semua i"
            )
        )

        // Step 6: Final Ranking
        val finalScores = calculateELECTREScores(concordanceMatrix, discordanceMatrix, alternatives)
        val scoreMatrix = finalScores.map { listOf(it.second) }
        steps.add(
            CalculationStep(
                stepNumber = 6,
                name = "Skor ELECTRE",
                title = "Langkah 6: Perhitungan Skor Akhir",
                description = "Skor berdasarkan dominasi dari matriks concordance dan discordance",
                matrix = scoreMatrix,
                columnHeaders = listOf("Skor ELECTRE"),
                rowHeaders = alternatives,
                explanation = "Skor = jumlah dominasi - jumlah didominasi (dinormalisasi)"
            )
        )

        val ranking = finalScores.sortedByDescending { it.second }

        // Build detailed conclusion
        val bestAlternative = ranking.first()
        val totalWeight = weights.sum()

        val conclusion = buildString {
            appendLine("HASIL ANALISIS METODE ELECTRE")
            appendLine("=" .repeat(50))
            appendLine()
            appendLine("Alternatif Terbaik: ${bestAlternative.first}")
            appendLine("Skor Dominasi: ${String.format("%.4f", bestAlternative.second)}")
            appendLine()
            appendLine("Peringkat Lengkap:")
            ranking.forEachIndexed { index, (name, score) ->
                appendLine("${index + 1}. $name - Skor: ${String.format("%.4f", score)}")
            }
            appendLine()
            appendLine("Interpretasi:")
            appendLine("- Skor positif menunjukkan alternatif mendominasi alternatif lain")
            appendLine("- Semakin tinggi skor, semakin baik performa alternatif")
            appendLine("- Total bobot kriteria: ${String.format("%.2f", totalWeight)}")
            appendLine()
            appendLine("Kesimpulan:")
            appendLine("Berdasarkan metode ELECTRE dengan analisis concordance dan discordance,")
            appendLine("alternatif '${bestAlternative.first}' merupakan pilihan terbaik dengan")
            appendLine("skor dominasi tertinggi sebesar ${String.format("%.4f", bestAlternative.second)}.")
        }

        return CalculationResult(
            method = SPKMethod.ELECTRE,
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
                    matrix[rowIndex][colIndex] / kotlin.math.sqrt(columnSum)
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

    private fun calculateConcordanceMatrix(
        matrix: List<List<Double>>,
        weights: List<Double>,
        criteriaTypes: List<CriteriaType>
    ): List<List<Double>> {
        val n = matrix.size
        val concordanceMatrix = MutableList(n) { MutableList(n) { 0.0 } }

        for (i in 0 until n) {
            for (j in 0 until n) {
                if (i != j) {
                    var concordanceSum = 0.0
                    for (k in matrix[i].indices) {
                        val iValue = matrix[i][k]
                        val jValue = matrix[j][k]

                        val dominates = when (criteriaTypes[k]) {
                            CriteriaType.BENEFIT -> iValue >= jValue
                            CriteriaType.COST -> iValue <= jValue
                        }

                        if (dominates) {
                            concordanceSum += weights[k]
                        }
                    }
                    concordanceMatrix[i][j] = concordanceSum
                }
            }
        }
        return concordanceMatrix
    }

    private fun calculateDiscordanceMatrix(matrix: List<List<Double>>): List<List<Double>> {
        val n = matrix.size
        val discordanceMatrix = MutableList(n) { MutableList(n) { 0.0 } }

        for (i in 0 until n) {
            for (j in 0 until n) {
                if (i != j) {
                    val maxDiff = matrix[i].indices.maxOfOrNull { k ->
                        kotlin.math.abs(matrix[i][k] - matrix[j][k])
                    } ?: 0.0

                    val maxOverall = matrix.indices.maxOfOrNull { row1 ->
                        matrix.indices.maxOfOrNull { row2 ->
                            if (row1 != row2) {
                                matrix[row1].indices.maxOfOrNull { col ->
                                    kotlin.math.abs(matrix[row1][col] - matrix[row2][col])
                                } ?: 0.0
                            } else 0.0
                        } ?: 0.0
                    } ?: 1.0

                    discordanceMatrix[i][j] = if (maxOverall > 0) maxDiff / maxOverall else 0.0
                }
            }
        }
        return discordanceMatrix
    }

    private fun calculateELECTREScores(
        concordanceMatrix: List<List<Double>>,
        discordanceMatrix: List<List<Double>>,
        alternatives: List<String>
    ): List<Pair<String, Double>> {
        val n = alternatives.size
        val scores = MutableList(n) { 0.0 }

        // Hitung threshold dinamis dari data
        val allConcordance = concordanceMatrix.flatMapIndexed { i, row ->
            row.filterIndexed { j, _ -> i != j }
        }
        val avgConcordance = if (allConcordance.isNotEmpty()) allConcordance.average() else 0.5
        val concordanceThreshold = avgConcordance * 0.7 // 70% dari rata-rata

        val allDiscordance = discordanceMatrix.flatMapIndexed { i, row ->
            row.filterIndexed { j, _ -> i != j }
        }
        val avgDiscordance = if (allDiscordance.isNotEmpty()) allDiscordance.average() else 0.5
        val discordanceThreshold = avgDiscordance * 1.3 // 130% dari rata-rata

        // Hitung skor dominasi
        for (i in 0 until n) {
            for (j in 0 until n) {
                if (i != j) {
                    val concordance = concordanceMatrix[i][j]
                    val discordance = discordanceMatrix[i][j]

                    // Alternatif i mendominasi j jika:
                    // - concordance tinggi (setuju dalam banyak kriteria)
                    // - discordance rendah (perbedaan tidak terlalu besar)
                    if (concordance >= concordanceThreshold && discordance <= discordanceThreshold) {
                        scores[i] += 1.0  // i mendominasi j
                        scores[j] -= 0.5  // j didominasi oleh i
                    }
                }
            }
        }

        // Normalisasi skor agar tidak ada nilai negatif
        val minScore = scores.minOrNull() ?: 0.0
        if (minScore < 0) {
            for (i in scores.indices) {
                scores[i] = scores[i] - minScore // Shift ke nilai positif
            }
        }

        // Jika semua skor masih 0, gunakan concordance sebagai fallback
        if (scores.all { it == 0.0 }) {
            for (i in 0 until n) {
                // Gunakan total concordance sebagai skor
                scores[i] = concordanceMatrix[i].sum() - concordanceMatrix[i][i]
            }
        }

        return alternatives.mapIndexed { index, name ->
            name to scores[index]
        }
    }
}