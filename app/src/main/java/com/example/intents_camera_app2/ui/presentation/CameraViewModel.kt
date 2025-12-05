package com.example.intents_camera_app2.ui.presentation

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CameraScreen(
    // Inyectamos el ViewModel. Si no se pasa uno, se crea uno nuevo automáticamente.
    viewModel: CameraViewModel = viewModel()
) {
    // Escuchamos el estado del ViewModel.
    // Cada vez que 'capturedImage' cambie, esta variable se actualiza y la pantalla se redibuja.
    val imageBitmap by viewModel.capturedImage.collectAsState()

    // --- MAGIA DE LOS INTENTS ---
    // rememberLauncherForActivityResult: Es un "puente" que espera a que otra actividad (la cámara) termine.
    // ActivityResultContracts.TakePicturePreview(): Es un contrato prefabricado de Android que dice:
    // "Voy a lanzar la cámara y espero que me devuelvas una imagen pequeña (thumbnail) en forma de Bitmap".
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        // Este bloque se ejecuta CUANDO el usuario tomó la foto y regresó a tu app.
        // Le pasamos el resultado al ViewModel.
        viewModel.onPhotoTaken(bitmap)
    }

    // Diseño visual (Columnas, Textos, Botones)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Práctica: Intents Cámara",
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Lógica de UI: Si hay imagen, muéstrala. Si es null, muestra texto.
        if (imageBitmap != null) {
            // !! es seguro aquí porque ya verificamos que no es null en el if
            Image(
                bitmap = imageBitmap!!.asImageBitmap(),
                contentDescription = "Foto tomada",
                modifier = Modifier
                    .size(300.dp)
                    .padding(16.dp)
            )
        } else {
            Text(
                text = "No has tomado ninguna foto",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Aquí activamos el lanzador que configuramos arriba
                cameraLauncher.launch()
            }
        ) {
            Text("Abrir Cámara")
        }
    }
}