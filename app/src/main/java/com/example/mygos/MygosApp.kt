package com.example.mygos

import android.app.Application
import com.example.mygos.repository.CuentaRepository

// Se crea una sola vez al abrir la app, antes que cualquier pantalla
class MygosApp : Application() {

    override fun onCreate() {
        super.onCreate()
        CuentaRepository.iniciar(getSharedPreferences("sesion", MODE_PRIVATE))

        // Antes de abrir la primera pantalla, asi la navegacion ya sabe si hay sesion
        CuentaRepository.restaurarSesion()
    }
}
