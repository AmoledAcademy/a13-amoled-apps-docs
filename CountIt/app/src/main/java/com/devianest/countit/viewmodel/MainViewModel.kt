package com.devianest.countit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devianest.countit.model.*
import com.devianest.countit.calculator.SPKCalculatorFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.*
import com.devianest.countit.model.ProjectUiState

import android.content.Context
import android.net.Uri
import android.widget.Toast

import com.devianest.countit.utils.ExcelReader
import kotlinx.coroutines.Dispatchers

import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ProjectUiState())
    val uiState: StateFlow<ProjectUiState> = _uiState.asStateFlow()

    private val _calculationResult = MutableStateFlow<CalculationResult?>(null)
    val calculationResult: StateFlow<CalculationResult?> = _calculationResult.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateMethod(method: SPKMethod) {
        _uiState.value = _uiState.value.copy(method = method)
    }

    fun addCategory(name: String, type: CriteriaType = CriteriaType.BENEFIT) {
        val currentCategories = _uiState.value.categories.toMutableList()
        val newCategory = Category(
            id = UUID.randomUUID().toString(),
            name = name,
            type = type
        )
        currentCategories.add(newCategory)
        _uiState.value = _uiState.value.copy(categories = currentCategories)

        // Update weights when categories change
        initializeWeights()
    }

    fun removeCategory(categoryId: String) {
        val currentCategories = _uiState.value.categories.toMutableList()
        currentCategories.removeAll { it.id == categoryId }
        _uiState.value = _uiState.value.copy(categories = currentCategories)

        // Reset matrix and weights if categories changed
        resetMatrix()
        initializeWeights()
    }

    fun addAlternative(name: String) {
        val currentAlternatives = _uiState.value.alternatives.toMutableList()
        val newAlternative = Alternative(
            id = UUID.randomUUID().toString(),
            name = name
        )
        currentAlternatives.add(newAlternative)
        _uiState.value = _uiState.value.copy(alternatives = currentAlternatives)

        // Update matrix when alternatives change
        updateMatrixDimensions()
    }

    fun removeAlternative(alternativeId: String) {
        val currentAlternatives = _uiState.value.alternatives.toMutableList()
        currentAlternatives.removeAll { it.id == alternativeId }
        _uiState.value = _uiState.value.copy(alternatives = currentAlternatives)

        // Reset matrix if alternatives changed
        updateMatrixDimensions()
    }

    fun updateMatrix(matrix: List<List<Double>>) {
        _uiState.value = _uiState.value.copy(matrix = matrix)
    }

    fun updateWeights(weights: List<Double>) {
        _uiState.value = _uiState.value.copy(weights = weights)
    }

    fun updateMatrixCell(row: Int, col: Int, value: Double) {
        val currentMatrix = _uiState.value.matrix.toMutableList()
        if (row < currentMatrix.size && col < currentMatrix[row].size) {
            val currentRow = currentMatrix[row].toMutableList()
            currentRow[col] = value
            currentMatrix[row] = currentRow
            _uiState.value = _uiState.value.copy(matrix = currentMatrix)
        }
    }

    // New method to update matrix value (referenced in UI)
    fun updateMatrixValue(row: Int, col: Int, value: Double) {
        updateMatrixCell(row, col, value)
    }

    // New method to update single weight (referenced in UI)
    fun updateWeight(index: Int, weight: Double) {
        val currentWeights = _uiState.value.weights.toMutableList()
        if (index < currentWeights.size) {
            currentWeights[index] = weight
            _uiState.value = _uiState.value.copy(weights = currentWeights)
        }
    }

    // New method to normalize weights automatically
    fun normalizeWeights() {
        val currentWeights = _uiState.value.weights
        val sum = currentWeights.sum()
        if (sum > 0) {
            val normalizedWeights = currentWeights.map { it / sum }
            _uiState.value = _uiState.value.copy(weights = normalizedWeights)
        }
    }

    fun initializeMatrix() {
        updateMatrixDimensions()
    }

    private fun updateMatrixDimensions() {
        val rows = _uiState.value.alternatives.size
        val cols = _uiState.value.categories.size

        if (rows > 0 && cols > 0) {
            val currentMatrix = _uiState.value.matrix
            val newMatrix = mutableListOf<List<Double>>()

            // Preserve existing values where possible
            for (r in 0 until rows) {
                val newRow = mutableListOf<Double>()
                for (c in 0 until cols) {
                    val existingValue = if (r < currentMatrix.size && c < currentMatrix[r].size) {
                        currentMatrix[r][c]
                    } else {
                        0.0
                    }
                    newRow.add(existingValue)
                }
                newMatrix.add(newRow)
            }

            _uiState.value = _uiState.value.copy(matrix = newMatrix)
        }
    }

    private fun resetMatrix() {
        _uiState.value = _uiState.value.copy(
            matrix = emptyList(),
            weights = emptyList()
        )
    }

    private fun initializeWeights() {
        val weightsSize = _uiState.value.categories.size
        if (weightsSize > 0) {
            val equalWeight = 1.0 / weightsSize
            val weights = List(weightsSize) { equalWeight }
            _uiState.value = _uiState.value.copy(weights = weights)
        } else {
            _uiState.value = _uiState.value.copy(weights = emptyList())
        }
    }

    // Calculate method referenced in UI
    fun calculate() {
        calculateResult()
    }

    fun calculateResult() {
        val state = _uiState.value

        if (!isDataValid(state)) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val calculator = SPKCalculatorFactory.getCalculator(state.method!!)
                val result = calculator.calculate(
                    alternatives = state.alternatives.map { it.name },
                    criteria = state.categories.map { it.name },
                    matrix = state.matrix,
                    weights = state.weights,
                    criteriaTypes = state.categories.map { it.type }
                )

                // Enhance the result with detailed explanation
                val enhancedResult = createEnhancedCalculationResult(
                    method = state.method,
                    ranking = result.ranking,
                    steps = result.steps
                )

                _calculationResult.value = enhancedResult
            } catch (e: Exception) {
                // Handle error
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun isDataValid(state: ProjectUiState): Boolean {
        return state.title.isNotBlank() &&
                state.method != null &&
                state.categories.isNotEmpty() &&
                state.alternatives.isNotEmpty() &&
                state.matrix.isNotEmpty() &&
                state.weights.isNotEmpty() &&
                state.weights.all { it > 0.0 } &&
                state.matrix.all { row -> row.all { it >= 0.0 } } &&
                Math.abs(state.weights.sum() - 1.0) < 0.001 // Weight sum should be 1.0
    }

    fun resetProject() {
        _uiState.value = ProjectUiState()
        _calculationResult.value = null
    }

    // Import methods
    fun importCategories(categories: List<Category>) {
        _uiState.value = _uiState.value.copy(categories = categories)
        initializeWeights()
        updateMatrixDimensions()
    }

    fun importAlternatives(alternatives: List<Alternative>) {
        _uiState.value = _uiState.value.copy(alternatives = alternatives)
        updateMatrixDimensions()
    }

    fun toggleCriteriaType(categoryId: String) {
        val updatedCategories = _uiState.value.categories.map { category ->
            if (category.id == categoryId) {
                category.copy(
                    type = if (category.type == CriteriaType.BENEFIT) CriteriaType.COST else CriteriaType.BENEFIT
                )
            } else {
                category
            }
        }
        _uiState.value = _uiState.value.copy(categories = updatedCategories)
    }

    // Enhanced calculation result with detailed manual calculation
    // HAPUS 3 METHOD LAMA INI dari MainViewModel:
// - createEnhancedCalculationResult (yang lama)
// - getMethodExplanation
// - getResultInterpretation
//
// GANTI dengan 3 method baru di bawah ini:

    private fun createEnhancedCalculationResult(
        method: SPKMethod,
        ranking: List<Pair<String, Double>>,
        steps: List<CalculationStep>
    ): CalculationResult {
        val conclusion = generateSimpleConclusion(method, ranking)

        return CalculationResult(
            method = method,
            ranking = ranking,
            steps = steps,
            conclusion = conclusion
        )
    }

    private fun generateSimpleConclusion(
        method: SPKMethod,
        ranking: List<Pair<String, Double>>
    ): String {
        if (ranking.isEmpty()) return "Tidak ada hasil yang dapat ditampilkan."

        val best = ranking.first()
        val worst = ranking.last()
        val totalAlternatives = ranking.size

        return buildString {
            appendLine("📊 HASIL ANALISIS METODE ${method.displayName}")
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
            appendLine()

            appendLine("🏆 ALTERNATIF TERBAIK:")
            appendLine("   ${best.first} dengan nilai ${String.format("%.4f", best.second)}")
            appendLine()

            appendLine("🎯 PERINGKAT LENGKAP:")
            ranking.forEachIndexed { index, (alt, score) ->
                val medal = when (index) {
                    0 -> "🥇"
                    1 -> "🥈"
                    2 -> "🥉"
                    else -> "   "
                }
                appendLine("   $medal ${index + 1}. $alt - ${String.format("%.4f", score)}")
            }
            appendLine()

            appendLine("💡 KESIMPULAN:")
            appendLine("   Berdasarkan metode ${method.displayName},")
            appendLine("   alternatif '${best.first}' merupakan pilihan terbaik, dengan mempertimbangkan semua kriteria dan bobot yang telah ditentukan")
            appendLine()

            // Interpretasi perbedaan skor
//            val runnerUp = ranking.getOrNull(1)
//            if (runnerUp != null) {
//                val scoreDiff = best.second - runnerUp.second
//                val diffThreshold = if (method == SPKMethod.TOPSIS || method == SPKMethod.VIKOR) 0.05 else 0.1
//                appendLine("📈 INTERPRETASI:")
//                when {
//                    scoreDiff > diffThreshold -> appendLine("   ✅ ${best.first} memiliki keunggulan yang SIGNIFIKAN")
//                    scoreDiff > diffThreshold / 2 -> appendLine("   ⚠️ ${best.first} SEDIKIT LEBIH UNGGUL")
//                    else -> appendLine("   ⚖️ Hasil SANGAT KETAT, pertimbangkan faktor lainnya")
//                }
//                appendLine()
//            }

            appendLine("📖 CARA KERJA METODE ${method.displayName}:")
            appendLine(getMethodSimpleExplanation(method))
            appendLine()
            appendLine("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        }
    }

    private fun getMethodSimpleExplanation(method: SPKMethod): String {
        return when (method) {
            SPKMethod.SAW -> """
   1. Normalisasi nilai
   2. Kalikan nilai normalisasi dengan bobot kriteria
   3. Jumlahkan semua nilai terbobot
   4. Alternatif dengan nilai tertinggi = terbaik
        """.trimIndent()

            SPKMethod.TOPSIS -> """
   1. Normalisasi matriks keputusan (vector normalization)
   2. Kalikan dengan bobot, buat weighted matrix
   3. Tentukan solusi ideal positif (A+) & negatif (A-)
   4. Hitung jarak Euclidean ke A+ dan A-
   5. Hitung closeness coefficient: C = D-/(D+ + D-)
   6. Nilai mendekati 1.0 = alternatif terbaik
        """.trimIndent()

            SPKMethod.WP -> """
   1. Perbaiki bobot: wj = Wj / ΣWj (benefit: +, cost: -)
   2. Pangkatkan setiap nilai dengan bobot: xij^wj
   3. Kalikan semua hasil perpangkatan per alternatif
   4. Hitung vektor S untuk setiap alternatif
   5. Alternatif dengan nilai S tertinggi = terbaik
        """.trimIndent()

            SPKMethod.AHP -> """
   1. Buat matriks perbandingan berpasangan
   2. Hitung eigenvalue dan eigenvector
   3. Normalisasi eigenvector untuk bobot kriteria
   4. Cek consistency ratio (CR < 0.1 = konsisten)
   5. Kalikan bobot dengan nilai alternatif
   6. Alternatif dengan skor tertinggi = terbaik
        """.trimIndent()

            SPKMethod.ELECTRE -> """
   1. Normalisasi matriks keputusan
   2. Buat weighted normalized matrix
   3. Tentukan concordance & discordance set
   4. Hitung concordance & discordance index
   5. Tentukan threshold dan dominance matrix
   6. Eliminasi alternatif yang terdominasi
   7. Alternatif yang tidak terdominasi = terbaik
        """.trimIndent()

            SPKMethod.PROMETHEE -> """
   1. Tentukan fungsi preferensi untuk tiap kriteria
   2. Hitung preference degree antar alternatif
   3. Hitung aggregate preference index
   4. Hitung leaving flow (φ+): outranking strength
   5. Hitung entering flow (φ-): outranked degree
   6. Hitung net flow (φ): φ+ - φ-
   7. Alternatif dengan φ tertinggi = terbaik
        """.trimIndent()

            SPKMethod.VIKOR -> """
   1. Tentukan nilai terbaik (f*) dan terburuk (f-) per kriteria
   2. Hitung S (group utility) dan R (individual regret)
   3. Hitung VIKOR index: Q = v(S-S*)/(S--S*) + (1-v)(R-R*)/(R--R*)
   4. Ranking berdasarkan S, R, dan Q
   5. Cek acceptable advantage dan stability
   6. Alternatif dengan Q terkecil = terbaik
        """.trimIndent()

            SPKMethod.MOORA -> """
   1. Normalisasi matriks: xij / √(Σxij²)
   2. Kalikan dengan bobot kriteria
   3. Untuk benefit: jumlahkan nilai positif
   4. Untuk cost: jumlahkan nilai negatif
   5. Hitung Yi = Σ(benefit) - Σ(cost)
   6. Alternatif dengan Yi tertinggi = terbaik
        """.trimIndent()

            else -> "   Metode ${method.displayName} sedang dalam pengembangan."
        }
    }

    private fun getResultInterpretation(ranking: List<Pair<String, Double>>): String {
        if (ranking.isEmpty()) return "Tidak ada hasil yang dapat diinterpretasi."

        val winner = ranking[0]
        val runnerUp = ranking.getOrNull(1)
        val scoreDiff = runnerUp?.let { winner.second - it.second } ?: 0.0

        return when {
            scoreDiff > 0.1 -> "Hasil menunjukkan ${winner.first} memiliki keunggulan yang signifikan dibanding alternatif lain."
            scoreDiff > 0.05 -> "Hasil menunjukkan ${winner.first} sedikit lebih unggul dari alternatif lain."
            else -> "Hasil sangat ketat antara beberapa alternatif teratas, pertimbangkan faktor kualitatif lainnya."
        }
    }

    // Method to generate sample data for testing
    fun loadSampleData() {
        val sampleCategories = listOf(
            Category("1", "Harga", CriteriaType.COST),
            Category("2", "Kualitas", CriteriaType.BENEFIT),
            Category("3", "Pelayanan", CriteriaType.BENEFIT),
            Category("4", "Lokasi", CriteriaType.BENEFIT)
        )

        val sampleAlternatives = listOf(
            Alternative("1", "Alternatif A"),
            Alternative("2", "Alternatif B"),
            Alternative("3", "Alternatif C")
        )

        val sampleMatrix = listOf(
            listOf(100000.0, 8.0, 7.0, 8.5),
            listOf(80000.0, 9.0, 8.5, 7.0),
            listOf(120000.0, 7.5, 9.0, 8.0)
        )

        val sampleWeights = listOf(0.3, 0.3, 0.2, 0.2)

        _uiState.value = _uiState.value.copy(
            title = "Project Contoh",
            method = SPKMethod.SAW,
            categories = sampleCategories,
            alternatives = sampleAlternatives,
            matrix = sampleMatrix,
            weights = sampleWeights
        )
    }

    fun importMatrixFromExcel(context: Context, uri: Uri): Boolean {
        var success = false
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    ExcelReader.readMatrixFromExcel(context, uri)
                }

                result?.let { (importedCategories, importedAlternatives, importedMatrix) ->
                    val currentState = _uiState.value

                    // Validate matrix dimensions match current criteria count
                    if (importedMatrix.isNotEmpty() &&
                        importedCategories.size == currentState.categories.size) {

                        // Update alternatives dengan nama dari Excel
                        val updatedAlternatives = importedAlternatives.map { importedAlt ->
                            com.devianest.countit.model.Alternative( // Sesuaikan dengan package data model Anda
                                id = importedAlt.id,
                                name = importedAlt.name
                            )
                        }

                        // Update UI state dengan data dari Excel
                        _uiState.value = currentState.copy(
                            alternatives = updatedAlternatives,
                            matrix = importedMatrix
                        )

                        Toast.makeText(context, "✅ Data berhasil diimpor dari Excel!", Toast.LENGTH_LONG).show()
                        success = true

                    } else {
                        val expectedCriteria = currentState.categories.size
                        val foundCriteria = importedCategories.size
                        Toast.makeText(
                            context,
                            "❌ Jumlah kriteria tidak sesuai!\nExpected: $expectedCriteria, Found: $foundCriteria",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } ?: run {
                    Toast.makeText(context, "❌ Gagal membaca file Excel. Pastikan format benar.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "❌ Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
        return success
    }

    fun downloadExcelTemplate(context: Context) {
        viewModelScope.launch {
            try {
                // Implementasi download template jika ExcelExporter sudah ada
                // Atau bisa menggunakan existing ExcelExporter
                Toast.makeText(context, "📊 Fitur download template sedang dikembangkan", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "❌ Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun clearMatrix() {
        val currentState = _uiState.value
        val emptyMatrix = List(currentState.alternatives.size) {
            List(currentState.categories.size) { 0.0 }
        }
        _uiState.value = currentState.copy(matrix = emptyMatrix)
    }
}

