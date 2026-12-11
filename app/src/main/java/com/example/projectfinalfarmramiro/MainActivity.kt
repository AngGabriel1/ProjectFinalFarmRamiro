package com.example.projectfinalfarmramiro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.projectfinalfarmramiro.ui.navigation.GranjaNavigation
import com.example.projectfinalfarmramiro.ui.theme.ProjectFinalFarmRamiroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as GranjaApp).container
        setContent {
            ProjectFinalFarmRamiroTheme { GranjaNavigation(container) }
        }
    }
}