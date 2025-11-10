package com.example.examen_u2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun DashboardScreen(navController: NavHostController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = { navController.navigate("theme") }) {
            Text("Ingresa para cambiar a Modo Oscuro")
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { navController.navigate("form") }) {
            Text("Pon tus datos y Guardalos")
        }
    }
}
