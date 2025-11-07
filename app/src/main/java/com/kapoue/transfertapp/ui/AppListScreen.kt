package com.kapoue.transfertapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.util.Log
import com.kapoue.transfertapp.ui.components.AppListHeader
import com.kapoue.transfertapp.ui.components.AppListItem
import com.kapoue.transfertapp.viewmodel.AppViewModel

/**
 * Écran principal de l'application TransfertApp
 * Affiche la liste des applications avec leurs statuts
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    Log.d("TransfertApp_AppListScreen", "Affichage AppListScreen")
    
    // Collecte des états du ViewModel
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val processedCount by viewModel.processedAppsCount.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalAppsCount.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header avec titre et compteur
        AppHeader(
            processedCount = processedCount,
            totalCount = totalCount
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Gestion des états de chargement et d'erreur
        when {
            isLoading -> {
                LoadingContent()
            }
            errorMessage != null -> {
                ErrorContent(
                    errorMessage = errorMessage ?: "Erreur inconnue",
                    onRetry = { viewModel.refreshApps() },
                    onDismiss = { viewModel.clearError() }
                )
            }
            apps.isEmpty() -> {
                EmptyContent(
                    onRefresh = { viewModel.refreshApps() }
                )
            }
            else -> {
                // Liste des applications avec footer intégré
                AppList(
                    apps = apps,
                    onKeepStatusClick = { packageName ->
                        Log.d("TransfertApp_AppListScreen", "Clic keepStatus: $packageName")
                        viewModel.cycleKeepStatus(packageName)
                    },
                    onBackupStatusClick = { packageName ->
                        Log.d("TransfertApp_AppListScreen", "Clic backupStatus: $packageName")
                        viewModel.cycleBackupStatus(packageName)
                    },
                    onReinstalledStatusClick = { packageName ->
                        Log.d("TransfertApp_AppListScreen", "Clic reinstalledStatus: $packageName")
                        viewModel.cycleReinstalledStatus(packageName)
                    }
                )
            }
        }
    }
}

/**
 * Header de l'application avec titre et compteur
 */
@Composable
private fun AppHeader(
    processedCount: Int,
    totalCount: Int
) {
    Log.d("TransfertApp_AppListScreen", "Affichage AppHeader: $processedCount/$totalCount")
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "TransfertApp",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "[$processedCount] / [$totalCount] apps traitées",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * Liste des applications avec en-tête
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppList(
    apps: List<com.kapoue.transfertapp.data.model.App>,
    onKeepStatusClick: (String) -> Unit,
    onBackupStatusClick: (String) -> Unit,
    onReinstalledStatusClick: (String) -> Unit
) {
    Log.d("TransfertApp_AppListScreen", "Affichage AppList: ${apps.size} applications")
    
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // En-tête du tableau FIXE qui reste visible lors du scroll
        stickyHeader {
            AppListHeader()
        }
        
        // Liste des applications
        items(
            items = apps,
            key = { app -> app.packageName }
        ) { app ->
            AppListItem(
                app = app,
                onKeepStatusClick = { onKeepStatusClick(app.packageName) },
                onBackupStatusClick = { onBackupStatusClick(app.packageName) },
                onReinstalledStatusClick = { onReinstalledStatusClick(app.packageName) }
            )
        }
        
        // Footer avec version et lien GitHub en bas de la liste
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                AppFooter()
            }
        }
    }
}

/**
 * Contenu affiché pendant le chargement
 */
@Composable
private fun LoadingContent() {
    Log.d("TransfertApp_AppListScreen", "Affichage LoadingContent")
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Scan des applications en cours...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Contenu affiché en cas d'erreur
 */
@Composable
private fun ErrorContent(
    errorMessage: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Log.d("TransfertApp_AppListScreen", "Affichage ErrorContent: $errorMessage")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Erreur",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Text("Ignorer")
                }
                
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Réessayer")
                }
            }
        }
    }
}

/**
 * Contenu affiché quand aucune application n'est trouvée
 */
@Composable
private fun EmptyContent(
    onRefresh: () -> Unit
) {
    Log.d("TransfertApp_AppListScreen", "Affichage EmptyContent")
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Aucune application trouvée",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Vérifiez les permissions de l'application",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(onClick = onRefresh) {
                Text("Actualiser")
            }
        }
    }
}

/**
 * Footer avec version et lien GitHub
 */
@Composable
private fun AppFooter() {
    Log.d("TransfertApp_AppListScreen", "Affichage AppFooter")
    
    val uriHandler = LocalUriHandler.current
    
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "TransfertApp v1.0.0",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        val githubText = buildAnnotatedString {
            withStyle(
                style = SpanStyle(
                    color = Color(0xFF3B82F6), // Bleu des liens
                    fontWeight = FontWeight.Medium
                )
            ) {
                append("github.com/kapoue/transfertApp")
            }
        }
        
        ClickableText(
            text = githubText,
            style = MaterialTheme.typography.bodySmall,
            onClick = {
                Log.d("TransfertApp_AppListScreen", "Clic sur lien GitHub")
                uriHandler.openUri("https://github.com/kapoue/transfertApp")
            }
        )
    }
}