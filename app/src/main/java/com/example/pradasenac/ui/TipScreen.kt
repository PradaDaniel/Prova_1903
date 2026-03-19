package com.example.pradasenac.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pradasenac.viewmodel.TipViewModel
import java.text.NumberFormat
import java.util.Locale

/**
 * Tela principal do aplicativo de Calculadora de Gorjeta.
 * Esta função Composable observa o estado emitido pelo ViewModel e desenha a interface com base nisto.
 * 
 * @param viewModel A instância do [TipViewModel] que contém a lógica e o estado da tela.
 */
@Composable
fun TipScreen(viewModel: TipViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    fun formatCurrency(amount: Double): String {
        val ptBr = Locale("pt", "BR")
        val format = NumberFormat.getCurrencyInstance(ptBr)
        return format.format(amount)
    }

    // Extrai e formata o valor da conta.
    // O valor armazenado como String é convertido para Double e dividido por 100
    // pois consideramos que os últimos dois dígitos representam os centavos.
    val billAmountValue = (uiState.billAmount.toDoubleOrNull() ?: 0.0) / 100.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Calculadora de Gorjeta", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(24.dp))

        // Display principal com o valor gigante da conta formatado em moeda (R$)
        Text(
            text = formatCurrency(billAmountValue),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Container dos Cartões de Informação (Cards)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TipCard(
                modifier = Modifier.weight(1f),
                title = "Gorjeta 15%",
                tipAmount = formatCurrency(uiState.tip15),
                totalAmount = formatCurrency(uiState.total15)
            )

            TipCard(
                modifier = Modifier.weight(1f),
                title = "Custom: ${uiState.customTipPercentage.toInt()}%",
                tipAmount = formatCurrency(uiState.customTip),
                totalAmount = formatCurrency(uiState.totalCustom)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Ajustar Gorjeta: ${uiState.customTipPercentage.toInt()}%",
            fontWeight = FontWeight.SemiBold
        )
        Slider(
            value = uiState.customTipPercentage,
            onValueChange = { viewModel.onSliderChanged(it) },
            valueRange = 0f..30f,
            steps = 29, // Incrementos de 1% entre 0% e 30% (30 posições/passos totais)
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.weight(1f))

        // Teclado Numérico Customizado
        CustomKeypad(
            onDigit = { viewModel.onDigitPressed(it) },
            onDelete = { viewModel.onDeletePressed() }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Componente visual de um Cartão (Card) informativo que exibe dados de gorjeta e total.
 * 
 * @param title O título do cartão (Ex: "Gorjeta 15%")
 * @param tipAmount O valor a ser exibido da gorjeta formatado em moeda
 * @param totalAmount O valor a ser exibido do total (conta + gorjeta) formatado em moeda
 */
@Composable
fun TipCard(modifier: Modifier = Modifier, title: String, tipAmount: String, totalAmount: String) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(text = "Gorjeta", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = tipAmount, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.secondary)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(text = "Total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = totalAmount, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
        }
    }
}

/**
 * Componente que renderiza um teclado numérico com botões "redondos".
 * 
 * @param onDigit Callback acionado quando um número é clicado (passando o dígito como String).
 * @param onDelete Callback acionado quando o botão "DEL" (deletar) é clicado.
 */
@Composable
fun CustomKeypad(onDigit: (String) -> Unit, onDelete: () -> Unit) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "DEL")
    )

    Column(
        modifier = Modifier.fillMaxWidth(0.8f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        for (row in rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (key in row) {
                    if (key.isEmpty()) {
                        Spacer(modifier = Modifier.size(72.dp))
                    } else {
                        KeypadButton(
                            text = key,
                            isDel = key == "DEL",
                            onClick = {
                                if (key == "DEL") onDelete()
                                else onDigit(key)
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Componente de botão individual do teclado numérico.
 * Trata o estilo dependendo se é um botão de deleção ("DEL") ou um número padrão.
 */
@Composable
fun KeypadButton(text: String, isDel: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(
                if (isDel) MaterialTheme.colorScheme.errorContainer 
                else MaterialTheme.colorScheme.primaryContainer
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = if (isDel) 20.sp else 28.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDel) MaterialTheme.colorScheme.onErrorContainer 
                    else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}
