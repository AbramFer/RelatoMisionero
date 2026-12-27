package misionero.y.rumbo.model

import kotlinx.serialization.Serializable

@Serializable
data class ContentManifest(
    val version: Int = 1,
    val updatedAt: String = "",
    val defaultLanguage: String = "es",
    val supportedLanguages: List<String> = listOf("es"),
    val quarters: List<QuarterSummary> = emptyList()
)

@Serializable
data class QuarterSummary(
    val quarterId: String,
    val year: Int,
    val quarter: Int,
    val title: String,
    val subtitle: String = "",
    val division: String = "",
    val languages: Map<String, String> = emptyMap()
)

@Serializable
data class QuarterData(
    val quarterId: String,
    val year: Int,
    val quarter: Int,
    val language: String = "es",
    val title: String,
    val subtitle: String = "",
    val division: String = "",
    val divisionSummary: String = "",
    val editorNote: String = "",
    val coverImageUrl: String = "",
    val videoPlaylistUrl: String = "",
    val projects: List<MissionProject> = emptyList(),
    val divisionStats: DivisionStats? = null,
    val adults: List<MissionStory> = emptyList(),
    val children: List<MissionStory> = emptyList()
) {
    fun storiesFor(edition: MissionEdition): List<MissionStory> = when (edition) {
        MissionEdition.ADULTS -> adults
        MissionEdition.CHILDREN -> children
    }
}

@Serializable
data class MissionProject(
    val country: String,
    val city: String = "",
    val title: String
)

@Serializable
data class DivisionStats(
    val churches: Int = 0,
    val companies: Int = 0,
    val members: Int = 0,
    val population: Long = 0
)

@Serializable
data class MissionStory(
    val id: String,
    val weekNumber: Int,
    val sabbathDate: String,
    val dateLabel: String,
    val country: String,
    val countryCode: String = "",
    val title: String,
    val protagonist: String = "",
    val summary: String = "",
    val paragraphs: List<String> = emptyList(),
    val fastFacts: List<String> = emptyList(),
    val offeringNote: String = "",
    val videoUrl: String = "",
    val imageUrl: String = "",
    val isThirteenthSabbath: Boolean = false
) {
    val estimatedMinutes: Int
        get() {
            val words = paragraphs.sumOf { it.split(Regex("\\s+")).size }
            return (words / 180).coerceAtLeast(1)
        }

    val flagEmoji: String
        get() = when (countryCode.uppercase()) {
            "CI" -> "\uD83C\uDDE8\uD83C\uDDEE"
            "CV" -> "\uD83C\uDDE8\uD83C\uDDFB"
            "GQ" -> "\uD83C\uDDEC\uD83C\uDDF6"
            "CM" -> "\uD83C\uDDE8\uD83C\uDDF2"
            "GH" -> "\uD83C\uDDEC\uD83C\uDDED"
            "NG" -> "\uD83C\uDDF3\uD83C\uDDEC"
            "IN" -> "\uD83C\uDDEE\uD83C\uDDF3"
            else -> "\uD83C\uDF0D"
        }
}

enum class MissionEdition(val key: String, val labelEs: String) {
    ADULTS("adults", "Adultos"),
    CHILDREN("children", "Infantil");

    companion object {
        fun fromKey(key: String?): MissionEdition =
            entries.firstOrNull { it.key == key } ?: ADULTS
    }
}

enum class ReaderTheme(val key: String, val labelEs: String) {
    LIGHT("light", "Claro"),
    SEPIA("sepia", "Sepia"),
    DARK("dark", "Oscuro");

    companion object {
        fun fromKey(key: String?): ReaderTheme =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}
