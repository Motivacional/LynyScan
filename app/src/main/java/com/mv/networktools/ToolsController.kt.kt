package com.mv.networktools

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ToolsController(
    private val pingUtils: PingUtils,
    private val dnsUtils: DnsUtils,
    private val httpChecker: HttpChecker,
    private val portScanner: PortScanner,
    private val subdomainScanner: SubdomainScanner,
    private val ui: UiUtils,
    private val scope: CoroutineScope
) {

    fun ping(host: String) {
        ui.atualizarStatus("📡 Executando Ping...")
        scope.launch {
            val resultado = withContext(Dispatchers.IO) { pingUtils.ping(host) }
            ui.atualizarResultado(resultado)
            ui.atualizarStatus("✅ Ping concluído")
        }
    }

    fun dns(host: String) {
        ui.atualizarStatus("🌐 Consultando DNS...")
        scope.launch {
            val resultado = withContext(Dispatchers.IO) { dnsUtils.lookup(host) }
            ui.atualizarResultado(resultado)
            ui.atualizarStatus("✅ DNS concluído")
        }
    }

    fun http(host: String) {
        ui.atualizarStatus("🌍 Verificando HTTP...")
        scope.launch {
            val resultado = withContext(Dispatchers.IO) { httpChecker.analisar(host) }
            ui.atualizarResultado(resultado)
            ui.atualizarStatus("✅ HTTP concluído")
        }
    }

    fun scanner(host: String) {
        ui.atualizarStatus("🔎 Escaneando portas...")
        scope.launch {
            val resultado = withContext(Dispatchers.IO) { portScanner.scannerAutomatico(host) }
            ui.atualizarResultado(resultado)
            ui.atualizarStatus("✅ Scanner concluído")
        }
    }

    fun porta(host: String, porta: Int) {
        ui.atualizarStatus("🔌 Testando porta...")
        scope.launch {
            // Agora chamando o método atualizado testarServico
            val resultado = withContext(Dispatchers.IO) { portScanner.testarServico(host, porta) }
            
            val texto = if (resultado.aberta) {
                "🟢 Porta aberta\n\nHost: $host\nPorta: $porta\nStatus: ${resultado.status}\nTempo: ${resultado.tempo} ms"
            } else {
                "🔴 Porta fechada\n\nHost: $host\nPorta: $porta"
            }
            
            ui.atualizarResultado(texto)
            ui.atualizarStatus("✅ Teste concluído")
        }
    }

    fun subdominios(host: String) {
        ui.atualizarStatus("🔍 Buscando subdomínios...")
        scope.launch {
            val resultado = withContext(Dispatchers.IO) { subdomainScanner.scan(host) }
            ui.atualizarResultado(resultado)
            ui.atualizarStatus("✅ Busca concluída")
        }
    }
}
