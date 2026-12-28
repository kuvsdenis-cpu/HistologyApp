package com.example.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.game.ui.LastForestApp
import com.example.game.ui.LastForestViewModel
import com.example.ui.theme.LastForestTheme

class RunnerActivity : ComponentActivity() {

    private val viewModel: LastForestViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LastForestTheme {
                LastForestApp(viewModel = viewModel)
            }
        }
    }
}
