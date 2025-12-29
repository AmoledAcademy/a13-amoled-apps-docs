package com.devianest.countit.model

// Di com.devianest.countit.model
data class ProjectUiState(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val method: SPKMethod? = null, // Ubah dari DecisionMethod ke SPKMethod
    val categories: List<Category> = emptyList(), // Tambah default value
    val alternatives: List<Alternative> = emptyList(), // Tambah default value
    val matrix: List<List<Double>> = emptyList(), // Tambah default value
    val weights: List<Double> = emptyList(), // Tambah default value
    val results: List<CalculationResult> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isCalculated: Boolean = false
)
