package com.example.examen_u2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button // <-- Nueva importación
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController // <-- Nueva importación
import com.example.examen_u2.ui.MainViewModel

@Composable
fun ThemeScreen(navController: NavHostController, viewModel: MainViewModel) { // <-- Se agregó navController
    val isDark = viewModel.isDark.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- BOTÓN DE REGRESO AGREGADO ---
        Button(onClick = { navController.popBackStack() }) {
            Text("Regresar al Dashboard")
        }
        Spacer(Modifier.height(32.dp))
        // ---------------------------------

        Text("Activar Modo Oscuro")
        Spacer(Modifier.height(8.dp))
        Switch(
            checked = isDark.value,
            onCheckedChange = { viewModel.setTheme(it) }
        )
    }
}