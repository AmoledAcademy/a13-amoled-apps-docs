package com.devianest.countit.model

data class AlternativeResult(
    val alternativeId: String,
    val alternativeName: String,
    val score: Double,
    val rank: Int
)