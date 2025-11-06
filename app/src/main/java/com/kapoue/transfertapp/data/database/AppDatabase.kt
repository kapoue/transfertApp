package com.kapoue.transfertapp.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import android.util.Log

/**
 * Base de données Room pour TransfertApp
 * Version 1 selon les spécifications
 */
@Database(
    entities = [AppEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun appDao(): AppDao

    companion object {
        private const val TAG = "TransfertApp_Database"
        private const val DATABASE_NAME = "transfert_app_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Singleton pour obtenir l'instance de la base de données
         * Thread-safe avec double-checked locking
         */
        fun getDatabase(context: Context): AppDatabase {
            Log.d(TAG, "Demande d'accès à la base de données")
            
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build()
                
                Log.i(TAG, "Base de données créée: $DATABASE_NAME")
                INSTANCE = instance
                instance
            }
        }

        /**
         * Méthode pour fermer la base de données (pour les tests)
         */
        fun closeDatabase() {
            Log.d(TAG, "Fermeture de la base de données")
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}