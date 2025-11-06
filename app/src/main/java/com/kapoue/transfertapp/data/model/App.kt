package com.kapoue.transfertapp.data.model

import android.graphics.drawable.Drawable
import android.util.Log

/**
 * Modèle de données représentant une application installée
 * Selon les spécifications du projet TransfertApp
 */
data class App(
    val packageName: String,      // Identifiant unique
    val name: String,             // Nom affiché
    val icon: Drawable?,          // Icône de l'app (nullable pour éviter les erreurs)
    var keepStatus: Status?,      // null, YES, NO
    var backupStatus: Status?,    // null, YES, NO
    var reinstalledStatus: Status? // null, YES, NO
) {
    companion object {
        private const val TAG = "TransfertApp_App"

        /**
         * Crée une nouvelle instance App avec tous les statuts à UNKNOWN
         */
        fun createNew(packageName: String, name: String, icon: Drawable?): App {
            Log.d(TAG, "Création nouvelle app: $name ($packageName)")
            return App(
                packageName = packageName,
                name = name,
                icon = icon,
                keepStatus = Status.UNKNOWN,
                backupStatus = Status.UNKNOWN,
                reinstalledStatus = Status.UNKNOWN
            )
        }
    }

    /**
     * Vérifie si l'application a été "traitée" (keepStatus défini)
     * Utilisé pour le compteur dans l'interface
     */
    fun isProcessed(): Boolean {
        val processed = keepStatus != null && keepStatus != Status.UNKNOWN
        Log.d(TAG, "App $name traitée: $processed (keepStatus: $keepStatus)")
        return processed
    }

    /**
     * Cycle le statut "On garde ?"
     */
    fun cycleKeepStatus(): App {
        val newStatus = Status.cycle(keepStatus)
        Log.d(TAG, "Cycle keepStatus pour $name: $keepStatus → $newStatus")
        return copy(keepStatus = newStatus)
    }

    /**
     * Cycle le statut "Backupé ?"
     */
    fun cycleBackupStatus(): App {
        val newStatus = Status.cycle(backupStatus)
        Log.d(TAG, "Cycle backupStatus pour $name: $backupStatus → $newStatus")
        return copy(backupStatus = newStatus)
    }

    /**
     * Cycle le statut "Réinstallée ?"
     */
    fun cycleReinstalledStatus(): App {
        val newStatus = Status.cycle(reinstalledStatus)
        Log.d(TAG, "Cycle reinstalledStatus pour $name: $reinstalledStatus → $newStatus")
        return copy(reinstalledStatus = newStatus)
    }

    override fun toString(): String {
        return "App(name='$name', packageName='$packageName', keep=$keepStatus, backup=$backupStatus, reinstalled=$reinstalledStatus)"
    }
}