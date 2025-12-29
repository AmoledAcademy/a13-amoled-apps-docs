package com.devianest.countit.model

data class CalculationResult(
    val method: SPKMethod,
    val ranking: List<Pair<String, Double>>, // Pair<AlternativeName, Score>
    val steps: List<CalculationStep>,
    val conclusion: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
