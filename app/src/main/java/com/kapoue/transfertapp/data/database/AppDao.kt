package com.kapoue.transfertapp.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import android.util.Log

/**
 * DAO (Data Access Object) pour les opérations sur la table des applications
 * Utilise Flow pour les observations réactives des données
 */
@Dao
interface AppDao {
    companion object {
        private const val TAG = "TransfertApp_AppDao"
    }

    /**
     * Récupère toutes les applications triées par nom (ordre alphabétique)
     * Utilise Flow pour les mises à jour automatiques de l'UI
     */
    @Query("SELECT * FROM apps ORDER BY name ASC")
    fun getAllApps(): Flow<List<AppEntity>>

    /**
     * Récupère une application par son package name
     */
    @Query("SELECT * FROM apps WHERE package_name = :packageName")
    suspend fun getAppByPackageName(packageName: String): AppEntity?

    /**
     * Insère une nouvelle application
     * En cas de conflit (même package_name), remplace l'ancienne
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: AppEntity)

    /**
     * Insère plusieurs applications en une seule transaction
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<AppEntity>)

    /**
     * Met à jour une application existante
     */
    @Update
    suspend fun updateApp(app: AppEntity)

    /**
     * Met à jour seulement le statut "On garde ?" d'une application
     */
    @Query("UPDATE apps SET keep_status = :keepStatus WHERE package_name = :packageName")
    suspend fun updateKeepStatus(packageName: String, keepStatus: Int?)

    /**
     * Met à jour seulement le statut "Backupé ?" d'une application
     */
    @Query("UPDATE apps SET backup_status = :backupStatus WHERE package_name = :packageName")
    suspend fun updateBackupStatus(packageName: String, backupStatus: Int?)

    /**
     * Met à jour seulement le statut "Réinstallée ?" d'une application
     */
    @Query("UPDATE apps SET reinstalled_status = :reinstalledStatus WHERE package_name = :packageName")
    suspend fun updateReinstalledStatus(packageName: String, reinstalledStatus: Int?)

    /**
     * Compte le nombre d'applications "traitées" (keepStatus défini et != UNKNOWN)
     * Utilisé pour le compteur dans l'interface
     */
    @Query("SELECT COUNT(*) FROM apps WHERE keep_status IS NOT NULL AND keep_status != 0")
    fun getProcessedAppsCount(): Flow<Int>

    /**
     * Compte le nombre total d'applications
     */
    @Query("SELECT COUNT(*) FROM apps")
    fun getTotalAppsCount(): Flow<Int>

    /**
     * Supprime une application (normalement pas utilisé, on garde l'historique)
     */
    @Delete
    suspend fun deleteApp(app: AppEntity)

    /**
     * Supprime toutes les applications (pour reset complet)
     */
    @Query("DELETE FROM apps")
    suspend fun deleteAllApps()

    /**
     * Récupère tous les package names stockés en base
     * Utilisé pour détecter les nouvelles applications
     */
    @Query("SELECT package_name FROM apps")
    suspend fun getAllPackageNames(): List<String>
}