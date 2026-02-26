package com.pepite.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pepite.app.data.local.PepiteDatabase
import com.pepite.app.data.local.PreferencesManager
import com.pepite.app.data.model.Pepite
import com.pepite.app.data.model.Scan
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PepiteDatabase.getDatabase(application)
    private val pepiteDao = database.pepiteDao()
    private val scanDao = database.scanDao()
    val preferencesManager = PreferencesManager(application)

    // State flows
    val allPepites: StateFlow<List<Pepite>> = pepiteDao.getAllPepites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<Pepite>> = pepiteDao.getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val trashedItems: StateFlow<List<Pepite>> = pepiteDao.getTrashed()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allScans: StateFlow<List<Scan>> = scanDao.getAllScans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalProfit: StateFlow<Double> = pepiteDao.getTotalProfit()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val pepiteCount: StateFlow<Int> = pepiteDao.getPepiteCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val scanCount: StateFlow<Int> = scanDao.getScanCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val onboardingCompleted: StateFlow<Boolean> = preferencesManager.onboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isLoggedIn: StateFlow<Boolean> = preferencesManager.isLoggedIn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val tutorialShown: StateFlow<Boolean> = preferencesManager.tutorialShown
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Selected pepite for detail screen
    private val _selectedPepite = MutableStateFlow<Pepite?>(null)
    val selectedPepite: StateFlow<Pepite?> = _selectedPepite.asStateFlow()

    // Pepites for a specific scan
    private val _scanPepites = MutableStateFlow<List<Pepite>>(emptyList())
    val scanPepites: StateFlow<List<Pepite>> = _scanPepites.asStateFlow()

    fun loadPepiteById(id: Long) {
        viewModelScope.launch {
            _selectedPepite.value = pepiteDao.getPepiteById(id)
        }
    }

    fun loadPepitesByScan(scanId: Long) {
        viewModelScope.launch {
            pepiteDao.getPepitesByScan(scanId).collect { pepites ->
                _scanPepites.value = pepites
            }
        }
    }

    fun toggleFavorite(pepiteId: Long) {
        viewModelScope.launch {
            val pepite = pepiteDao.getPepiteById(pepiteId) ?: return@launch
            pepiteDao.setFavorite(pepiteId, !pepite.isFavorite)
            // Refresh selected pepite if it's the same
            if (_selectedPepite.value?.id == pepiteId) {
                _selectedPepite.value = pepiteDao.getPepiteById(pepiteId)
            }
        }
    }

    fun setFavorite(pepiteId: Long) {
        viewModelScope.launch {
            pepiteDao.setFavorite(pepiteId, true)
        }
    }

    fun moveToTrash(pepiteId: Long) {
        viewModelScope.launch {
            pepiteDao.setTrashed(pepiteId, true)
        }
    }

    fun restoreFromTrash(pepiteId: Long) {
        viewModelScope.launch {
            pepiteDao.setTrashed(pepiteId, false)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            pepiteDao.emptyTrash()
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesManager.setOnboardingCompleted(true)
        }
    }

    fun login() {
        viewModelScope.launch {
            preferencesManager.setLoggedIn(true)
        }
    }

    fun logout() {
        viewModelScope.launch {
            preferencesManager.setLoggedIn(false)
        }
    }

    fun completeTutorial() {
        viewModelScope.launch {
            preferencesManager.setTutorialShown(true)
        }
    }
}
