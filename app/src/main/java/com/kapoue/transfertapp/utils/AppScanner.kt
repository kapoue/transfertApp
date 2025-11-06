package com.kapoue.transfertapp.utils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.Log
import com.kapoue.transfertapp.data.model.App
import com.kapoue.transfertapp.data.model.Status

/**
 * Utilitaire pour scanner les applications installées sur l'appareil
 * Selon les spécifications : exclut les applications système
 */
class AppScanner(private val context: Context) {
    
    companion object {
        private const val TAG = "TransfertApp_Scanner"
        
        /**
         * Liste des packages système à exclure explicitement
         * En plus du flag FLAG_SYSTEM
         */
        private val SYSTEM_PACKAGES_TO_EXCLUDE = setOf(
            "com.android.vending", // Play Store
            "com.google.android.gms", // Google Play Services
            "com.android.settings", // Paramètres
            "com.android.calculator2", // Calculatrice
            "com.android.deskclock", // Horloge
            "com.android.dialer", // Téléphone
            "com.android.contacts", // Contacts
            "com.android.mms", // Messages
            "com.android.systemui", // Interface système
            "com.android.launcher", // Lanceur par défaut
            "com.android.launcher3", // Lanceur par défaut
            "android" // Système Android
        )
    }

    private val packageManager: PackageManager = context.packageManager

    /**
     * Scanne toutes les applications installées et retourne celles qui ne sont pas système
     * Selon les spécifications : utilise PackageManager.GET_META_DATA
     */
    fun scanInstalledApps(): List<App> {
        Log.i(TAG, "Début du scan des applications installées")
        
        try {
            val installedApps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            Log.d(TAG, "Nombre total d'applications trouvées: ${installedApps.size}")
            
            val userApps = installedApps
                .filter { !isSystemApp(it) }
                .mapNotNull { appInfo ->
                    try {
                        createAppFromApplicationInfo(appInfo)
                    } catch (e: Exception) {
                        Log.w(TAG, "Erreur lors de la création de l'app ${appInfo.packageName}: ${e.message}")
                        null
                    }
                }
                .sortedBy { it.name.lowercase() } // Tri alphabétique insensible à la casse
            
            Log.i(TAG, "Scan terminé: ${userApps.size} applications utilisateur trouvées")
            return userApps
            
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors du scan des applications: ${e.message}", e)
            return emptyList()
        }
    }

    /**
     * Vérifie si une application est une application système à exclure
     * Selon les spécifications : FLAG_SYSTEM + liste d'exclusions
     */
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        val isSystemFlag = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        val isInExcludeList = SYSTEM_PACKAGES_TO_EXCLUDE.contains(appInfo.packageName)
        val isSystemApp = isSystemFlag || isInExcludeList
        
        if (isSystemApp) {
            Log.d(TAG, "Application système exclue: ${appInfo.packageName} (flag: $isSystemFlag, liste: $isInExcludeList)")
        }
        
        return isSystemApp
    }

    /**
     * Crée un objet App à partir d'ApplicationInfo
     * Charge l'icône et le nom d'affichage
     */
    private fun createAppFromApplicationInfo(appInfo: ApplicationInfo): App {
        val packageName = appInfo.packageName
        Log.d(TAG, "Création App pour: $packageName")
        
        // Récupération du nom d'affichage
        val appName = try {
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            Log.w(TAG, "Impossible de récupérer le nom pour $packageName: ${e.message}")
            packageName // Fallback sur le package name
        }
        
        // Récupération de l'icône
        val appIcon = try {
            packageManager.getApplicationIcon(appInfo)
        } catch (e: Exception) {
            Log.w(TAG, "Impossible de récupérer l'icône pour $packageName: ${e.message}")
            null // Pas d'icône par défaut, sera gérée dans l'UI
        }
        
        Log.d(TAG, "App créée: $appName ($packageName)")
        
        return App.createNew(
            packageName = packageName,
            name = appName,
            icon = appIcon
        )
    }

    /**
     * Récupère l'icône d'une application par son package name
     * Utilisé pour recharger les icônes depuis la base de données
     */
    fun getAppIcon(packageName: String): Drawable? {
        return try {
            Log.d(TAG, "Récupération icône pour: $packageName")
            packageManager.getApplicationIcon(packageName)
        } catch (e: Exception) {
            Log.w(TAG, "Impossible de récupérer l'icône pour $packageName: ${e.message}")
            null
        }
    }

    /**
     * Vérifie si une application est toujours installée
     * Utilisé pour détecter les applications désinstallées
     */
    fun isAppInstalled(packageName: String): Boolean {
        return try {
            packageManager.getApplicationInfo(packageName, 0)
            Log.d(TAG, "Application $packageName toujours installée")
            true
        } catch (e: PackageManager.NameNotFoundException) {
            Log.d(TAG, "Application $packageName désinstallée")
            false
        }
    }

    /**
     * Récupère les package names de toutes les applications utilisateur installées
     * Utilisé pour détecter les nouvelles applications
     */
    fun getInstalledUserPackageNames(): Set<String> {
        Log.d(TAG, "Récupération des package names installés")
        
        return try {
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { !isSystemApp(it) }
                .map { it.packageName }
                .toSet()
        } catch (e: Exception) {
            Log.e(TAG, "Erreur lors de la récupération des package names: ${e.message}")
            emptySet()
        }
    }
}