package com.example.pradasenac.domain

/**
 * Objeto responsável por isolar a lógica de negócios da calculadora de gorjetas.
 * Contém funções puras, ou seja, funções que não dependem de estado externo 
 * e sempre retornam o mesmo resultado para os mesmos parâmetros fornecidos.
 * 
 * Este design é ideal para facilitar testes unitários e separar lógica da UI.
 */
object TipCalculator {

    /**
     * Calcula o valor monetário da gorjeta baseado no valor total da conta e no percentual desejado.
     * 
     * @param valor O valor original da conta (em formato Double).
     * @param percentual A porcentagem da gorjeta que será aplicada (ex: 15.0 para 15%).
     * @return O valor calculado da gorjeta em formato Double. Retorna 0.0 se os valores forem negativos.
     */
    fun calcularGorjeta(valor: Double, percentual: Double): Double {
        if (valor < 0 || percentual < 0) return 0.0
        return valor * (percentual / 100.0)
    }

    /**
     * Calcula o total da conta somando o valor original mais o valor calculado da gorjeta.
     * 
     * @param valor O valor original da conta.
     * @param gorjeta O valor da gorjeta a ser adicionado.
     * @return O total a ser pago (valor + gorjeta). Retorna 0.0 se os valores forem negativos.
     */
    fun calcularTotal(valor: Double, gorjeta: Double): Double {
        if (valor < 0 || gorjeta < 0) return 0.0
        return valor + gorjeta
    }
}
