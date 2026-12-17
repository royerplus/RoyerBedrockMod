package com.appminecraft.instalador

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        val escena = resolverEscenaCaptura(applicationInfo.flags, intent)
        setContent {
            if (escena != null) {
                App(inicial = escena.inicial, instalador = escena.instalador)
            } else {
                App()
            }
        }
    }
}
