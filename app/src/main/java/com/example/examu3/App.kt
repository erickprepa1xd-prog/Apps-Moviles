package com.example.examu3

import android.app.Application

/**
 * Clase Application personalizada para inicializar componentes globales.
 * La usaremos para asegurar que la base de datos Room esté lista al inicio.
 */
class App : Application() {

    override fun onCreate() {
        super.onCreate()

        // Inicializa la base de datos Room al inicio de la aplicación.
        // Esto pre-configura el componente antes de que cualquier ViewModel o Activity lo pida.
        ServiceLocator.provideDatabase(this)
    }
}