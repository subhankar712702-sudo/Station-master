package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.game.StationMasterViewModel
import com.example.ui.StationMasterApp
import com.example.ui.theme.StationMasterTheme

class MainActivity : ComponentActivity() {
    private val viewModel: StationMasterViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StationMasterTheme {
                StationMasterApp(viewModel = viewModel)
            }
        }
    }
}
