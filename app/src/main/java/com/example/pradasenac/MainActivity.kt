package com.example.pradasenac

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.pradasenac.ui.TipScreen
import com.example.pradasenac.ui.theme.PradaSenacTheme
import com.example.pradasenac.viewmodel.TipViewModel

/**
 * Atividade Principal (MainActivity) do aplicativo Calculadora de Gorjeta.
 * Ponto de entrada da aplicação Android.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ativa o layout de ponta a ponta (desenhando atrás da barra de status e de navegação).
        enableEdgeToEdge()
        
        // Instancia o ViewModel que guarda e gerencia o estado da calculadora.
        // O ViewModel sobrevive a recriações da MainActivity, garantindo que
        // os dados inseridos não sejam perdidos caso o usuário gire a tela.
        val viewModel = ViewModelProvider(this)[TipViewModel::class.java]
        
        // Define o conteúdo da interface do usuário usando Jetpack Compose.
        setContent {
            PradaSenacTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    androidx.compose.foundation.layout.Box(modifier = Modifier.padding(innerPadding)) {
                        // Chama a tela principal passando a referência do ViewModel
                        TipScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}