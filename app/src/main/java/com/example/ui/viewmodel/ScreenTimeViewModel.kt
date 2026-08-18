package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AppManagerRepository
import com.example.model.AppCategory
import com.example.model.AppLimitItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppViewTab {
    VISIBLE_APPS,
    HIDDEN_VAULT,
    ALL_APPS
}

data class ScreenTimeUiState(
    val selectedTab: AppViewTab = AppViewTab.VISIBLE_APPS,
    val selectedCategory: AppCategory = AppCategory.ALL,
    val searchQuery: String = "",
    val editingApp: AppLimitItem? = null,
    val isAddAppDialogOpen: Boolean = false,
    val isSimulatingActive: Boolean = false,
    val simulatingApp: AppLimitItem? = null,
    val simulationElapsedSeconds: Int = 0,
    val hasUsagePermission: Boolean = false,
    val hasOverlayPermission: Boolean = false,
    val userMessage: String? = null
)

class ScreenTimeViewModel(
    private val repository: AppManagerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScreenTimeUiState())
    val uiState: StateFlow<ScreenTimeUiState> = _uiState.asStateFlow()

    private var simulationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.initializeDefaultAppsIfNeeded()
            checkUsagePermission()
        }
    }

    val appsList: StateFlow<List<AppLimitItem>> = repository.allApps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val filteredApps: StateFlow<List<AppLimitItem>> = combine(
        appsList,
        _uiState
    ) { apps, state ->
        apps.filter { app ->
            val matchesCategory = state.selectedCategory == AppCategory.ALL ||
                    app.category.equals(state.selectedCategory.displayName, ignoreCase = true)
            val matchesSearch = state.searchQuery.isBlank() ||
                    app.appName.contains(state.searchQuery, ignoreCase = true) ||
                    app.category.contains(state.searchQuery, ignoreCase = true)

            val matchesTab = when (state.selectedTab) {
                AppViewTab.VISIBLE_APPS -> !app.isHidden
                AppViewTab.HIDDEN_VAULT -> app.isHidden
                AppViewTab.ALL_APPS -> true
            }

            matchesCategory && matchesSearch && matchesTab
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectTab(tab: AppViewTab) {
        _uiState.value = _uiState.value.copy(selectedTab = tab)
    }

    fun selectCategory(category: AppCategory) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun openThresholdDialog(app: AppLimitItem) {
        _uiState.value = _uiState.value.copy(editingApp = app)
    }

    fun dismissThresholdDialog() {
        _uiState.value = _uiState.value.copy(editingApp = null)
    }

    fun updateAppThreshold(packageName: String, newThresholdMinutes: Int) {
        viewModelScope.launch {
            repository.updateThreshold(packageName, newThresholdMinutes)
            _uiState.value = _uiState.value.copy(
                editingApp = null,
                userMessage = "Threshold updated to ${newThresholdMinutes}m. App restored!"
            )
        }
    }

    fun addQuickTime(packageName: String, additionalMinutes: Int) {
        viewModelScope.launch {
            repository.addScreenTime(packageName, additionalMinutes)
        }
    }

    fun resetAppUsage(packageName: String) {
        viewModelScope.launch {
            repository.setScreenTime(packageName, 0)
            _uiState.value = _uiState.value.copy(userMessage = "Usage reset to 0m")
        }
    }

    fun resetAllAppsUsage() {
        viewModelScope.launch {
            repository.resetAllScreenTime()
            _uiState.value = _uiState.value.copy(userMessage = "All daily screen time meters reset")
        }
    }

    fun toggleManualHide(packageName: String, hide: Boolean) {
        viewModelScope.launch {
            repository.toggleManualHide(packageName, hide)
        }
    }

    fun deleteApp(packageName: String) {
        viewModelScope.launch {
            repository.deleteApp(packageName)
        }
    }

    fun openAddAppDialog() {
        _uiState.value = _uiState.value.copy(isAddAppDialogOpen = true)
    }

    fun dismissAddAppDialog() {
        _uiState.value = _uiState.value.copy(isAddAppDialogOpen = false)
    }

    fun addNewApp(name: String, category: String, limitMinutes: Int) {
        viewModelScope.launch {
            val pkg = "custom." + name.lowercase().replace(" ", "")
            val colors = listOf(0xFF6366F1, 0xFFEC4899, 0xFF14B8A6, 0xFFF59E0B, 0xFF8B5CF6)
            val randomColor = colors.random()
            repository.addNewApp(
                appName = name,
                packageName = pkg,
                category = category,
                timeLimitMinutes = limitMinutes,
                colorHex = randomColor
            )
            _uiState.value = _uiState.value.copy(
                isAddAppDialogOpen = false,
                userMessage = "App \"$name\" added with ${limitMinutes}m limit."
            )
        }
    }

    fun startLiveSimulation(app: AppLimitItem) {
        simulationJob?.cancel()
        _uiState.value = _uiState.value.copy(
            isSimulatingActive = true,
            simulatingApp = app,
            simulationElapsedSeconds = 0
        )

        simulationJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val currentSec = _uiState.value.simulationElapsedSeconds + 1
                _uiState.value = _uiState.value.copy(simulationElapsedSeconds = currentSec)
                
                // Add 1 minute to app usage every 3 seconds in simulation mode for quick real-time testing
                if (currentSec % 3 == 0) {
                    repository.addScreenTime(app.packageName, 1)
                }
            }
        }
    }

    fun stopLiveSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        _uiState.value = _uiState.value.copy(
            isSimulatingActive = false,
            simulatingApp = null,
            simulationElapsedSeconds = 0
        )
    }

    fun checkUsagePermission() {
        val hasUsage = repository.hasUsageStatsPermission()
        val hasOverlay = repository.hasOverlayPermission()
        
        _uiState.value = _uiState.value.copy(
            hasUsagePermission = hasUsage,
            hasOverlayPermission = hasOverlay
        )
    }

    fun requestUsagePermission() {
        repository.openUsageAccessSettings()
    }
    
    fun requestOverlayPermission() {
        repository.openOverlaySettings()
    }

    fun scanDeviceApps() {
        viewModelScope.launch {
            val count = repository.scanAndImportInstalledApps()
            _uiState.value = _uiState.value.copy(
                userMessage = "Imported $count installed device apps."
            )
        }
    }

    fun syncUsageStats() {
        viewModelScope.launch {
            val success = repository.syncRealUsageStats()
            if (success) {
                _uiState.value = _uiState.value.copy(userMessage = "Synced live Android screen time stats!")
            } else {
                _uiState.value = _uiState.value.copy(userMessage = "Usage stats permission required for live device sync.")
            }
        }
    }

    fun clearUserMessage() {
        _uiState.value = _uiState.value.copy(userMessage = null)
    }

    class Factory(private val repository: AppManagerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ScreenTimeViewModel(repository) as T
        }
    }
}
