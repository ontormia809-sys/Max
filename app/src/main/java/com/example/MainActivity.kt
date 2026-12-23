package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.MaxAiApp
import com.example.ui.theme.MaxAiTheme
import com.example.ui.viewmodel.MaxAiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before Compose UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Full-bleed edge-to-edge UI
        enableEdgeToEdge()

        setContent {
            MaxAiTheme {
                val maxViewModel: MaxAiViewModel = viewModel()
                MaxAiApp(viewModel = maxViewModel)
            }
        }
    }
}
