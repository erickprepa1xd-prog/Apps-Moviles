package com.example.intents_camera_app2.ui.presentation

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Heredamos de ViewModel para que Android sepa que esta clase debe sobrevivir a rotaciones
class CameraViewModel : ViewModel() {

    // _capturedImage es privado y mutable (se puede cambiar aquí dentro)
    // Usamos StateFlow, que es la forma moderna de manejar estados reactivos
    private val _capturedImage = MutableStateFlow<Bitmap?>(null)

    // capturedImage es público e inmutable (la vista solo puede LEERLO, no cambiarlo)
    // Esto protege tus datos de ser modificados por error desde la interfaz
    val capturedImage: StateFlow<Bitmap?> = _capturedImage.asStateFlow()

    // Función que llamará la UI cuando la cámara nos devuelva una foto
    fun onPhotoTaken(bitmap: Bitmap?) {
        _capturedImage.value = bitmap
    }
}