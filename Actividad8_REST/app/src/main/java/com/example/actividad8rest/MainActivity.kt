package com.example.actividad8rest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.actividad8rest.presentation.MainScreen
import com.example.actividad8rest.ui.theme.Actividad8RESTTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Actividad8RESTTheme {
                MainScreen()
            }
        }
    }
}
