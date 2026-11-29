package com.example.pawmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.pawmate.navigation.PawNavigation
import com.example.pawmate.ui.theme.PawMateTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            PawMateTheme {
                PawNavigation()
            }
        }
    }
}