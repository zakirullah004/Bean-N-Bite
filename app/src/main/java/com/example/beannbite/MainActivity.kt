package com.example.beannbite

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.beannbite.navigation.CafeNavGraph
import com.example.beannbite.ui.theme.BeannBiteTheme
import com.example.beannbite.viewmodel.CafeViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CafeViewModel by viewModels { CafeViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val darkTheme = viewModel.appSettings.isDarkTheme ?: isSystemInDarkTheme()
            BeannBiteTheme(darkTheme = darkTheme) {
                CafeNavGraph(viewModel = viewModel, darkTheme = darkTheme)
            }
        }
    }
}
