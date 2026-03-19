package com.example.pradasenac.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pradasenac.domain.TipCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Classe de dados (Data Class) que representa todo o estado da Interface de Usuário (UI).
 * 
 * Manter o estado imutável dessa forma ajuda a garantir que a View apenas desenhe a 
 * informação baseada neste objeto, seguindo o princípio da Unidirectional Data Flow (Fluxo Unidirecional de Dados).
 */
data class TipUiState(
    val billAmount: String = "",
    val customTipPercentage: Float = 18f,
    val tip15: Double = 0.0,
    val customTip: Double = 0.0,
    val total15: Double = 0.0,
    val totalCustom: Double = 0.0
)

/**
 * ViewModel que gerencia o estado da Calculadora de Gorjetas.
 * É responsável por armazenar os dados de UI de forma que eles sobrevivam a mudanças 
 * de configuração (como rotação de tela).
 */
class TipViewModel : ViewModel() {
    // Variável privada apenas para alteração interna
    private val _uiState = MutableStateFlow(TipUiState())
    
    // Variável pública e imutável para a View observar
    val uiState: StateFlow<TipUiState> = _uiState.asStateFlow()

    /**
     * Função chamada quando o usuário pressiona os números do teclado customizado.
     */
    fun onDigitPressed(digit: String) {
        _uiState.update { currentState ->
            // Previne múltiplos zeros iniciais sem sentido
            if (currentState.billAmount == "0" && digit == "0") return@update currentState
            
            val newAmount = if (currentState.billAmount == "0") digit else currentState.billAmount + digit
            
            // Limita o tamanho máximo permitido para evitar vazamento de tela (overflow)
            if (newAmount.length > 10) return@update currentState

            recalculate(currentState.copy(billAmount = newAmount))
        }
    }

    /**
     * Função chamada quando o usuário clica no botão de deletar ("DEL") no teclado.
     */
    fun onDeletePressed() {
        _uiState.update { currentState ->
            if (currentState.billAmount.isNotEmpty()) {
                // Remove o último dígito inserido
                val newAmount = currentState.billAmount.dropLast(1)
                recalculate(currentState.copy(billAmount = newAmount))
            } else {
                currentState
            }
        }
    }

    /**
     * Função chamada durante o arraste da barra do Slider de porcentagem customizada.
     */
    fun onSliderChanged(value: Float) {
        _uiState.update { currentState ->
            recalculate(currentState.copy(customTipPercentage = value))
        }
    }

    /**
     * Reprocessa os cálculos assim que algum dado sofre alteração e atualiza o estado geral.
     */
    private fun recalculate(state: TipUiState): TipUiState {
        // Iremos considerar que o usuário digita centavos, para ficar igual a uma maquininha de cartão de crédito.
        // Assim, digitar "123" resultará em 1.23 internamente.
        // Convertendo de String para Double de forma segura: se não conseguir converte, adota 0.0.
        
        val digitsDouble = state.billAmount.toDoubleOrNull() ?: 0.0
        val amountDouble = digitsDouble / 100.0

        val tip15 = TipCalculator.calcularGorjeta(amountDouble, 15.0)
        val total15 = TipCalculator.calcularTotal(amountDouble, tip15)
        
        val customTip = TipCalculator.calcularGorjeta(amountDouble, state.customTipPercentage.toDouble())
        val totalCustom = TipCalculator.calcularTotal(amountDouble, customTip)

        return state.copy(
            tip15 = tip15,
            total15 = total15,
            customTip = customTip,
            totalCustom = totalCustom
        )
    }
}
