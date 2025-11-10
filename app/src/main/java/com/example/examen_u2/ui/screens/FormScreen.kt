package com.example.examen_u2.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController // <-- Nueva importación
import com.example.examen_u2.ui.MainViewModel

@Composable
fun FormScreen(navController: NavHostController, viewModel: MainViewModel) { // <-- Se agregó navController
    var name by remember { mutableStateOf("") }
    var lastname by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    val forms = viewModel.forms.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- BOTÓN DE REGRESO AGREGADO ---
        Button(onClick = { navController.popBackStack() }) {
            Text("Regresar al Dashboard")
        }
        Spacer(Modifier.height(24.dp))
        // ---------------------------------

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ingresa tu Nombre(s)") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = lastname, onValueChange = { lastname = it }, label = { Text("Ingresa tus Apellidos") })
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Ingresa tu numero:") })
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            viewModel.saveForm(name, lastname, phone)
            name = ""; lastname = ""; phone = ""
        }) {
            Text("Guardar tus Datos")
        }
        Spacer(Modifier.height(24.dp))
        Text("Datos guardados:")
        forms.value.forEach {
            Text("- ${it.name}, ${it.email}, ${it.phone}")
        }
    }
}