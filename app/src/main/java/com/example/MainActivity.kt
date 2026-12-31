package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppContainer
import com.example.ui.GpaUiState
import com.example.ui.GpaViewModel
import com.example.ui.MainAppScaffold
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.GpaSinhVienTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = AppContainer(applicationContext)
        val viewModel = ViewModelProvider(
            this,
            GpaViewModel.Factory(container.repository),
        )[GpaViewModel::class.java]

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isDarkMode = (uiState as? GpaUiState.Ready)?.settings?.isDarkMode ?: false
            var showSplash by rememberSaveable { mutableStateOf(true) }

            GpaSinhVienTheme(darkTheme = isDarkMode) {
                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    MainAppScaffold(viewModel = viewModel)
                }
            }
        }
    }
}
