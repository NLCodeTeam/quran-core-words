package app.qurancorewords

import kotlinx.serialization.Serializable

@Serializable
data object Home

@Serializable
data object Study

@Serializable
data object Catalog

@Serializable
data object Quiz

@Serializable
data class WordDetail(val wordId: Int)

@Serializable
data object Settings

@Serializable
data object About

@Serializable
data class WordReferences(val wordId: Int)

@Serializable
data object Names

@Serializable
data object Statistics

@Serializable
data object CardProgress
