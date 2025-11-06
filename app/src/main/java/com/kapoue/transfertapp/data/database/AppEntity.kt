package com.kapoue.transfertapp.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import android.util.Log
import com.kapoue.transfertapp.data.model.Status

/**
 * Entité Room pour la table des applications
 * Selon le schéma défini dans les spécifications
 */
@Entity(tableName = "apps")
data class AppEntity(
    @PrimaryKey
    @ColumnInfo(name = "package_name")
    val packageName: String,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "keep_status")
    val keepStatus: Int?,      // 0=UNKNOWN, 1=YES, 2=NO

    @ColumnInfo(name = "backup_status")
    val backupStatus: Int?,    // 0=UNKNOWN, 1=YES, 2=NO

    @ColumnInfo(name = "reinstalled_status")
    val reinstalledStatus: Int? // 0=UNKNOWN, 1=YES, 2=NO
) {
    companion object {
        private const val TAG = "TransfertApp_AppEntity"

        /**
         * Crée une AppEntity à partir d'un modèle App
         */
        fun fromApp(app: com.kapoue.transfertapp.data.model.App): AppEntity {
            Log.d(TAG, "Conversion App vers AppEntity: ${app.name}")
            return AppEntity(
                packageName = app.packageName,
                name = app.name,
                keepStatus = app.keepStatus?.toInt(),
                backupStatus = app.backupStatus?.toInt(),
                reinstalledStatus = app.reinstalledStatus?.toInt()
            )
        }
    }

    /**
     * Convertit l'AppEntity en modèle App (sans l'icône qui sera chargée séparément)
     */
    fun toApp(): com.kapoue.transfertapp.data.model.App {
        Log.d(TAG, "Conversion AppEntity vers App: $name")
        return com.kapoue.transfertapp.data.model.App(
            packageName = packageName,
            name = name,
            icon = null, // L'icône sera chargée par l'AppScanner
            keepStatus = keepStatus?.let { Status.fromInt(it) },
            backupStatus = backupStatus?.let { Status.fromInt(it) },
            reinstalledStatus = reinstalledStatus?.let { Status.fromInt(it) }
        )
    }

    override fun toString(): String {
        return "AppEntity(name='$name', packageName='$packageName', keep=$keepStatus, backup=$backupStatus, reinstalled=$reinstalledStatus)"
    }
}