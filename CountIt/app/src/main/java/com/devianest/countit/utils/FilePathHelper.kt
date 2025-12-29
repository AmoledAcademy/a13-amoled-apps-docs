package com.devianest.countit.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.util.Log
import androidx.core.content.ContextCompat
import com.devianest.countit.model.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import com.devianest.countit.model.SPKMethod

object FilePathHelper {

    fun getAppSpecificDocumentsDir(context: Context): File {
        val documentsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        return documentsDir ?: context.filesDir
    }

    fun getAppSpecificDownloadsDir(context: Context): File {
        val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        return downloadsDir ?: context.filesDir
    }

    fun createAppDirectories(context: Context) {
        try {
            val documentsDir = getAppSpecificDocumentsDir(context)
            val downloadsDir = getAppSpecificDownloadsDir(context)

            if (!documentsDir.exists()) {
                documentsDir.mkdirs()
            }

            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }

            // Create subdirectories
            val exportsDir = File(documentsDir, "exports")
            val templatesDir = File(documentsDir, "templates")
            val backupsDir = File(documentsDir, "backups")

            listOf(exportsDir, templatesDir, backupsDir).forEach { dir ->
                if (!dir.exists()) {
                    dir.mkdirs()
                }
            }

        } catch (e: Exception) {
            Log.e("CountIt", "Error creating app directories", e)
        }
    }

    fun getExportsDirectory(context: Context): File {
        val documentsDir = getAppSpecificDocumentsDir(context)
        val exportsDir = File(documentsDir, "exports")
        if (!exportsDir.exists()) {
            exportsDir.mkdirs()
        }
        return exportsDir
    }

    fun getTemplatesDirectory(context: Context): File {
        val documentsDir = getAppSpecificDocumentsDir(context)
        val templatesDir = File(documentsDir, "templates")
        if (!templatesDir.exists()) {
            templatesDir.mkdirs()
        }
        return templatesDir
    }

    fun getBackupsDirectory(context: Context): File {
        val documentsDir = getAppSpecificDocumentsDir(context)
        val backupsDir = File(documentsDir, "backups")
        if (!backupsDir.exists()) {
            backupsDir.mkdirs()
        }
        return backupsDir
    }

    fun cleanOldFiles(context: Context, maxAgeInDays: Long = 30) {
        try {
            val exportsDir = getExportsDirectory(context)
            val backupsDir = getBackupsDirectory(context)
            val maxAgeInMillis = maxAgeInDays * 24 * 60 * 60 * 1000
            val cutoffTime = System.currentTimeMillis() - maxAgeInMillis

            listOf(exportsDir, backupsDir).forEach { directory ->
                directory.listFiles()?.forEach { file ->
                    if (file.isFile && file.lastModified() < cutoffTime) {
                        try {
                            if (file.delete()) {
                                Log.d("CountIt", "Deleted old file: ${file.name}")
                            }
                        } catch (e: Exception) {
                            Log.e("CountIt", "Error deleting file: ${file.name}", e)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error cleaning old files", e)
        }
    }
}

object BackupManager {

    fun createProjectBackup(context: Context, uiState: ProjectUiState): File? {
        return try {
            val backupsDir = FilePathHelper.getBackupsDirectory(context)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "backup_${uiState.title.replace(" ", "_").replace("[^a-zA-Z0-9_]".toRegex(), "")}_$timestamp.json"
            val backupFile = File(backupsDir, fileName)

            val backupData = ProjectBackup(
                title = uiState.title,
                method = uiState.method?.name,
                categories = uiState.categories,
                alternatives = uiState.alternatives,
                matrix = uiState.matrix,
                weights = uiState.weights,
                timestamp = System.currentTimeMillis()
            )

            val jsonString = backupToJson(backupData)
            backupFile.writeText(jsonString)

            backupFile
        } catch (e: Exception) {
            Log.e("CountIt", "Error creating backup", e)
            null
        }
    }

    fun restoreProjectBackup(context: Context, backupFile: File): ProjectUiState? {
        return try {
            val jsonString = backupFile.readText()
            val backupData = jsonToBackup(jsonString)

            // Di FilePathHelper.kt baris ~145
            ProjectUiState(
                title = backupData.title,
                method = backupData.method?.let {
                    try {
                        SPKMethod.valueOf(it) // Ubah dari DecisionMethod ke SPKMethod
                    } catch (e: Exception) {
                        null
                    }
                },
                categories = backupData.categories,
                alternatives = backupData.alternatives,
                matrix = backupData.matrix,
                weights = backupData.weights
            )
        } catch (e: Exception) {
            Log.e("CountIt", "Error restoring backup", e)
            null
        }
    }

    fun getAvailableBackups(context: Context): List<BackupInfo> {
        return try {
            val backupsDir = FilePathHelper.getBackupsDirectory(context)
            backupsDir.listFiles()?.filter {
                it.isFile && it.name.endsWith(".json") && it.name.startsWith("backup_")
            }?.mapNotNull { file ->
                try {
                    BackupInfo(
                        fileName = file.name,
                        filePath = file.absolutePath,
                        size = file.length(),
                        lastModified = file.lastModified(),
                        title = extractTitleFromFileName(file.name)
                    )
                } catch (e: Exception) {
                    Log.e("CountIt", "Error processing backup file: ${file.name}", e)
                    null
                }
            }?.sortedByDescending { it.lastModified } ?: emptyList()
        } catch (e: Exception) {
            Log.e("CountIt", "Error getting backups", e)
            emptyList()
        }
    }

    fun deleteBackup(context: Context, backupInfo: BackupInfo): Boolean {
        return try {
            val file = File(backupInfo.filePath)
            file.delete()
        } catch (e: Exception) {
            Log.e("CountIt", "Error deleting backup: ${backupInfo.fileName}", e)
            false
        }
    }

    private fun extractTitleFromFileName(fileName: String): String {
        return try {
            val withoutExtension = fileName.substringBeforeLast(".json")
            val withoutPrefix = withoutExtension.substringAfter("backup_")
            val withoutTimestamp = withoutPrefix.substringBeforeLast("_")
            withoutTimestamp.replace("_", " ")
        } catch (e: Exception) {
            "Unknown Project"
        }
    }

    // Simple JSON serialization - in production, use Gson or Moshi
    private fun backupToJson(backup: ProjectBackup): String {
        return buildString {
            appendLine("{")
            appendLine("  \"title\": \"${backup.title.replace("\"", "\\\"")}\",")
            appendLine("  \"method\": \"${backup.method ?: ""}\",")
            appendLine("  \"timestamp\": ${backup.timestamp},")

            // Categories
            appendLine("  \"categories\": [")
            backup.categories.forEachIndexed { index, category ->
                val comma = if (index < backup.categories.size - 1) "," else ""
                appendLine("    ${categoryToJson(category)}$comma")
            }
            appendLine("  ],")

            // Alternatives
            appendLine("  \"alternatives\": [")
            backup.alternatives.forEachIndexed { index, alternative ->
                val comma = if (index < backup.alternatives.size - 1) "," else ""
                appendLine("    ${alternativeToJson(alternative)}$comma")
            }
            appendLine("  ],")

            // Matrix
            appendLine("  \"matrix\": [")
            backup.matrix.forEachIndexed { index, row ->
                val comma = if (index < backup.matrix.size - 1) "," else ""
                appendLine("    [${row.joinToString(",")}]$comma")
            }
            appendLine("  ],")

            // Weights
            appendLine("  \"weights\": [${backup.weights.joinToString(",")}]")
            appendLine("}")
        }
    }

    private fun categoryToJson(category: Category): String {
        return "{\"id\":\"${category.id}\",\"name\":\"${category.name.replace("\"", "\\\"")}\",\"type\":\"${category.type.name}\"}"
    }

    private fun alternativeToJson(alternative: Alternative): String {
        return "{\"id\":\"${alternative.id}\",\"name\":\"${alternative.name.replace("\"", "\\\"")}\"}"
    }

    // Basic JSON parsing - in production, use proper JSON library
    private fun jsonToBackup(jsonString: String): ProjectBackup {
        var title = ""
        var method: String? = null
        var timestamp = 0L
        val categories = mutableListOf<Category>()
        val alternatives = mutableListOf<Alternative>()
        val matrix = mutableListOf<List<Double>>()
        val weights = mutableListOf<Double>()

        try {
            val lines = jsonString.lines()
            var currentSection = ""
            var bracketCount = 0
            var currentObject = StringBuilder()

            for (line in lines) {
                val trimmedLine = line.trim()

                when {
                    trimmedLine.startsWith("\"title\":") -> {
                        title = extractStringValue(trimmedLine)
                    }
                    trimmedLine.startsWith("\"method\":") -> {
                        method = extractStringValue(trimmedLine).takeIf { it.isNotEmpty() }
                    }
                    trimmedLine.startsWith("\"timestamp\":") -> {
                        timestamp = extractLongValue(trimmedLine)
                    }
                    trimmedLine.startsWith("\"categories\":") -> {
                        currentSection = "categories"
                    }
                    trimmedLine.startsWith("\"alternatives\":") -> {
                        currentSection = "alternatives"
                    }
                    trimmedLine.startsWith("\"matrix\":") -> {
                        currentSection = "matrix"
                    }
                    trimmedLine.startsWith("\"weights\":") -> {
                        currentSection = "weights"
                        val weightsStr = trimmedLine.substringAfter("[").substringBefore("]")
                        if (weightsStr.isNotEmpty()) {
                            weightsStr.split(",").forEach { weightStr ->
                                weights.add(weightStr.trim().toDoubleOrNull() ?: 0.0)
                            }
                        }
                    }
                    currentSection == "categories" && trimmedLine.startsWith("{") -> {
                        // Parse category object (simplified)
                        val categoryJson = trimmedLine.removeSuffix(",")
                        val id = extractJsonField(categoryJson, "id")
                        val name = extractJsonField(categoryJson, "name")
                        val type = extractJsonField(categoryJson, "type")
                        if (id.isNotEmpty() && name.isNotEmpty()) {
                            categories.add(Category(id, name, CriteriaType.valueOf(type)))
                        }
                    }
                    currentSection == "alternatives" && trimmedLine.startsWith("{") -> {
                        // Parse alternative object (simplified)
                        val alternativeJson = trimmedLine.removeSuffix(",")
                        val id = extractJsonField(alternativeJson, "id")
                        val name = extractJsonField(alternativeJson, "name")
                        if (id.isNotEmpty() && name.isNotEmpty()) {
                            alternatives.add(Alternative(id, name))
                        }
                    }
                    currentSection == "matrix" && trimmedLine.startsWith("[") && !trimmedLine.contains("\"matrix\"") -> {
                        // Parse matrix row
                        val rowStr = trimmedLine.removePrefix("[").removeSuffix("],").removeSuffix("]")
                        if (rowStr.isNotEmpty()) {
                            val row = rowStr.split(",").mapNotNull { it.trim().toDoubleOrNull() }
                            if (row.isNotEmpty()) {
                                matrix.add(row)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("CountIt", "Error parsing JSON backup", e)
        }

        return ProjectBackup(title, method, categories, alternatives, matrix, weights, timestamp)
    }

    private fun extractStringValue(line: String): String {
        return line.substringAfter("\"").substringBeforeLast("\"").substringBeforeLast(",").replace("\\\"", "\"")
    }

    private fun extractLongValue(line: String): Long {
        return line.substringAfter(":").trim().removeSuffix(",").toLongOrNull() ?: 0L
    }

    private fun extractJsonField(json: String, fieldName: String): String {
        return try {
            val pattern = "\"$fieldName\":\"([^\"]*)\""
            val regex = Regex(pattern)
            regex.find(json)?.groupValues?.get(1) ?: ""
        } catch (e: Exception) {
            ""
        }
    }
}

data class ProjectBackup(
    val title: String,
    val method: String?,
    val categories: List<Category>,
    val alternatives: List<Alternative>,
    val matrix: List<List<Double>>,
    val weights: List<Double>,
    val timestamp: Long
)

data class BackupInfo(
    val fileName: String,
    val filePath: String,
    val size: Long,
    val lastModified: Long,
    val title: String
) {
    fun getFormattedSize(): String {
        return FileUtils.formatFileSize(size)
    }

    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(lastModified))
    }
}