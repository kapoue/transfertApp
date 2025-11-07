package com.kapoue.transfertapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import android.util.Log
import com.kapoue.transfertapp.data.model.Status

/**
 * Composant d'icône de statut cliquable
 * Affiche ❓, ✅ ou ❌ selon le statut et permet de cycler entre les états
 */
@Composable
fun StatusIcon(
    status: Status?,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Log.d("TransfertApp_StatusIcon", "Affichage StatusIcon: $status")
    
    val (iconVector, iconColor, description) = when (status) {
        null, Status.UNKNOWN -> Triple(
            Icons.Default.Info, // Point d'interrogation
            Color(0xFF9CA3AF), // Gris
            "Point d'interrogation - Statut inconnu"
        )
        Status.YES -> Triple(
            Icons.Default.CheckCircle, // Coche propre
            Color(0xFF22C55E), // Vert
            "Coche verte - Oui"
        )
        Status.NO -> Triple(
            Icons.Default.Close, // Croix
            Color(0xFFEF4444), // Rouge
            "Croix rouge - Non"
        )
    }
    
    Icon(
        imageVector = iconVector,
        contentDescription = null, // Géré par semantics
        tint = iconColor,
        modifier = modifier
            .size(24.dp)
            .clickable {
                Log.d("TransfertApp_StatusIcon", "Clic sur StatusIcon: $status")
                onClick()
            }
            .semantics {
                this.contentDescription = "$contentDescription: $description"
            }
    )
}

/**
 * Version simplifiée pour les en-têtes de colonnes (non cliquable)
 */
@Composable
fun StatusIconHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}