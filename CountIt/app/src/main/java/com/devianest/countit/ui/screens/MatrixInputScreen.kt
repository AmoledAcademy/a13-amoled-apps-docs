package com.devianest.countit.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.devianest.countit.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatrixInputScreen(
    navController: NavController,
    viewModel: MainViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isImporting by remember { mutableStateOf(false) }
    var importErrorMessage by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            scope.launch {
                isImporting = true
                try {
                    val success = viewModel.importMatrixFromExcel(context, selectedUri)
                    if (success) {
                        importErrorMessage = null
                    } else {
                        importErrorMessage = "Gagal mengimpor file Excel. Pastikan format file sesuai."
                    }
                } catch (e: Exception) {
                    importErrorMessage = "Error: ${e.message}"
                } finally {
                    isImporting = false
                }
            }
        }
    }

    // Reset error kalau matrix sudah valid
    LaunchedEffect(uiState.matrix) {
        val isMatrixValid = uiState.matrix.isNotEmpty() && uiState.matrix.all { row -> row.all { it > 0 } }
        if (isMatrixValid) {
            importErrorMessage = null
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Matriks") },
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
            // Progress indicator
            LinearProgressIndicator(
                progress = { 0.75f },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Langkah 3 dari 4",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Instructions Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Petunjuk Input Bobot Kriteria dan nilai Matriks",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "1. Atur bobot kriteria secara manual (total harus = 1.0)\n" +
                                        "2. Nilai Bobot harus berupa angka positif untuk setiap alternatif pada setiap kriteria\n" +
                                        "3. Input nilai matriks keputusan secara manual atau import dari Excel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Format Excel untuk Import Matriks: Kolom A = Nama Alternatif, Kolom B dst = Nilai untuk setiap Kriteria (sesuai urutan yang telah dibuat)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Weight Input Section
                item {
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
                                Text(
                                    text = "Bobot Kriteria (Manual)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                val totalWeight = uiState.weights.sum()
                                Text(
                                    text = "Total: ${String.format("%.3f", totalWeight)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (Math.abs(totalWeight - 1.0) < 0.001) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.error
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            uiState.categories.forEachIndexed { index, category ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = category.name,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    OutlinedTextField(
                                        value = if (index < uiState.weights.size) {
                                            uiState.weights[index].toString()
                                        } else "0.0",
                                        onValueChange = { newValue ->
                                            newValue.toDoubleOrNull()?.let { weight ->
                                                if (weight >= 0) {
                                                    viewModel.updateWeight(index, weight)
                                                }
                                            }
                                        },
                                        modifier = Modifier.width(100.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Auto normalize button
                            OutlinedButton(
                                onClick = { viewModel.normalizeWeights() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Done, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Normalisasi Otomatis")
                            }
                        }
                    }
                }

                // Excel Import Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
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
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Import Matriks Keputusan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Import Button - Same style as Download Template
                            OutlinedButton(
                                onClick = {
                                    excelLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isImporting
                            ) {
                                if (isImporting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Mengimpor...")
                                } else {
                                    Icon(Icons.Default.AddCircle, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Pilih File Excel")
                                }
                            }

                            // Error message
                            importErrorMessage?.let { error ->
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            // Template download button

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Catatan: Import Excel hanya untuk mengisi nilai matriks keputusan. Bobot kriteria tetap diatur secara manual di atas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }


                // Matrix Input Section
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                                .horizontalScroll(scrollState)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Matriks Keputusan",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                // Clear matrix button
                                if (uiState.matrix.isNotEmpty() && uiState.matrix.any { row -> row.any { it != 0.0 } }) {
                                    IconButton(
                                        onClick = { viewModel.clearMatrix() }
                                    ) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Clear Matrix",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Matrix headers
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Empty cell for alternative names
                                Box(
                                    modifier = Modifier.width(100.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "Alternatif",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Criteria headers
                                uiState.categories.forEach { category ->
                                    Box(
                                        modifier = Modifier.width(80.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (category.name.length > 8) {
                                                category.name.take(8) + "..."
                                            } else {
                                                category.name
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Matrix rows
                            uiState.alternatives.forEachIndexed { altIndex, alternative ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Alternative name
                                    Box(
                                        modifier = Modifier.width(100.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            text = if (alternative.name.length > 10) {
                                                alternative.name.take(10) + "..."
                                            } else {
                                                alternative.name
                                            },
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    // Matrix cells
                                    uiState.categories.forEachIndexed { critIndex, _ ->
                                        OutlinedTextField(
                                            value = if (altIndex < uiState.matrix.size &&
                                                critIndex < uiState.matrix[altIndex].size
                                            ) {
                                                uiState.matrix[altIndex][critIndex].toString()
                                            } else "0.0",
                                            onValueChange = { newValue ->
                                                newValue.toDoubleOrNull()?.let { value ->
                                                    if (value >= 0) {
                                                        viewModel.updateMatrixValue(
                                                            altIndex,
                                                            critIndex,
                                                            value
                                                        )
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .width(75.dp)
                                                .padding(horizontal = 2.dp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            textStyle = LocalTextStyle.current.copy(
                                                textAlign = TextAlign.Center
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Next Button
                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    val isMatrixComplete = uiState.matrix.isNotEmpty() &&
                            uiState.matrix.all { row -> row.all { it > 0 } }
                    val isWeightValid = Math.abs(uiState.weights.sum() - 1.0) < 0.001

                    Button(
                        onClick = {
                            if (isMatrixComplete && isWeightValid) {
                                viewModel.calculate()
                                navController.navigate("results")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = isMatrixComplete && isWeightValid,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isMatrixComplete && isWeightValid) {
                            Text("Hitung Hasil")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.Done, contentDescription = null)
                        } else {
                            Text(
                                when {
                                    !isMatrixComplete -> "Lengkapi Matriks"
                                    !isWeightValid -> "Sesuaikan Bobot (Total = 1.0)"
                                    else -> "Hitung Hasil"
                                }
                            )
                        }
                    }

                    if (!isWeightValid) {
                        Text(
                            text = "Total bobot harus sama dengan 1.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}