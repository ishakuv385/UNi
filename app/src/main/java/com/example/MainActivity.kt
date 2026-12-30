package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.UniAppRoot
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: UniViewModel = viewModel()
            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
            UniTheme(darkTheme = darkMode) {
                UniAppRoot(viewModel = viewModel)
            }
        }
    }
}
