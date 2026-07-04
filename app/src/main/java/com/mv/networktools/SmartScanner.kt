package com.mv.networktools

import kotlinx.coroutines.coroutineScope

class SmartScanner {

    private val pingUtils = PingUtils()
    private val dnsUtils = DnsUtils()
    private val httpChecker = HttpChecker()
    private val sslChecker = SslChecker()
    private val portScanner = PortScanner()
    private val subdomainScanner = SubdomainScanner() // Instanciado aqui
    private val reverseDnsChecker = ReverseDnsChecker()
    private val whoisChecker = WhoisChecker()
    private val formatter = ResultFormatter()

    suspend fun executar(
        host: String,
        atualizarStatus: (String) -> Unit
    ): String = coroutineScope {

        val inicio = System.currentTimeMillis()
        val texto = StringBuilder()

        atualizarStatus("🚀 Iniciando análise...")

        texto.append(formatter.titulo("🔎 MV HOST ANALYZER"))
        texto.append("🎯 Host: $host\n")
        texto.append("📅 Data: ${java.util.Date()}\n\n")

        atualizarStatus("📡 Executando Ping...")
        texto.append(pingUtils.ping(host)).append("\n\n")

        atualizarStatus("🌐 Consultando DNS...")
        texto.append(dnsUtils.lookup(host)).append("\n\n")

        atualizarStatus("🌍 Verificando HTTP / HTTPS...")
        texto.append(httpChecker.analisar(host)).append("\n\n")

        atualizarStatus("🔒 Verificando SSL...")
        texto.append(sslChecker.verificar(host)).append("\n\n")

        atualizarStatus("🔎 Escaneando portas...")
        texto.append(portScanner.scannerAutomatico(host)).append("\n\n")

        // --- INTEGRAÇÃO DO SUBDOMAIN SCANNER ---
        atualizarStatus("🔍 Procurando subdomínios...")
        try {
            val subResult = subdomainScanner.scan(host)
            texto.append(subResult).append("\n\n")
        } catch (e: Exception) {
            texto.append("🌍 SUBDOMÍNIOS (via crt.sh)\n")
            texto.append("Erro ao buscar subdomínios: ${e.message}\n\n")
        }
        // ---------------------------------------

        atualizarStatus("🔄 Consultando Reverse DNS...")
        texto.append(reverseDnsChecker.consultar(host)).append("\n\n")

        atualizarStatus("🌐 Consultando WHOIS...")
        texto.append(whoisChecker.consultar(host)).append("\n\n")

        atualizarStatus("📝 Gerando relatório...")
        val fim = System.currentTimeMillis()
        texto.append(formatter.fim(fim - inicio))

        atualizarStatus("✅ Smart Scan concluído!")

        return@coroutineScope texto.toString()
    }
}
