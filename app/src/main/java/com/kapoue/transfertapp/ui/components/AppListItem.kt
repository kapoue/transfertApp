package com.kapoue.transfertapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.graphics.drawable.BitmapDrawable
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import com.kapoue.transfertapp.data.model.App

/**
 * Composant représentant une ligne d'application dans le tableau
 * Affiche l'icône, le nom et les 3 statuts cliquables
 */
@Composable
fun AppListItem(
    app: App,
    onKeepStatusClick: () -> Unit,
    onBackupStatusClick: () -> Unit,
    onReinstalledStatusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Log.d("TransfertApp_AppListItem", "Affichage AppListItem: ${app.name}")
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Colonne 1: Application (icône + nom)
            Row(
                modifier = Modifier.weight(2f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icône de l'application
                if (app.icon != null) {
                    try {
                        val bitmap = (app.icon as? BitmapDrawable)?.bitmap
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Icône de ${app.name}",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            // Icône par défaut si conversion échoue
                            Icon(
                                imageVector = Icons.Default.Android,
                                contentDescription = "Icône par défaut",
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } catch (e: Exception) {
                        Log.w("TransfertApp_AppListItem", "Erreur affichage icône pour ${app.name}: ${e.message}")
                        // Icône par défaut en cas d'erreur
                        Icon(
                            imageVector = Icons.Default.Android,
                            contentDescription = "Icône par défaut",
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                } else {
                    // Icône par défaut si pas d'icône
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = "Icône par défaut",
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Nom de l'application
                Text(
                    text = app.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Colonne 2: On garde ?
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                StatusIcon(
                    status = app.keepStatus,
                    contentDescription = "On garde",
                    onClick = onKeepStatusClick
                )
            }
            
            // Colonne 3: Backupé ?
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                StatusIcon(
                    status = app.backupStatus,
                    contentDescription = "Backupé",
                    onClick = onBackupStatusClick
                )
            }
            
            // Colonne 4: Réinstallée ?
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                StatusIcon(
                    status = app.reinstalledStatus,
                    contentDescription = "Réinstallée",
                    onClick = onReinstalledStatusClick
                )
            }
        }
    }
}

/**
 * En-tête du tableau avec les titres des colonnes
 */
@Composable
fun AppListHeader(
    modifier: Modifier = Modifier
) {
    Log.d("TransfertApp_AppListItem", "Affichage AppListHeader")
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Colonne 1: Application
            Text(
                text = "Application",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(2f)
            )
            
            // Colonne 2: On garde ?
            Text(
                text = "On garde ?",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            
            // Colonne 3: Backupé ?
            Text(
                text = "Backupé ?",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            
            // Colonne 4: Réinstallée ?
            Text(
                text = "Réinstallée ?",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
        }
    }
}