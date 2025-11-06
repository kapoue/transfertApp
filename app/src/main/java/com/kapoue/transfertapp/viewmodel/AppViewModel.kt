package com.kapoue.transfertapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import com.kapoue.transfertapp.data.model.App
import com.kapoue.transfertapp.data.repository.AppRepository

/**
 * ViewModel pour gérer l'état et la logique métier de l'application
 * Architecture MVVM selon les spécifications
 */
class AppViewModel(application: Application) : AndroidViewModel(application) {
    
    companion object {
        private const val TAG = "TransfertApp_ViewModel"
    }

    private val repository = AppRepository(application)

    // État de chargement
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // État d'erreur
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Liste des applications
    val apps: StateFlow<List<App>> = repository.getAllApps()
        .onStart { 
            Log.d(TAG, "Début du chargement des applications")
            _isLoading.value = true 
        }
        .onEach { apps ->
            Log.d(TAG, "Applications chargées: ${apps.size}")
            _isLoading.value = false
        }
        .catch { exception ->
            Log.e(TAG, "Erreur lors du chargement des applications: ${exception.message}", exception)
            _errorMessage.value = "Erreur lors du chargement des applications: ${exception.message}"
            _isLoading.value = false
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Compteur d'applications traitées
    val processedAppsCount: StateFlow<Int> = repository.getProcessedAppsCount()
        .onEach { count ->
            Log.d(TAG, "Applications traitées: $count")
        }
        .catch { exception ->
            Log.e(TAG, "Erreur lors du comptage des apps traitées: ${exception.message}", exception)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Compteur total d'applications
    val totalAppsCount: StateFlow<Int> = repository.getTotalAppsCount()
        .onEach { count ->
            Log.d(TAG, "Total applications: $count")
        }
        .catch { exception ->
            Log.e(TAG, "Erreur lors du comptage total des apps: ${exception.message}", exception)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    init {
        Log.i(TAG, "Initialisation du ViewModel")
        initializeApps()
    }

    /**
     * Initialise les applications (scan + base de données)
     * Appelé au démarrage du ViewModel
     */
    private fun initializeApps() {
        Log.i(TAG, "Initialisation des applications")
        
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null
                
                repository.initializeApps()
                Log.i(TAG, "Initialisation des applications terminée")
                
            } catch (exception: Exception) {
                Log.e(TAG, "Erreur lors de l'initialisation: ${exception.message}", exception)
                _errorMessage.value = "Erreur lors de l'initialisation: ${exception.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Cycle le statut "On garde ?" d'une application
     */
    fun cycleKeepStatus(packageName: String) {
        Log.d(TAG, "Demande de cycle keepStatus pour: $packageName")
        
        viewModelScope.launch {
            try {
                repository.cycleKeepStatus(packageName)
                Log.d(TAG, "Cycle keepStatus effectué pour: $packageName")
            } catch (exception: Exception) {
                Log.e(TAG, "Erreur lors du cycle keepStatus pour $packageName: ${exception.message}", exception)
                _errorMessage.value = "Erreur lors de la mise à jour: ${exception.message}"
            }
        }
    }

    /**
     * Cycle le statut "Backupé ?" d'une application
     */
    fun cycleBackupStatus(packageName: String) {
        Log.d(TAG, "Demande de cycle backupStatus pour: $packageName")
        
        viewModelScope.launch {
            try {
                repository.cycleBackupStatus(packageName)
                Log.d(TAG, "Cycle backupStatus effectué pour: $packageName")
            } catch (exception: Exception) {
                Log.e(TAG, "Erreur lors du cycle backupStatus pour $packageName: ${exception.message}", exception)
                _errorMessage.value = "Erreur lors de la mise à jour: ${exception.message}"
            }
        }
    }

    /**
     * Cycle le statut "Réinstallée ?" d'une application
     */
    fun cycleReinstalledStatus(packageName: String) {
        Log.d(TAG, "Demande de cycle reinstalledStatus pour: $packageName")
        
        viewModelScope.launch {
            try {
                repository.cycleReinstalledStatus(packageName)
                Log.d(TAG, "Cycle reinstalledStatus effectué pour: $packageName")
            } catch (exception: Exception) {
                Log.e(TAG, "Erreur lors du cycle reinstalledStatus pour $packageName: ${exception.message}", exception)
                _errorMessage.value = "Erreur lors de la mise à jour: ${exception.message}"
            }
        }
    }

    /**
     * Rafraîchit la liste des applications (nouveau scan)
     */
    fun refreshApps() {
        Log.i(TAG, "Demande de rafraîchissement des applications")
        initializeApps()
    }

    /**
     * Efface le message d'erreur
     */
    fun clearError() {
        Log.d(TAG, "Effacement du message d'erreur")
        _errorMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        Log.i(TAG, "ViewModel détruit")
    }
}