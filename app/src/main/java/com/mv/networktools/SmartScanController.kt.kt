package com.mv.networktools

import android.widget.TextView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SmartScanController(
    private val smartScanner: SmartScanner,
    private val progressHelper: ProgressHelper,
    private val txtStatus: TextView,
    private val txtResultado: TextView,
    private val scope: CoroutineScope // Passamos o escopo da Activity/Fragment
) {

    fun iniciar(host: String) {
        progressHelper.iniciar()
        txtResultado.text = ""
        txtStatus.text = "🚀 Preparando análise..."

        // Usamos o scope injetado (que deve ser o lifecycleScope da Activity)
        scope.launch {
            // O trabalho pesado roda na thread de IO
            val resultado = withContext(Dispatchers.IO) {
                smartScanner.executar(host) { status ->
                    // Atualização de UI deve ser feita na thread principal
                    txtStatus.post {
                        when {
                            status.contains("Ping", true) -> progressHelper.ping()
                            status.contains("DNS", true) -> progressHelper.dns()
                            status.contains("HTTP", true) -> progressHelper.http()
                            status.contains("SSL", true) -> progressHelper.ssl()
                            status.contains("porta", true) -> progressHelper.portas()
                            status.contains("subdom", true) -> progressHelper.subdominios()
                            status.contains("Reverse", true) -> progressHelper.reverseDns()
                            status.contains("WHOIS", true) -> progressHelper.whois()
                        }
                        txtStatus.text = status
                    }
                }
            }

            // Quando a corrotina terminar, atualizamos o resultado final
            progressHelper.finalizar()
            txtStatus.text = "✅ Análise concluída"
            txtResultado.text = resultado
        }
    }
}
