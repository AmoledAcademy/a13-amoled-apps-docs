package com.devianest.countit.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class SPKMethodInfo(
    val method: String,
    val fullName: String,
    val icon: ImageVector,
    val description: String,
    val bestFor: String,
    val color: androidx.compose.ui.graphics.Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnSPKScreen(
    navController: NavController
) {
    val spkMethods = listOf(
        SPKMethodInfo(
            method = "SAW",
            fullName = "Simple Additive Weighting",
            icon = Icons.Default.Star,
            description = "Metode penjumlahan terbobot sederhana",
            bestFor = "Keputusan dengan kriteria yang dapat dikuantifikasi",
            color = androidx.compose.ui.graphics.Color(0xFF4CAF50)
        ),
        SPKMethodInfo(
            method = "WP",
            fullName = "Weighted Product",
            icon = Icons.Default.Star,
            description = "Metode perkalian terbobot",
            bestFor = "Evaluasi alternatif dengan perkalian",
            color = androidx.compose.ui.graphics.Color(0xFF2196F3)
        ),
        SPKMethodInfo(
            method = "TOPSIS",
            fullName = "Technique for Order Preference by Similarity to Ideal Solution",
            icon = Icons.Default.Star,
            description = "Metode yang memilih alternatif terbaik berdasarkan jarak terdekat dengan solusi ideal",
            bestFor = "Masalah dengan banyak kriteria yang bertentangan",
            color = androidx.compose.ui.graphics.Color(0xFF9C27B0)
        ),
        SPKMethodInfo(
            method = "AHP",
            fullName = "Analytical Hierarchy Process",
            icon = Icons.Default.Star,
            description = "Metode hierarki untuk pengambilan keputusan kompleks",
            bestFor = "Keputusan kompleks dengan banyak level kriteria",
            color = androidx.compose.ui.graphics.Color(0xFFFF9800)
        ),
        SPKMethodInfo(
            method = "ELECTRE",
            fullName = "Elimination and Choice Expressing Reality",
            icon = Icons.Default.Star,
            description = "Metode eliminasi dan pilihan berdasarkan realitas",
            bestFor = "Masalah dengan ketidakpastian dan kriteria yang sulit dibandingkan",
            color = androidx.compose.ui.graphics.Color(0xFFE91E63)
        ),
        SPKMethodInfo(
            method = "PROMETHEE",
            fullName = "Preference Ranking Organization Method for Enrichment Evaluation",
            icon = Icons.Default.Star,
            description = "Metode perangkingan berdasarkan preferensi",
            bestFor = "Evaluasi dengan fungsi preferensi yang kompleks",
            color = androidx.compose.ui.graphics.Color(0xFF00BCD4)
        ),
        SPKMethodInfo(
            method = "MOORA",
            fullName = "Multi-Objective Optimization by Ratio Analysis",
            icon = Icons.Default.Star,
            description = "Optimisasi multi-objektif dengan analisis rasio",
            bestFor = "Optimisasi dengan multiple objektif",
            color = androidx.compose.ui.graphics.Color(0xFF795548)
        ),
        SPKMethodInfo(
            method = "VIKOR",
            fullName = "VIse Kriterijumska Optimizacija I Kompromisno Resenje",
            icon = Icons.Default.Star,
            description = "Metode optimisasi dengan solusi kompromi",
            bestFor = "Mencari solusi kompromi yang optimal",
            color = androidx.compose.ui.graphics.Color(0xFF607D8B)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Belajar Metode SPK",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Pilih Metode SPK",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Pelajari teori, rumus, dan implementasi setiap metode",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Methods Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(spkMethods) { methodInfo ->
                    SPKMethodCard(
                        methodInfo = methodInfo,
                        onClick = {
                            navController.navigate("method_detail/${methodInfo.method}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SPKMethodCard(
    methodInfo: SPKMethodInfo,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        onClick = onClick,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = methodInfo.color.copy(alpha = 0.1f)
        ),
        border = BorderStroke(4.dp, methodInfo.color.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon and Method Name
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = methodInfo.icon,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = methodInfo.color
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = methodInfo.method,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = methodInfo.color
                )
            }

            // Description
            Text(
                text = methodInfo.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )

            // Difficulty Badge
            Card(
                colors = CardDefaults.cardColors(
                ),
                shape = RoundedCornerShape(12.dp)
            ) {

            }
        }
    }
}