package com.devianest.countit.model

data class CalculationStep(
    val name: String,           // Bukan stepName
    val rowHeaders: List<String> = emptyList(),
    val columnHeaders: List<String> = emptyList(),
    val stepNumber: Int,
    val title: String,
    val description: String,
    val data: Map<String, Any> = emptyMap(),
    val matrix: List<List<Double>> = emptyList(),
    val explanation: String = ""
)
