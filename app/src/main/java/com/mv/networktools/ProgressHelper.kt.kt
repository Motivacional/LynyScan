package com.mv.networktools

import android.widget.ProgressBar
import android.widget.TextView

class ProgressHelper(
    private val progressBar: ProgressBar,
    private val txtProgress: TextView
) {

    fun iniciar() = atualizar(0)
    fun ping() = atualizar(15)
    fun dns() = atualizar(30)
    fun http() = atualizar(50)
    fun ssl() = atualizar(70)
    fun portas() = atualizar(85)
    
    // Este método é essencial para o fluxo do seu SmartScanner
    fun subdominios() = atualizar(95)
    
    // Métodos extras para manter a consistência
    fun reverseDns() = atualizar(97)
    fun whois() = atualizar(98)
    
    fun finalizar() = atualizar(100)

    private fun atualizar(valor: Int) {
        progressBar.post {
            progressBar.progress = valor
            txtProgress.text = "$valor%"
        }
    }
}
