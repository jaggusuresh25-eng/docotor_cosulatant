package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.MedicalApp
import com.example.ui.MedicalViewModel
import com.example.ui.theme.MedicalTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MedicalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Supports full-screen edge-to-edge content
        enableEdgeToEdge()

        setContent {
            MedicalTheme {
                MedicalApp(viewModel = viewModel)
            }
        }
    }
}
