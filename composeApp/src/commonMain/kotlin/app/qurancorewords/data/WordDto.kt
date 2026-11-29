package app.qurancorewords.data

import kotlinx.serialization.Serializable

@Serializable
data class WordsFile(
    val version: Int,
    val source: String,
    val words: List<WordDto>,
)

@Serializable
data class WordDto(
    val id: Int,
    val arabic: String,
    val russian: String,
    val sourcePage: Int,
    val references: List<String> = emptyList(),
)

@Serializable
data class QuranVersesFile(
    val source: String,
    val notice: String,
    val verses: Map<String, String>,
)
