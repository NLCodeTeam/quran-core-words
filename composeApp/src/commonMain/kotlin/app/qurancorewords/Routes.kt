package app.qurancorewords

import kotlinx.serialization.Serializable

@Serializable
data object Home

@Serializable
data object HomeGraph

@Serializable
data object Study

@Serializable
data object Catalog

@Serializable
data object CatalogGraph

@Serializable
data object Quiz

@Serializable
data object QuizGraph

@Serializable
data class WordDetail(val wordId: Int)

@Serializable
data object Settings

@Serializable
data object SettingsGraph

@Serializable
data object About

@Serializable
data class WordReferences(val wordId: Int)

@Serializable
data object Names

@Serializable
data object NamesGraph

@Serializable
data object Statistics

@Serializable
data object CardProgress
