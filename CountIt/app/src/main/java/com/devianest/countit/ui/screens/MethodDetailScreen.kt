package com.devianest.countit.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MethodDetailScreen(
    navController: NavController,
    method: String
) {
    val methodData = getMethodData(method)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        methodData.title,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            methodData.icon,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = methodData.fullName,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {

                        }
                    }
                }
            }

            // Overview Section
            item {
                SectionCard(
                    title = "Penjelasan",
                    icon = Icons.Default.Info,
                    content = methodData.overview
                )
            }

            // When to Use Section
            item {
                SectionCard(
                    title = "Kapan Digunakan",
                    icon = Icons.Default.CheckCircle,
                    content = methodData.whenToUse
                )
            }

            // Advantages Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ThumbUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Kelebihan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        methodData.advantages.forEach { advantage ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    "✓",
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = advantage,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Disadvantages Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Kekurangan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        methodData.disadvantages.forEach { disadvantage ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    "✗",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = disadvantage,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }

            // Formula Section
            item {
                SectionCard(
                    title = "Rumus Utama",
                    icon = Icons.Default.Done,
                    content = methodData.mainFormula
                )
            }

            // Steps Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.List,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Langkah-langkah Perhitungan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        methodData.steps.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        modifier = Modifier.padding(8.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Study Case Section
            item {
                SectionCard(
                    title = "Contoh Kasus",
                    icon = Icons.Default.DateRange,
                    content = methodData.studyCase
                )
            }
        }
    }
}

@Composable
fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3
            )
        }
    }
}

data class MethodDetailData(
    val title: String,
    val fullName: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val overview: String,
    val whenToUse: String,
    val advantages: List<String>,
    val disadvantages: List<String>,
    val mainFormula: String,
    val steps: List<String>,
    val studyCase: String
)

fun getMethodData(method: String): MethodDetailData {
    return when (method) {
        "AHP" -> MethodDetailData(
            title = "AHP",
            fullName = "AHP (Analytical Hierarchy Process)",
            icon = Icons.Default.Star,
            overview = "AHP (Analytical Hierarchy Process) adalah metode pengambilan keputusan yang mengorganisir dan menganalisa keputusan kompleks. Metode ini dikembangkan oleh Thomas L. Saaty pada tahun 1980-an. AHP memecah masalah kompleks menjadi hierarki yang lebih sederhana dan mudah dipahami. Metode ini menggunakan perbandingan berpasangan untuk menentukan bobot kriteria dan alternatif.",
            whenToUse = "AHP cocok digunakan ketika: 1) Masalah keputusan memiliki struktur hierarki yang kompleks, 2) Ada multiple kriteria yang perlu dipertimbangkan, 3) Perlu input subjektif dari para ahli atau pengambil keputusan, 4) Konsistensi penilaian perlu diperiksa, 5) Keputusan strategis yang memerlukan analisis mendalam.",
            advantages = listOf(
                "Struktur hierarki yang jelas dan mudah dipahami",
                "Dapat menangani kriteria kualitatif dan kuantitatif",
                "Memiliki consistency ratio untuk mengecek konsistensi",
                "Melibatkan input dari multiple decision maker",
                "Memberikan ranking yang jelas untuk setiap alternatif",
                "Dapat mengatasi masalah dengan tingkat kompleksitas tinggi"
            ),
            disadvantages = listOf(
                "Memerlukan banyak perbandingan berpasangan (n(n-1)/2)",
                "Subjektivitas tinggi dalam penilaian",
                "Membutuhkan waktu yang lama untuk implementasi",
                "Sulit untuk menangani perubahan dinamis",
                "Rank reversal dapat terjadi ketika ada perubahan alternatif"
            ),
            mainFormula = "Consistency Index (CI) = (λmax - n) / (n - 1)\nConsistency Ratio (CR) = CI / RI\nDimana λmax = eigenvalue maksimum, n = ukuran matriks, RI = Random Index",
            steps = listOf(
                "Mendefinisikan masalah dan menyusun hierarki (Goal-Criteria-Alternative)",
                "Membuat matriks perbandingan berpasangan untuk setiap level",
                "Melakukan perbandingan berpasangan dengan skala 1-9 Saaty",
                "Menghitung vektor prioritas (eigenvector) dari setiap matriks",
                "Menghitung consistency ratio untuk mengecek konsistensi",
                "Menghitung prioritas global dengan mengalikan bobot kriteria dan alternatif",
                "Melakukan ranking berdasarkan nilai prioritas global tertinggi"
            ),
            studyCase = "Contoh: Pemilihan Supplier. Goal: Memilih supplier terbaik. Kriteria: Harga (0.4), Kualitas (0.35), Pengiriman (0.25). Alternatif: Supplier Siliwangi, Cakrawala, Dua Putri."
        )
        "SAW" -> MethodDetailData(
            title = "SAW",
            fullName = "SAW (Simple Additive Weighting)",
            icon = Icons.Default.Star,
            overview = "SAW (Simple Additive Weighting) adalah metode SPK yang paling sederhana dan paling banyak digunakan. Metode ini juga dikenal dengan nama Weighted Sum Model (WSM). Konsep dasar SAW adalah mencari penjumlahan terbobot dari rating kinerja pada setiap alternatif pada semua atribut.",
            whenToUse = "SAW cocok digunakan ketika: 1) Masalah keputusan relatif sederhana, 2) Semua kriteria dapat dikuantifikasi, 3) Unit pengukuran kriteria dapat diseragamkan, 4) Hubungan antar kriteria bersifat linear, 5) Dibutuhkan metode yang mudah dipahami dan diimplementasikan.",
            advantages = listOf(
                "Metode yang sangat sederhana dan mudah dipahami",
                "Perhitungan cepat dan tidak memerlukan software khusus",
                "Dapat menangani kriteria benefit dan cost",
                "Hasil akhir mudah diinterpretasikan",
                "Cocok untuk masalah dengan kriteria yang terbatas"
            ),
            disadvantages = listOf(
                "Sangat sensitif terhadap normalisasi",
                "Asumsi linear yang tidak selalu realistis",
                "Tidak dapat menangani ketidakpastian",
                "Rank reversal dapat terjadi",
                "Tidak ada mekanisme untuk mengecek konsistensi"
            ),
            mainFormula = "Si = Σ(wj × rij)\nDimana: Si = skor alternatif ke-i, wj = bobot kriteria ke-j, rij = rating kinerja ternormalisasi",
            steps = listOf(
                "Menentukan kriteria dan alternatif yang akan dievaluasi",
                "Memberikan nilai rating kecocokan setiap alternatif pada setiap kriteria",
                "Menentukan bobot preferensi untuk setiap kriteria",
                "Melakukan normalisasi matriks keputusan",
                "Menghitung nilai preferensi untuk setiap alternatif",
                "Merangking alternatif berdasarkan nilai preferensi tertinggi"
            ),
            studyCase = "Contoh: Pemilihan Smartphone. Kriteria: Harga (0.3), Performa (0.4), Kamera (0.3). Alternatif: Phone Merek A, Merek B, Merek C."
        )
        "TOPSIS" -> MethodDetailData(
            title = "TOPSIS",
            fullName = "TOPSIS (Technique for Order Preference by Similarity to Ideal Solution)",
            icon = Icons.Default.Star,
            overview = "TOPSIS adalah metode yang memilih alternatif yang memiliki jarak terdekat dari solusi ideal positif dan jarak terjauh dari solusi ideal negatif. Metode ini dikembangkan oleh Hwang dan Yoon pada tahun 1981. Prinsipnya adalah alternatif terpilih harus mempunyai jarak terdekat dari solusi ideal positif dan terjauh dari solusi ideal negatif.",
            whenToUse = "TOPSIS cocok digunakan ketika: 1) Ada multiple kriteria yang saling bertentangan, 2) Perlu mempertimbangkan solusi ideal dan worst case, 3) Data kriteria bersifat kuantitatif, 4) Diperlukan ranking yang stabil, 5) Masalah memerlukan analisis yang lebih komprehensif dari SAW.",
            advantages = listOf(
                "Mempertimbangkan solusi ideal positif dan negatif",
                "Ranking yang relatif stabil",
                "Dapat menangani kriteria yang saling bertentangan",
                "Hasil yang logis dan mudah dipahami",
                "Fleksibel dalam penentuan bobot"
            ),
            disadvantages = listOf(
                "Memerlukan data kuantitatif untuk semua kriteria",
                "Sensitif terhadap normalisasi yang digunakan",
                "Kompleksitas lebih tinggi dari SAW",
                "Asumsi linear dalam fungsi utilitas",
                "Rank reversal masih mungkin terjadi"
            ),
            mainFormula = "Ci = Di⁻ / (Di⁺ + Di⁻)\nDimana: Ci = closeness coefficient, Di⁺ = jarak ke solusi ideal positif, Di⁻ = jarak ke solusi ideal negatif",
            steps = listOf(
                "Membuat matriks keputusan ternormalisasi",
                "Membuat matriks keputusan ternormalisasi terbobot",
                "Menentukan solusi ideal positif (A⁺) dan negatif (A⁻)",
                "Menghitung jarak setiap alternatif ke solusi ideal positif dan negatif",
                "Menghitung nilai preferensi untuk setiap alternatif",
                "Merangking alternatif berdasarkan nilai preferensi tertinggi"
            ),
            studyCase = "Contoh: Pemilihan Lokasi Pabrik. Kriteria: Biaya Tanah (cost), Akses Transportasi (benefit), Ketersediaan Tenaga Kerja (benefit). Alternatif: Bojongsari, Indramayu, Kedawung."
        )
        "WP" -> MethodDetailData(
            title = "WP",
            fullName = "WP (Weighted Product)",
            icon = Icons.Default.Star,
            overview = "WP (Weighted Product) adalah metode pengambilan keputusan yang menggunakan perkalian sebagai dasar penghitungan. Setiap nilai alternatif dipangkatkan dengan bobot kriteria yang bersesuaian. Alternatif terbaik adalah yang memiliki nilai terbesar setelah perhitungan.",
            whenToUse = "WP cocok digunakan ketika: 1) Ada banyak kriteria benefit dan cost, 2) Perlu metode yang memperhatikan bobot secara proporsional, 3) Data kriteria bersifat kuantitatif, 4) Hubungan antar kriteria dianggap multiplicative.",
            advantages = listOf(
                "Menggunakan perkalian sehingga proporsional terhadap bobot",
                "Sederhana dalam konsep perhitungan",
                "Dapat menangani kriteria benefit dan cost",
                "Hasil mudah diinterpretasikan"
            ),
            disadvantages = listOf(
                "Sangat sensitif terhadap nilai ekstrem",
                "Perhitungan lebih kompleks dibanding SAW",
                "Memerlukan data kuantitatif yang konsisten",
                "Tidak cocok untuk kriteria kualitatif"
            ),
            mainFormula = "Vi = Π (xij ^ wj)\nDimana: Vi = nilai preferensi alternatif ke-i, xij = nilai kinerja alternatif i pada kriteria j, wj = bobot kriteria j",
            steps = listOf(
                "Menentukan kriteria dan alternatif",
                "Memberikan bobot pada setiap kriteria",
                "Membuat matriks keputusan",
                "Normalisasi bobot agar Σwj = 1",
                "Menghitung nilai preferensi setiap alternatif dengan perkalian berpangkat",
                "Merangking alternatif berdasarkan nilai terbesar"
            ),
            studyCase = "Contoh: Pemilihan Laptop. Kriteria: Harga (cost, 0.4), Performa (benefit, 0.35), Baterai (benefit, 0.25). Alternatif: Sumsang, lanova, Asas."
        )

        "ELECTRE" -> MethodDetailData(
            title = "ELECTRE",
            fullName = "ELECTRE (Elimination Et Choix Traduisant la Realité)",
            icon = Icons.Default.Star,
            overview = "ELECTRE adalah metode pengambilan keputusan multikriteria berbasis outranking. Metode ini membandingkan alternatif secara berpasangan untuk menentukan apakah satu alternatif mendominasi yang lain berdasarkan kriteria tertentu.",
            whenToUse = "ELECTRE cocok digunakan ketika: 1) Masalah kompleks dengan banyak kriteria, 2) Ada kriteria konflik antar alternatif, 3) Dibutuhkan metode berbasis perbandingan dominasi, 4) Analisis outranking lebih sesuai daripada sekadar ranking.",
            advantages = listOf(
                "Mampu menangani banyak kriteria konflik",
                "Berdasarkan konsep dominasi sehingga lebih realistis",
                "Cocok untuk masalah yang kompleks",
                "Dapat digunakan untuk seleksi awal sebelum analisis lebih detail"
            ),
            disadvantages = listOf(
                "Perhitungan cukup rumit",
                "Interpretasi hasil lebih sulit",
                "Memerlukan data kuantitatif lengkap",
                "Hanya memberikan preferensi parsial, bukan ranking penuh"
            ),
            mainFormula = "Concordance Index (Cij) = Σ (wj) untuk kriteria j dimana xij ≥ xkj\nDiscordance Index (Dij) = max(|xkj - xij|) / max(|xpj - xqj|)",
            steps = listOf(
                "Menyusun matriks keputusan",
                "Menentukan bobot kriteria",
                "Menghitung matriks normalisasi",
                "Menghitung matriks concordance dan discordance",
                "Menentukan threshold",
                "Menyusun matriks dominasi outranking",
                "Menentukan alternatif terbaik berdasarkan hasil outranking"
            ),
            studyCase = "Contoh: Pemilihan Proyek Investasi. Kriteria: Risiko (cost), Keuntungan (benefit), Waktu Pengembalian (cost). Alternatif: Proyek A, Proyek B, Proyek C, Proyek D."
        )

        "MOORA" -> MethodDetailData(
            title = "MOORA",
            fullName = "MOORA (Multi-Objective Optimization on the basis of Ratio Analysis)",
            icon = Icons.Default.Star,
            overview = "MOORA adalah metode pengambilan keputusan yang menggunakan pendekatan rasio. Nilai alternatif dihitung dengan cara membagi nilai kriteria dengan akar jumlah kuadrat, lalu dipisahkan antara kriteria benefit dan cost.",
            whenToUse = "MOORA cocok digunakan ketika: 1) Masalah sederhana dengan banyak kriteria, 2) Ada kriteria benefit dan cost, 3) Dibutuhkan metode cepat dengan perhitungan sederhana.",
            advantages = listOf(
                "Perhitungan sederhana dan cepat",
                "Dapat menangani kriteria benefit dan cost",
                "Tidak terlalu sensitif terhadap normalisasi",
                "Hasil mudah dipahami"
            ),
            disadvantages = listOf(
                "Kurang fleksibel untuk masalah kompleks",
                "Tidak mempertimbangkan solusi ideal",
                "Bobot kriteria langsung berpengaruh signifikan",
                "Ranking bisa berubah jika ada alternatif baru"
            ),
            mainFormula = "Yi = Σ (xbj * wj) - Σ (xcj * wj)\nDimana: Yi = nilai akhir alternatif i, xbj = nilai kriteria benefit, xcj = nilai kriteria cost",
            steps = listOf(
                "Menyusun matriks keputusan",
                "Melakukan normalisasi dengan rasio terhadap akar jumlah kuadrat",
                "Pisahkan kriteria benefit dan cost",
                "Hitung nilai Yi = Σ(benefit) - Σ(cost)",
                "Merangking alternatif berdasarkan Yi tertinggi"
            ),
            studyCase = "Contoh: Pemilihan Beasiswa. Kriteria: IPK (benefit), Pendapatan (cost), Prestasi (benefit). Alternatif: Arma, Rizka, Alde, Sasa, Devia."
        )

        "VIKOR" -> MethodDetailData(
            title = "VIKOR",
            fullName = "VIKOR (VIseKriterijumska Optimizacija I Kompromisno Resenje)",
            icon = Icons.Default.Star,
            overview = "VIKOR adalah metode pengambilan keputusan multikriteria yang menekankan pada solusi kompromi. Metode ini mempertimbangkan kedekatan relatif dengan solusi ideal, baik secara individu maupun agregat.",
            whenToUse = "VIKOR cocok digunakan ketika: 1) Ada banyak kriteria konflik, 2) Dibutuhkan solusi kompromi, 3) Masalah bersifat negosiasi atau mediasi, 4) Analisis tidak bisa hanya fokus pada satu kriteria.",
            advantages = listOf(
                "Menghasilkan solusi kompromi",
                "Dapat menangani banyak kriteria konflik",
                "Memberikan ranking sekaligus solusi kompromi",
                "Fleksibel dalam parameter strategi"
            ),
            disadvantages = listOf(
                "Lebih rumit dibanding SAW/MOORA",
                "Memerlukan penentuan parameter strategi (v)",
                "Interpretasi hasil agak kompleks",
                "Sensitif terhadap normalisasi"
            ),
            mainFormula = "Qi = v * (Si - S*) / (S- - S*) + (1-v) * (Ri - R*) / (R- - R*)\nDimana: Si = ukuran agregat, Ri = ukuran individual, v = parameter strategi",
            steps = listOf(
                "Menyusun matriks keputusan dan normalisasi",
                "Menentukan solusi ideal terbaik dan terburuk",
                "Menghitung Si (jarak agregat) dan Ri (jarak maksimum)",
                "Menghitung Qi berdasarkan formula kompromi",
                "Merangking alternatif berdasarkan Qi terendah",
                "Menentukan apakah solusi kompromi diterima"
            ),
            studyCase = "Contoh: Pemilihan Lokasi Wisata. Kriteria: Biaya (cost), Aksesibilitas (benefit), Fasilitas (benefit). Alternatif: Pantai, Gunung, Taman, Danau."
        )

        "PROMETHEE" -> MethodDetailData(
            title = "PROMETHEE",
            fullName = "PROMETHEE (Preference Ranking Organization Method for Enrichment Evaluation)",
            icon = Icons.Default.Star,
            overview = "PROMETHEE adalah metode pengambilan keputusan multikriteria berbasis outranking yang menggunakan fungsi preferensi untuk membandingkan alternatif. Hasilnya berupa leaving flow, entering flow, dan net flow yang digunakan untuk merangking alternatif.",
            whenToUse = "PROMETHEE cocok digunakan ketika: 1) Ada banyak kriteria dengan preferensi berbeda, 2) Diperlukan metode outranking yang lebih fleksibel dari ELECTRE, 3) Preferensi pengambil keputusan dapat dimodelkan dengan fungsi preferensi.",
            advantages = listOf(
                "Mempertimbangkan intensitas preferensi",
                "Fleksibel karena dapat memilih fungsi preferensi sesuai kriteria",
                "Menghasilkan ranking penuh (PROMETHEE II)",
                "Cocok untuk masalah kompleks"
            ),
            disadvantages = listOf(
                "Perhitungan lebih rumit",
                "Memerlukan pemilihan fungsi preferensi yang tepat",
                "Tidak semua orang mudah memahami konsep outranking",
                "Sensitif terhadap bobot dan parameter fungsi preferensi"
            ),
            mainFormula = "Φ(a) = φ⁺(a) - φ⁻(a)\nDimana: φ⁺(a) = leaving flow, φ⁻(a) = entering flow, Φ(a) = net flow alternatif a",
            steps = listOf(
                "Membuat matriks keputusan",
                "Menentukan bobot kriteria",
                "Memilih fungsi preferensi untuk setiap kriteria",
                "Menghitung indeks preferensi untuk semua pasangan alternatif",
                "Menghitung leaving flow, entering flow, dan net flow",
                "Merangking alternatif berdasarkan net flow tertinggi"
            ),
            studyCase = "Contoh: Pemilihan Rumah Terbaik, Kriteria: Harga (cost), Luas Bangunan (benefit), Lokasi (benefit), Akses Transportasi (benefit), Keamanan (benefit). Alternatif: Rumah Tipe 36, Rumah Tipe 45, Rumah Tipe 60, Rumah Minimalis, Rumah Cluster."
        )

        else -> MethodDetailData(
            title = method,
            fullName = "Method Description",
            icon = Icons.Default.Warning,
            overview = "Deskripsi metode akan ditambahkan segera...",
            whenToUse = "Informasi akan ditambahkan segera...",
            advantages = listOf("Informasi akan ditambahkan segera..."),
            disadvantages = listOf("Informasi akan ditambahkan segera..."),
            mainFormula = "Formula akan ditambahkan segera...",
            steps = listOf("Langkah-langkah akan ditambahkan segera..."),
            studyCase = "Contoh kasus akan ditambahkan segera..."
        )
    }
}