package com.rent2ride.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.rent2ride.app.ui.navigation.NavGraph
import com.rent2ride.app.ui.theme.Rent2RideTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Rent2RideTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}
