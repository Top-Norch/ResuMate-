package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.ResumeViewModel
import com.example.ui.ResumeViewModelFactory
import com.example.ui.Screen
import com.example.ui.screens.AIPanelScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PreviewScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val resumeViewModel: ResumeViewModel = viewModel(
                    factory = ResumeViewModelFactory(application)
                )
                val currentScreen by resumeViewModel.currentScreen.collectAsState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        Screen.Home -> HomeScreen(viewModel = resumeViewModel)
                        Screen.Editor -> EditorScreen(viewModel = resumeViewModel)
                        Screen.Preview -> PreviewScreen(viewModel = resumeViewModel)
                        Screen.AIPanel -> AIPanelScreen(viewModel = resumeViewModel)
                    }
                }
            }
        }
    }
}
