package com.devianest.countit.utils

object Constants {

    // File Extensions
    const val EXCEL_EXTENSION = ".xlsx"
    const val PDF_EXTENSION = ".pdf"
    const val JSON_EXTENSION = ".json"

    // MIME Types
    const val EXCEL_MIME_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    const val PDF_MIME_TYPE = "application/pdf"
    const val JSON_MIME_TYPE = "application/json"

    // File Prefixes
    const val EXPORT_PREFIX = "CountIt_Hasil"
    const val BACKUP_PREFIX = "backup"
    const val TEMPLATE_PREFIX = "template"

    // Validation Constants
    const val MIN_ALTERNATIVES = 2
    const val MIN_CRITERIA = 2
    const val MAX_ALTERNATIVES = 20
    const val MAX_CRITERIA = 15
    const val WEIGHT_TOLERANCE = 0.001
    const val MIN_WEIGHT = 0.001
    const val MAX_WEIGHT = 1.0

    // UI Constants
    const val MAX_TITLE_LENGTH = 100
    const val MAX_CATEGORY_NAME_LENGTH = 50
    const val MAX_ALTERNATIVE_NAME_LENGTH = 50
    const val DECIMAL_PLACES = 4
    const val PERCENTAGE_DECIMAL_PLACES = 2

    // File Size Limits (in bytes)
    const val MAX_EXCEL_FILE_SIZE = 10L * 1024 * 1024 // 10MB
    const val MAX_BACKUP_FILE_SIZE = 5L * 1024 * 1024 // 5MB

    // Cache and Cleanup
    const val MAX_BACKUP_FILES = 10
    const val BACKUP_RETENTION_DAYS = 30L
    const val TEMP_FILE_RETENTION_HOURS = 24L

    // Calculation Constants
    const val NORMALIZATION_EPSILON = 1e-10
    const val CALCULATION_PRECISION = 1e-15

    // Error Messages
    object ErrorMessages {
        const val INVALID_FILE_FORMAT = "Format file tidak valid"
        const val FILE_TOO_LARGE = "Ukuran file terlalu besar"
        const val FILE_NOT_FOUND = "File tidak ditemukan"
        const val PERMISSION_DENIED = "Tidak memiliki izin akses file"
        const val NETWORK_ERROR = "Terjadi kesalahan jaringan"
        const val CALCULATION_ERROR = "Terjadi kesalahan dalam perhitungan"
        const val EXPORT_ERROR = "Gagal mengekspor file"
        const val IMPORT_ERROR = "Gagal mengimport file"
        const val INVALID_DATA = "Data tidak valid"
        const val EMPTY_DATA = "Data kosong"
        const val DUPLICATE_NAME = "Nama sudah ada"
        const val INVALID_MATRIX = "Matrix tidak valid"
        const val INVALID_WEIGHTS = "Bobot tidak valid"
        const val MEMORY_ERROR = "Memori tidak cukup"
    }

    // Success Messages
    object SuccessMessages {
        const val FILE_EXPORTED = "File berhasil diekspor"
        const val FILE_IMPORTED = "File berhasil diimport"
        const val DATA_SAVED = "Data berhasil disimpan"
        const val DATA_DELETED = "Data berhasil dihapus"
        const val CALCULATION_COMPLETED = "Perhitungan berhasil diselesaikan"
        const val BACKUP_CREATED = "Backup berhasil dibuat"
        const val BACKUP_RESTORED = "Backup berhasil dipulihkan"
        const val PROJECT_CREATED = "Project berhasil dibuat"
        const val PROJECT_UPDATED = "Project berhasil diperbarui"
    }

    // Warning Messages
    object WarningMessages {
        const val UNSAVED_CHANGES = "Ada perubahan yang belum disimpan"
        const val OVERWRITE_FILE = "File sudah ada, akan ditimpa"
        const val DELETE_CONFIRMATION = "Yakin ingin menghapus data ini?"
        const val RESET_CONFIRMATION = "Yakin ingin mengatur ulang semua data?"
        const val LARGE_FILE_WARNING = "File berukuran besar, proses mungkin lambat"
        const val OLD_BACKUP_WARNING = "Backup ini sudah lama, mungkin tidak kompatibel"
        const val INCOMPLETE_DATA = "Data belum lengkap"
        const val WEIGHT_NOT_NORMALIZED = "Total bobot tidak sama dengan 1.0"
    }

    // Default Values
    object Defaults {
        const val PROJECT_TITLE = "Project Baru"
        const val DEFAULT_WEIGHT = 0.2
        const val DEFAULT_MATRIX_VALUE = 1.0
        const val DEFAULT_DECIMAL_PLACES = 4
        const val DEFAULT_TIMEOUT_SECONDS = 30L

        val DEFAULT_CATEGORIES = listOf(
            "Kriteria 1",
            "Kriteria 2",
            "Kriteria 3",
            "Kriteria 4",
            "Kriteria 5"
        )

        val DEFAULT_ALTERNATIVES = listOf(
            "Alternatif A",
            "Alternatif B",
            "Alternatif C",
            "Alternatif D",
            "Alternatif E"
        )
    }

    // Excel Template Headers
    object ExcelHeaders {
        const val CRITERIA_NAME = "Nama Kriteria"
        const val CRITERIA_TYPE = "Tipe"
        const val CRITERIA_WEIGHT = "Bobot"
        const val ALTERNATIVE_NAME = "Nama Alternatif"
        const val RANKING = "Peringkat"
        const val SCORE = "Skor"
        const val STEP_NAME = "Langkah"
        const val DESCRIPTION = "Deskripsi"
    }

    // PDF Constants
    object PDF {
        const val PAGE_WIDTH = 595f // A4 width in points
        const val PAGE_HEIGHT = 842f // A4 height in points
        const val MARGIN_LEFT = 50f
        const val MARGIN_RIGHT = 50f
        const val MARGIN_TOP = 80f
        const val MARGIN_BOTTOM = 50f

        const val TITLE_FONT_SIZE = 24f
        const val HEADER_FONT_SIZE = 18f
        const val SUBHEADER_FONT_SIZE = 16f
        const val BODY_FONT_SIZE = 14f
        const val SMALL_FONT_SIZE = 12f

        const val LINE_SPACING = 18f
        const val PARAGRAPH_SPACING = 24f
        const val SECTION_SPACING = 36f
    }

    // Calculation Method Information
    object MethodInfo {
        val SAW_STEPS = listOf(
            "Normalisasi matriks keputusan",
            "Perkalian dengan bobot kriteria",
            "Penjumlahan nilai terbobot",
            "Perankingan hasil"
        )

        val TOPSIS_STEPS = listOf(
            "Normalisasi matriks keputusan",
            "Pemberian bobot pada matriks ternormalisasi",
            "Penentuan solusi ideal positif dan negatif",
            "Perhitungan jarak ke solusi ideal",
            "Perhitungan kedekatan relatif",
            "Perankingan berdasarkan kedekatan relatif"
        )

        val WP_STEPS = listOf(
            "Perbaikan bobot kriteria",
            "Perhitungan nilai S",
            "Perhitungan nilai V",
            "Perankingan berdasarkan nilai V"
        )

        val METHOD_COMPLEXITY = mapOf(
            "SAW" to "Rendah",
            "TOPSIS" to "Sedang",
            "WP" to "Sedang",
            "AHP" to "Tinggi",
            "ELECTRE" to "Tinggi",
            "PROMETHEE" to "Tinggi"
        )
    }

    // Navigation Constants
    object Navigation {
        const val HOME_ROUTE = "home"
        const val PROJECT_SETUP_ROUTE = "project_setup"
        const val DATA_INPUT_ROUTE = "data_input"
        const val MATRIX_INPUT_ROUTE = "matrix_input"
        const val CALCULATION_ROUTE = "calculation"
        const val RESULTS_ROUTE = "results"
        const val HISTORY_ROUTE = "history"
        const val SETTINGS_ROUTE = "settings"
        const val ABOUT_ROUTE = "about"
        const val HELP_ROUTE = "help"
    }

    // Preferences Keys
    object PrefsKeys {
        const val LAST_USED_METHOD = "last_used_method"
        const val DEFAULT_DECIMAL_PLACES = "default_decimal_places"
        const val AUTO_BACKUP = "auto_backup"
        const val THEME_MODE = "theme_mode"
        const val LANGUAGE = "language"
        const val FIRST_RUN = "first_run"
        const val TUTORIAL_COMPLETED = "tutorial_completed"
        const val LAST_BACKUP_TIME = "last_backup_time"
    }

    // Animation Constants
    object Animations {
        const val FADE_DURATION = 300L
        const val SLIDE_DURATION = 400L
        const val SCALE_DURATION = 200L
        const val ROTATION_DURATION = 500L
    }
}