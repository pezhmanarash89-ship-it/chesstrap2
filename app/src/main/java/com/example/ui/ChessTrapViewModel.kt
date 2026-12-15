package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.CategorySummary
import com.example.data.ChessTrapDatabase
import com.example.data.ChessTrapRepository
import com.example.data.DifficultyLevel
import com.example.data.OpeningWithStats
import com.example.data.TacticalTheme
import com.example.data.TrapItem
import com.example.data.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AccessFilter {
    ALL,
    FREE_ONLY,
    LOCKED_ONLY
}

data class SearchFilterState(
    val query: String = "",
    val difficulty: DifficultyLevel? = null,
    val theme: TacticalTheme? = null,
    val side: String? = null, // "WHITE" / "BLACK" / null
    val access: AccessFilter = AccessFilter.ALL,
    val favoritesOnly: Boolean = false
)

sealed class ActivationUiState {
    data object Idle : ActivationUiState()
    data object Error : ActivationUiState()
    data object Success : ActivationUiState()
}

class ChessTrapViewModel(application: Application) : AndroidViewModel(application) {
    private val database = ChessTrapDatabase.getInstance(application)
    private val prefs = UserPreferencesRepository(application)
    private val repository = ChessTrapRepository(application, database.chessTrapDao(), prefs)

    private val _isSeeded = MutableStateFlow(false)
    val isSeeded: StateFlow<Boolean> = _isSeeded.asStateFlow()

    val isPremiumActivated: StateFlow<Boolean> = repository.isPremiumActivated
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val appLanguage: StateFlow<AppLanguage> = repository.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.EN)

    val categories: StateFlow<List<CategorySummary>> = repository.observeCategorySummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOpenings: StateFlow<List<OpeningWithStats>> = repository.observeAllOpeningsWithStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTraps: StateFlow<List<TrapItem>> = repository.observeAllTraps()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _homeQuery = MutableStateFlow("")
    val homeQuery: StateFlow<String> = _homeQuery.asStateFlow()

    val filteredHomeOpenings: StateFlow<List<OpeningWithStats>> =
        combine(allOpenings, _homeQuery) { openings, query ->
            val q = query.trim()
            if (q.isEmpty()) emptyList()
            else openings.filter { op ->
                op.nameEn.contains(q, ignoreCase = true) ||
                    op.nameFa.contains(q, ignoreCase = true) ||
                    op.ecoCode.contains(q, ignoreCase = true) ||
                    op.mainMoves.contains(q, ignoreCase = true)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchFilters = MutableStateFlow(SearchFilterState())
    val searchFilters: StateFlow<SearchFilterState> = _searchFilters.asStateFlow()

    val filteredTraps: StateFlow<List<TrapItem>> =
        combine(allTraps, _searchFilters) { traps, f ->
            val q = f.query.trim()
            traps.filter { trap ->
                val matchesQuery = q.isEmpty() ||
                    trap.nameEn.contains(q, ignoreCase = true) ||
                    trap.nameFa.contains(q, ignoreCase = true) ||
                    trap.openingNameEn.contains(q, ignoreCase = true) ||
                    trap.openingNameFa.contains(q, ignoreCase = true) ||
                    trap.ecoCode.contains(q, ignoreCase = true) ||
                    trap.variationEn.contains(q, ignoreCase = true) ||
                    trap.variationFa.contains(q, ignoreCase = true) ||
                    trap.tacticalTheme.labelEn.contains(q, ignoreCase = true) ||
                    trap.tacticalTheme.labelFa.contains(q, ignoreCase = true)

                val matchesDiff = f.difficulty == null || trap.difficulty == f.difficulty
                val matchesTheme = f.theme == null || trap.tacticalTheme == f.theme
                val matchesSide = f.side == null || trap.side.equals(f.side, ignoreCase = true)
                val matchesAccess = when (f.access) {
                    AccessFilter.ALL -> true
                    AccessFilter.FREE_ONLY -> trap.isUnlocked
                    AccessFilter.LOCKED_ONLY -> !trap.isUnlocked
                }
                val matchesFav = !f.favoritesOnly || trap.isFavorite

                matchesQuery && matchesDiff && matchesTheme && matchesSide && matchesAccess && matchesFav
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activationState = MutableStateFlow<ActivationUiState>(ActivationUiState.Idle)
    val activationState: StateFlow<ActivationUiState> = _activationState.asStateFlow()

    private val _importStatus = MutableStateFlow<String?>(null)
    val importStatus: StateFlow<String?> = _importStatus.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDatabaseSeeded()
            _isSeeded.value = true
        }
    }

    fun updateHomeQuery(query: String) {
        _homeQuery.value = query
    }

    fun updateSearchFilters(transform: (SearchFilterState) -> SearchFilterState) {
        _searchFilters.value = transform(_searchFilters.value)
    }

    fun resetSearchFilters() {
        _searchFilters.value = SearchFilterState()
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (appLanguage.value == AppLanguage.EN) AppLanguage.FA else AppLanguage.EN
            repository.setLanguage(next)
        }
    }

    fun activateCode(code: String) {
        viewModelScope.launch {
            val ok = repository.activateWithCode(code)
            _activationState.value = if (ok) ActivationUiState.Success else ActivationUiState.Error
        }
    }

    fun resetActivationFeedback() {
        _activationState.value = ActivationUiState.Idle
    }

    fun toggleFavorite(trapId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(trapId)
        }
    }

    fun markStudied(trapId: String) {
        viewModelScope.launch {
            repository.markStudied(trapId)
        }
    }

    fun markPracticed(trapId: String) {
        viewModelScope.launch {
            repository.markPracticed(trapId)
        }
    }

    fun importTrapsFromUri(uri: Uri) {
        viewModelScope.launch {
            val jsonText = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
            }.getOrNull()

            if (jsonText.isNullOrBlank()) {
                _importStatus.value = "Could not read selected JSON file."
                return@launch
            }

            val result = repository.importTrapsFromJsonString(jsonText)
            _importStatus.value = buildString {
                append("Imported ${result.importedCount} verified traps.")
                if (result.skippedCount > 0) {
                    append(" Skipped ${result.skippedCount} invalid entries.")
                }
            }
        }
    }

    fun clearImportStatus() {
        _importStatus.value = null
    }

    fun observeOpeningsForCategory(categoryId: String): Flow<List<OpeningWithStats>> =
        repository.observeOpeningsForCategory(categoryId)

    fun observeOpening(openingId: String): Flow<OpeningWithStats?> =
        repository.observeOpening(openingId)

    fun observeTrapsForOpening(openingId: String): Flow<List<TrapItem>> =
        repository.observeTrapsForOpening(openingId)

    fun observeTrap(trapId: String): Flow<TrapItem?> =
        repository.observeTrap(trapId)
}
