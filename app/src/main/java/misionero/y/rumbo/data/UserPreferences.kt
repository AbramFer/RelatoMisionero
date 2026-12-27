package misionero.y.rumbo.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import misionero.y.rumbo.model.MissionEdition
import misionero.y.rumbo.model.ReaderTheme
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "relato_misionero_prefs")

fun defaultDeviceLanguageCode(): String = when (Locale.getDefault().language.lowercase()) {
    "en" -> "en"
    "pt" -> "pt"
    else -> "es"
}

data class UserPrefsState(
    val fontSizeSp: Float = 18f,
    val readerTheme: ReaderTheme = ReaderTheme.LIGHT,
    val keepScreenOn: Boolean = true,
    val selectedEdition: MissionEdition = MissionEdition.ADULTS,
    val selectedLanguage: String = defaultDeviceLanguageCode(),
    val readStoryIds: Set<String> = emptySet(),
    val lastSyncedAt: String = ""
)

class UserPreferences(private val context: Context) {

    private object Keys {
        val FONT_SIZE = floatPreferencesKey("font_size_sp")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SELECTED_EDITION = stringPreferencesKey("selected_edition")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val READ_STORY_IDS = stringSetPreferencesKey("read_story_ids")
        val LAST_SYNCED_AT = stringPreferencesKey("last_synced_at")
    }

    val state: Flow<UserPrefsState> = context.dataStore.data.map { prefs ->
        UserPrefsState(
            fontSizeSp = prefs[Keys.FONT_SIZE] ?: 18f,
            readerTheme = ReaderTheme.fromKey(prefs[Keys.READER_THEME]),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            selectedEdition = MissionEdition.fromKey(prefs[Keys.SELECTED_EDITION]),
            selectedLanguage = prefs[Keys.SELECTED_LANGUAGE] ?: defaultDeviceLanguageCode(),
            readStoryIds = prefs[Keys.READ_STORY_IDS] ?: emptySet(),
            lastSyncedAt = prefs[Keys.LAST_SYNCED_AT] ?: ""
        )
    }

    suspend fun setFontSize(sp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = sp.coerceIn(14f, 28f) }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        context.dataStore.edit { it[Keys.READER_THEME] = theme.key }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setSelectedEdition(edition: MissionEdition) {
        context.dataStore.edit { it[Keys.SELECTED_EDITION] = edition.key }
    }

    suspend fun setSelectedLanguage(languageCode: String) {
        context.dataStore.edit { it[Keys.SELECTED_LANGUAGE] = languageCode }
    }

    suspend fun toggleStoryRead(storyId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.READ_STORY_IDS] ?: emptySet()
            prefs[Keys.READ_STORY_IDS] = if (storyId in current) {
                current - storyId
            } else {
                current + storyId
            }
        }
    }

    suspend fun setLastSyncedAt(timestamp: String) {
        context.dataStore.edit { it[Keys.LAST_SYNCED_AT] = timestamp }
    }
}
