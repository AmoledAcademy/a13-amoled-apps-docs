package com.devianest.countit.model

data class ProjectBackup(
    val title: String,
    val method: String?, // Keep as String for serialization
    val categories: List<Category>,
    val alternatives: List<Alternative>,
    val matrix: List<List<Double>>,
    val weights: List<Double>,
    val timestamp: Long

)