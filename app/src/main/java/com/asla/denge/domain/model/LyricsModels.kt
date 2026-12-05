package com.asla.denge.domain.model

data class LyricsLine(
    val timeMs: Long?,
    val text: String,
    val romanized: String? = null,
)

data class LyricsResult(
    val videoId: String,
    val lines: List<LyricsLine>,
    val isSynced: Boolean,
    val hasNonLatin: Boolean,
    val source: String = "LRCLIB",
)

sealed interface LyricsUiState {
    data object Idle : LyricsUiState
    data object Loading : LyricsUiState
    data class Loaded(val result: LyricsResult) : LyricsUiState
    data object NotFound : LyricsUiState
}

