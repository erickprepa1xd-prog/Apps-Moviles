package com.example.intents_camera_app2.ui.presentation

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CameraViewModel : ViewModel() {

    private val _capturedImage = MutableStateFlow<Bitmap?>(null)


    val capturedImage: StateFlow<Bitmap?> = _capturedImage.asStateFlow()


    fun onPhotoTaken(bitmap: Bitmap?) {
        _capturedImage.value = bitmap
    }
}