package com.kapoue.transfertapp.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kapoue.transfertapp.ui.theme.TransfertAppTheme
import com.kapoue.transfertapp.viewmodel.AppViewModel

/**
 * Activité principale de TransfertApp
 * Point d'entrée de l'application selon les spécifications
 */
class MainActivity : ComponentActivity() {
    
    companion object {
        private const val TAG = "TransfertApp_MainActivity"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.i(TAG, "Création de MainActivity")
        
        enableEdgeToEdge()
        
        setContent {
            TransfertAppTheme {
                TransfertAppContent()
            }
        }
    }
    
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity onStart")
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity onResume")
    }
    
    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity onPause")
    }
    
    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity onStop")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        Log.i(TAG, "Destruction de MainActivity")
    }
}

/**
 * Contenu principal de l'application avec le thème Material 3
 */
@Composable
fun TransfertAppContent() {
    Log.d("TransfertApp_MainActivity", "Affichage TransfertAppContent")
    
    // Création du ViewModel
    val viewModel: AppViewModel = viewModel()
    
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            AppListScreen(
                viewModel = viewModel
            )
        }
    }
}

/**
 * Preview pour le développement
 */
@Preview(showBackground = true)
@Composable
fun TransfertAppContentPreview() {
    TransfertAppTheme {
        // Preview avec un ViewModel factice
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Pour la preview, on affiche juste un placeholder
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                androidx.compose.material3.Text(
                    text = "TransfertApp Preview",
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}