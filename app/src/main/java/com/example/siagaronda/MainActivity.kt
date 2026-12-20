package com.example.siagaronda

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.view.controllNavigasi.AppNavHost
import com.example.siagaronda.ui.theme.SiagaRondaTheme

class MainActivity : ComponentActivity() {

    private val container: AppContainer by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SiagaRondaTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost(container)
                }
            }
        }
    }
}
