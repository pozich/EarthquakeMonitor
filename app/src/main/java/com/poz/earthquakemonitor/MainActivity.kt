package com.poz.earthquakemonitor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.poz.earthquakemonitor.ui.navigation.AppNavigation
import com.poz.earthquakemonitor.ui.theme.EarthquakeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EarthquakeTheme {
                AppNavigation()
            }
        }
    }
}
