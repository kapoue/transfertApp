package com.kapoue.transfertapp.data.repository

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.kapoue.transfertapp.data.database.AppDatabase
import com.kapoue.transfertapp.data.database.AppDao
import com.kapoue.transfertapp.data.database.AppEntity
import com.kapoue.transfertapp.data.model.App
import com.kapoue.transfertapp.data.model.Status
import com.kapoue.transfertapp.utils.AppScanner

/**
 * Repository pour gérer les données des applications
 * Couche d'abstraction entre le ViewModel et les sources de données (Room + AppScanner)
 */
class AppRepository(context: Context) {
    
    companion object {
        private const val TAG = "TransfertApp_Repository"
    }

    private val appDao: AppDao = AppDatabase.getDatabase(context).appDao()
    private val appScanner: AppScanner = AppScanner(context)

    /**
     * Récupère toutes les applications avec leurs icônes
     * Combine les données de la base avec les icônes du système
     */
    fun getAllApps(): Flow<List<App>> {
        Log.d(TAG, "Récupération de toutes les applications")
        
        return appDao.getAllApps().map { entities ->
            entities.map { entity ->
                val app = entity.toApp()
                // Recharge l'icône depuis le système
                val icon = appScanner.getAppIcon(entity.packageName)
                app.copy(icon = icon)
            }
        }
    }

    /**
     * Récupère le nombre d'applications traitées
     */
    fun getProcessedAppsCount(): Flow<Int> {
        Log.d(TAG, "Récupération du nombre d'apps traitées")
        return appDao.getProcessedAppsCount()
    }

    /**
     * Récupère le nombre total d'applications
     */
    fun getTotalAppsCount(): Flow<Int> {
        Log.d(TAG, "Récupération du nombre total d'apps")
        return appDao.getTotalAppsCount()
    }

    /**
     * Initialise la base de données avec le scan des applications
     * Appelé au premier lancement ou pour détecter de nouvelles apps
     */
    suspend fun initializeApps(): Unit = withContext(Dispatchers.IO) {
        Log.i(TAG, "Initialisation des applications")
        
        try {
            // Scan des applications installées
            val scannedApps = appScanner.scanInstalledApps()
            Log.d(TAG, "Applications scannées: ${scannedApps.size}")
            
            // Récupération des package names déjà en base
            val existingPackageNames = appDao.getAllPackageNames().toSet()
            Log.d(TAG, "Applications déjà en base: ${existingPackageNames.size}")
            
            // Filtrage des nouvelles applications
            val newApps = scannedApps.filter { app ->
                !existingPackageNames.contains(app.packageName)
            }
            
            if (newApps.isNotEmpty()) {
                Log.i(TAG, "Nouvelles applications détectées: ${newApps.size}")
                newApps.forEach { app ->
                    Log.d(TAG, "Nouvelle app: ${app.name} (${app.packageName})")
                }
                
                // Insertion des nouvelles applications
                val newEntities = newApps.map { AppEntity.fromApp(it) }
                appDao.insertApps(newEntities)
                Log.i(TAG, "Nouvelles applications ajoutées en base")
            } else {
                Log.d(TAG, "Aucune nouvelle application détectée")
            }
            
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de l'initialisation des applications: ${e.message}", e)
        }
    }

    /**
     * Met à jour le statut "On garde ?" d'une application
     */
    suspend fun updateKeepStatus(packageName: String, status: Status?): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Mise à jour keepStatus pour $packageName: $status")
        
        try {
            appDao.updateKeepStatus(packageName, status?.toInt())
            Log.d(TAG, "KeepStatus mis à jour avec succès")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la mise à jour du keepStatus: ${e.message}", e)
        }
    }

    /**
     * Met à jour le statut "Backupé ?" d'une application
     */
    suspend fun updateBackupStatus(packageName: String, status: Status?): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Mise à jour backupStatus pour $packageName: $status")
        
        try {
            appDao.updateBackupStatus(packageName, status?.toInt())
            Log.d(TAG, "BackupStatus mis à jour avec succès")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la mise à jour du backupStatus: ${e.message}", e)
        }
    }

    /**
     * Met à jour le statut "Réinstallée ?" d'une application
     */
    suspend fun updateReinstalledStatus(packageName: String, status: Status?): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Mise à jour reinstalledStatus pour $packageName: $status")
        
        try {
            appDao.updateReinstalledStatus(packageName, status?.toInt())
            Log.d(TAG, "ReinstalledStatus mis à jour avec succès")
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la mise à jour du reinstalledStatus: ${e.message}", e)
        }
    }

    /**
     * Cycle le statut "On garde ?" d'une application
     */
    suspend fun cycleKeepStatus(packageName: String): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Cycle keepStatus pour $packageName")
        
        try {
            val currentApp = appDao.getAppByPackageName(packageName)
            if (currentApp != null) {
                val currentStatus = currentApp.keepStatus?.let { Status.fromInt(it) }
                val newStatus = Status.cycle(currentStatus)
                updateKeepStatus(packageName, newStatus)
                Log.d(TAG, "Cycle keepStatus: $currentStatus → $newStatus")
            } else {
                Log.w(TAG, "Application non trouvée pour le cycle keepStatus: $packageName")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du cycle keepStatus: ${e.message}", e)
        }
    }

    /**
     * Cycle le statut "Backupé ?" d'une application
     */
    suspend fun cycleBackupStatus(packageName: String): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Cycle backupStatus pour $packageName")
        
        try {
            val currentApp = appDao.getAppByPackageName(packageName)
            if (currentApp != null) {
                val currentStatus = currentApp.backupStatus?.let { Status.fromInt(it) }
                val newStatus = Status.cycle(currentStatus)
                updateBackupStatus(packageName, newStatus)
                Log.d(TAG, "Cycle backupStatus: $currentStatus → $newStatus")
            } else {
                Log.w(TAG, "Application non trouvée pour le cycle backupStatus: $packageName")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du cycle backupStatus: ${e.message}", e)
        }
    }

    /**
     * Cycle le statut "Réinstallée ?" d'une application
     */
    suspend fun cycleReinstalledStatus(packageName: String): Unit = withContext(Dispatchers.IO) {
        Log.d(TAG, "Cycle reinstalledStatus pour $packageName")
        
        try {
            val currentApp = appDao.getAppByPackageName(packageName)
            if (currentApp != null) {
                val currentStatus = currentApp.reinstalledStatus?.let { Status.fromInt(it) }
                val newStatus = Status.cycle(currentStatus)
                updateReinstalledStatus(packageName, newStatus)
                Log.d(TAG, "Cycle reinstalledStatus: $currentStatus → $newStatus")
            } else {
                Log.w(TAG, "Application non trouvée pour le cycle reinstalledStatus: $packageName")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du cycle reinstalledStatus: ${e.message}", e)
        }
    }
}