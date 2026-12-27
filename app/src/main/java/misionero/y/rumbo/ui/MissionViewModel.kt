package misionero.y.rumbo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import misionero.y.rumbo.data.MissionRepository
import misionero.y.rumbo.data.SyncResult
import misionero.y.rumbo.data.UserPreferences
import misionero.y.rumbo.data.UserPrefsState
import misionero.y.rumbo.model.ContentManifest
import misionero.y.rumbo.model.MissionEdition
import misionero.y.rumbo.model.MissionStory
import misionero.y.rumbo.model.QuarterData
import misionero.y.rumbo.model.ReaderTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val isLoading: Boolean = true,
    val manifest: ContentManifest? = null,
    val quarter: QuarterData? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val error: String? = null
)

class MissionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MissionRepository(application.applicationContext)
    private val preferences = UserPreferences(application.applicationContext)

    val userPrefs: StateFlow<UserPrefsState> = preferences.state.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefsState()
    )

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadContent()
    }

    fun loadContent(quarterId: String? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val manifest = repository.loadManifest()
                val targetQuarterId = quarterId
                    ?: manifest.quarters.firstOrNull()?.quarterId
                    ?: "2027-q1"
                val lang = userPrefs.value.selectedLanguage
                val quarter = repository.loadQuarter(targetQuarterId, lang)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    manifest = manifest,
                    quarter = quarter,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "No se pudo cargar el contenido del trimestre"
                )
            }
        }
    }

    fun syncRemote() {
        if (_uiState.value.isSyncing) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true, syncMessage = null)
            when (val result = repository.syncFromRemote(userPrefs.value.selectedLanguage)) {
                is SyncResult.Success -> {
                    val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                    preferences.setLastSyncedAt(now)
                    loadContent(_uiState.value.quarter?.quarterId)
                    _uiState.value = _uiState.value.copy(
                        isSyncing = false,
                        syncMessage = "Contenido actualizado (${result.updatedQuarters} trimestre)"
                    )
                }
                is SyncResult.NotConfigured -> {
                    _uiState.value = _uiState.value.copy(
                        isSyncing = false,
                        syncMessage = "Modo offline activo. Configura tu URL remota en RemoteContentConfig para actualizar desde GitHub Pages."
                    )
                }
                is SyncResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSyncing = false,
                        syncMessage = "Sin conexión: usando contenido guardado (${result.message})"
                    )
                }
            }
        }
    }

    fun clearSyncMessage() {
        _uiState.value = _uiState.value.copy(syncMessage = null)
    }

    fun selectEdition(edition: MissionEdition) {
        viewModelScope.launch { preferences.setSelectedEdition(edition) }
    }

    fun toggleStoryRead(storyId: String) {
        viewModelScope.launch { preferences.toggleStoryRead(storyId) }
    }

    fun increaseFontSize() {
        viewModelScope.launch { preferences.setFontSize(userPrefs.value.fontSizeSp + 2f) }
    }

    fun decreaseFontSize() {
        viewModelScope.launch { preferences.setFontSize(userPrefs.value.fontSizeSp - 2f) }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch { preferences.setReaderTheme(theme) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { preferences.setKeepScreenOn(enabled) }
    }

    fun findStoryById(storyId: String): Pair<MissionStory, List<MissionStory>>? {
        val quarter = _uiState.value.quarter ?: return null
        quarter.adults.firstOrNull { it.id == storyId }?.let { return it to quarter.adults }
        quarter.children.firstOrNull { it.id == storyId }?.let { return it to quarter.children }
        return null
    }

    /**
     * Encuentra el relato correspondiente al sábado actual o al próximo sábado.
     */
    fun getFeaturedStory(stories: List<MissionStory>): Pair<MissionStory, Boolean>? {
        if (stories.isEmpty()) return null
        val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val exact = stories.firstOrNull { it.sabbathDate == todayIso }
        if (exact != null) return exact to true
        val upcoming = stories.firstOrNull { it.sabbathDate > todayIso }
        if (upcoming != null) return upcoming to false
        return stories.first() to false
    }
}
