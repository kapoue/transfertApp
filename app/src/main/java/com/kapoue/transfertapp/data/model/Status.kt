package com.kapoue.transfertapp.data.model

import android.util.Log

/**
 * Énumération représentant les différents statuts possibles pour une application
 * Selon les spécifications : null → true → false → null (cycle)
 */
enum class Status(val value: Int) {
    UNKNOWN(0),  // Point d'interrogation (null au départ)
    YES(1),      // Coche verte (true)
    NO(2);       // Croix rouge (false)

    companion object {
        private const val TAG = "TransfertApp_Status"

        /**
         * Convertit un Int en Status
         */
        fun fromInt(value: Int): Status {
            Log.d(TAG, "Conversion Int vers Status: $value")
            return when (value) {
                0 -> UNKNOWN
                1 -> YES
                2 -> NO
                else -> {
                    Log.w(TAG, "Valeur inconnue pour Status: $value, utilisation de UNKNOWN par défaut")
                    UNKNOWN
                }
            }
        }

        /**
         * Cycle vers le statut suivant : UNKNOWN → YES → NO → UNKNOWN
         */
        fun cycle(current: Status?): Status {
            val next = when (current) {
                null, UNKNOWN -> YES
                YES -> NO
                NO -> UNKNOWN
            }
            Log.d(TAG, "Cycle de statut: $current → $next")
            return next
        }
    }

    /**
     * Convertit le Status en Int pour la base de données
     */
    fun toInt(): Int {
        Log.d(TAG, "Conversion Status vers Int: $this → $value")
        return value
    }
}