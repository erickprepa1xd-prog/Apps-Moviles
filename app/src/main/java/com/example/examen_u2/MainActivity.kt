package com.example.examen_u2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.examen_u2.ui.MainViewModel
import com.example.examen_u2.ui.screens.DashboardScreen
import com.example.examen_u2.ui.screens.FormScreen
import com.example.examen_u2.ui.screens.ThemeScreen
import com.example.examen_u2.ui.theme.AppTheme

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()
            val isDark = viewModel.isDark.collectAsState()

            AppTheme(darkTheme = isDark.value) {
                Surface {
                    NavHost(navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(navController)
                        }
                        composable("theme") {
                            // Cambiado: Ahora pasamos el navController a ThemeScreen
                            ThemeScreen(navController = navController, viewModel = viewModel)
                        }
                        composable("form") {
                            // Cambiado: Ahora pasamos el navController a FormScreen
                            FormScreen(navController = navController, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}