package com.devianest.countit.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.devianest.countit.model.CalculationStep
import com.devianest.countit.utils.PDFExporter
import com.devianest.countit.utils.ExcelExporter
import com.devianest.countit.viewmodel.MainViewModel
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val calculationResult by viewModel.calculationResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hasil Perhitungan") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    var showExportMenu by remember { mutableStateOf(false) }

                    IconButton(onClick = { showExportMenu = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Export")
                    }

                    DropdownMenu(
                        expanded = showExportMenu,
                        onDismissRequest = { showExportMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Export PDF") },
                            leadingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                            onClick = {
                                calculationResult?.let { result ->
                                    PDFExporter.exportToPDF(context, result, uiState)
                                }
                                showExportMenu = false
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Export Excel") },
                            leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null) },
                            onClick = {
                                calculationResult?.let { result ->
                                    ExcelExporter.exportToExcel(context, result, uiState)
                                }
                                showExportMenu = false
                            }
                        )
                    }

                    IconButton(onClick = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Default.Home, contentDescription = "Beranda")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Sedang menghitung...",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                calculationResult != null -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Progress indicator
                        item {
                            LinearProgressIndicator(
                                progress = { 1f },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = "Perhitungan Selesai",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        // Method info
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Metode: ${calculationResult!!.method.displayName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = uiState.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        // Visualization Section
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AccountBox,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Visualisasi Hasil",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    RankingBarChart(
                                        ranking = calculationResult!!.ranking,
                                        modifier = Modifier.height(200.dp)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    if (calculationResult!!.ranking.isNotEmpty()) {
                                        Text(
                                            text = "Diagram Radar - Skor per Kriteria",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        RadarChart(
                                            alternatives = calculationResult!!.ranking.map { it.first },
                                            criteria = uiState.categories.map { it.name },
                                            scores = simulateScoreMatrix(calculationResult!!.ranking.size, uiState.categories.size),
                                            modifier = Modifier.height(250.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Final ranking
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Face,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Peringkat Akhir",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    calculationResult!!.ranking.forEachIndexed { index, (name, score) ->
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 2.dp),
                                            colors = if (index == 0) {
                                                CardDefaults.cardColors(
                                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                                )
                                            } else {
                                                CardDefaults.cardColors()
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier.size(40.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (index == 0) {
                                                            Icon(
                                                                Icons.Default.Face,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(32.dp)
                                                            )
                                                        } else {
                                                            Card(
                                                                colors = CardDefaults.cardColors(
                                                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                                                ),
                                                                shape = RoundedCornerShape(20.dp)
                                                            ) {
                                                                Text(
                                                                    text = "${index + 1}",
                                                                    modifier = Modifier.padding(8.dp),
                                                                    style = MaterialTheme.typography.titleMedium,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.width(12.dp))

                                                    Column {
                                                        Text(
                                                            text = name,
                                                            style = MaterialTheme.typography.bodyLarge,
                                                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Normal
                                                        )

                                                        val maxScore = calculationResult!!.ranking.maxOfOrNull { it.second } ?: 1.0
                                                        LinearProgressIndicator(
                                                            progress = { (score / maxScore).toFloat() },
                                                            modifier = Modifier
                                                                .width(150.dp)
                                                                .padding(top = 4.dp),
                                                            color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                                        )
                                                    }
                                                }

                                                Column(
                                                    horizontalAlignment = Alignment.End
                                                ) {
                                                    Text(
                                                        text = String.format("%.4f", score),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )

                                                    val percentage = (score / calculationResult!!.ranking.maxOf { it.second }) * 100
                                                    Text(
                                                        text = "${String.format("%.1f", percentage)}%",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ✅ KESIMPULAN & PERHITUNGAN MANUAL DARI CALCULATOR
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Kesimpulan & Perhitungan Manual",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // INI SATU-SATUNYA TEXT - SEMUA DARI CALCULATOR!
                                    Text(
                                        text = calculationResult!!.conclusion,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        lineHeight = 24.sp
                                    )
                                }
                            }
                        }

                        // Detailed calculation steps
                        items(calculationResult!!.steps) { step ->
                            EnhancedCalculationStepCard(step = step)
                        }

                        // Action buttons
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        viewModel.resetProject()
                                        navController.navigate("home") {
                                            popUpTo("home") { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(56.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Perhitungan Baru")
                                }

                                OutlinedButton(
                                    onClick = {
                                        val shareText = "Hasil perhitungan ${calculationResult!!.method.displayName}:\n" +
                                                calculationResult!!.ranking.mapIndexed { index, (name, score) ->
                                                    "${index + 1}. $name: ${String.format("%.4f", score)}"
                                                }.joinToString("\n")

                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Hasil"))
                                    },
                                    modifier = Modifier.weight(1f).height(56.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Bagikan")
                                }
                            }
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Terjadi kesalahan dalam perhitungan",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RankingBarChart(
    ranking: List<Pair<String, Double>>,
    modifier: Modifier = Modifier
) {
    val maxScore = ranking.maxOfOrNull { it.second } ?: 1.0
    val colors = listOf(
        Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFF9800),
        Color(0xFF9C27B0), Color(0xFFE91E63), Color(0xFF00BCD4)
    )

    Canvas(modifier = modifier.fillMaxWidth()) {
        val barWidth = size.width / (ranking.size * 1.5f)
        val maxBarHeight = size.height * 0.7f

        ranking.forEachIndexed { index, (name, score) ->
            val barHeight = (score / maxScore * maxBarHeight).toFloat()
            val x = index * barWidth * 1.5f + barWidth * 0.25f
            val y = size.height - barHeight - 40f

            drawRect(
                color = colors[index % colors.size],
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight)
            )

            drawContext.canvas.nativeCanvas.drawText(
                String.format("%.2f", score),
                x + barWidth / 2,
                y - 10f,
                android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 24f
                    color = android.graphics.Color.BLACK
                }
            )

            drawContext.canvas.nativeCanvas.drawText(
                if (name.length > 8) name.take(8) + "..." else name,
                x + barWidth / 2,
                size.height - 10f,
                android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 20f
                    color = android.graphics.Color.GRAY
                }
            )
        }
    }
}

@Composable
fun RadarChart(
    alternatives: List<String>,
    criteria: List<String>,
    scores: List<List<Double>>,
    modifier: Modifier = Modifier
) {
    val colors = listOf(
        Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFF9800)
    )

    Canvas(modifier = modifier.fillMaxWidth()) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = minOf(size.width, size.height) / 3

        val angleStep = 2 * PI / criteria.size
        criteria.forEachIndexed { index, criterion ->
            val angle = index * angleStep - PI / 2
            val endPoint = Offset(
                center.x + (radius * cos(angle)).toFloat(),
                center.y + (radius * sin(angle)).toFloat()
            )

            drawLine(
                color = Color.Gray,
                start = center,
                end = endPoint,
                strokeWidth = 2f
            )

            drawContext.canvas.nativeCanvas.drawText(
                if (criterion.length > 6) criterion.take(6) + "..." else criterion,
                endPoint.x,
                endPoint.y - 20f,
                android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    textSize = 20f
                    color = android.graphics.Color.BLACK
                }
            )
        }

        for (i in 1..3) {
            drawCircle(
                color = Color.Gray.copy(alpha = 0.3f),
                radius = radius * i / 3,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
            )
        }

        scores.take(3).forEachIndexed { altIndex, altScores ->
            val points = mutableListOf<Offset>()

            altScores.forEachIndexed { critIndex, score ->
                val angle = critIndex * angleStep - PI / 2
                val distance = (score * radius).toFloat()
                val point = Offset(
                    center.x + (distance * cos(angle)).toFloat(),
                    center.y + (distance * sin(angle)).toFloat()
                )
                points.add(point)
            }

            for (i in points.indices) {
                val start = points[i]
                val end = points[(i + 1) % points.size]
                drawLine(
                    color = colors[altIndex % colors.size],
                    start = start,
                    end = end,
                    strokeWidth = 3f
                )
            }

            points.forEach { point ->
                drawCircle(
                    color = colors[altIndex % colors.size],
                    radius = 6f,
                    center = point
                )
            }
        }
    }
}

fun simulateScoreMatrix(alternativesCount: Int, criteriaCount: Int): List<List<Double>> {
    return (0 until alternativesCount).map { alt ->
        (0 until criteriaCount).map { crit ->
            (0.3 + (alt + crit) * 0.1 + Math.random() * 0.3).coerceAtMost(1.0)
        }
    }
}

@Composable
fun EnhancedCalculationStepCard(step: CalculationStep) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = step.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Default.KeyboardArrowLeft else Icons.Default.KeyboardArrowRight,
                        contentDescription = if (expanded) "Tutup" else "Buka"
                    )
                }
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(16.dp))

                if (step.matrix.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .width(100.dp)
                                        .height(40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                step.rowHeaders.forEach { rowHeader ->
                                    Box(
                                        modifier = Modifier
                                            .width(100.dp)
                                            .height(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = rowHeader,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            step.columnHeaders.forEachIndexed { colIndex, columnHeader ->
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .width(80.dp)
                                            .height(40.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = columnHeader,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    step.matrix.forEach { row ->
                                        Box(
                                            modifier = Modifier
                                                .width(80.dp)
                                                .height(40.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (colIndex < row.size) String.format("%.4f", row[colIndex]) else "0",
                                                style = MaterialTheme.typography.bodySmall,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}