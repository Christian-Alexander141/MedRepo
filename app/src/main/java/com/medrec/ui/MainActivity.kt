package com.medrec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavController
import androidx.navigation.compose.NavHostControllerBuilder
import androidx.navigation.compose.rememberNavController
import com.medrec.navigation.MedRecNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // NavController erstellen und für die gesamte App verfügbar machen
            val navController = rememberNavController(
                startDestination = "start_screen"
            )

            MedRecNavigation(navController = navController)
        }
    }
}