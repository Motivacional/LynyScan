package com.mv.networktools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.net.HttpURLConnection
import java.net.URL
import java.net.*
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLException

class HttpChecker {

    data class HttpResult(
        val protocolo: String,
        val codigo: Int,
        val sucesso: Boolean,
        val motivo: String,
        val servidor: String = "-",
        val tempo: Long = 0
    )

    private fun verificar(urlTexto: String): HttpResult {
        val protocolo = if (urlTexto.startsWith("https")) "HTTPS" else "HTTP"
        var conexao: HttpURLConnection? = null

        return try {
            val inicio = System.currentTimeMillis()
            val url = URL(urlTexto)
            conexao = url.openConnection() as HttpURLConnection
            
            conexao.apply {
                requestMethod = "HEAD" // Mais rápido
                connectTimeout = 7000
                readTimeout = 7000
                setRequestProperty("User-Agent", "MV Analyzer")
            }

            val codigo = conexao.responseCode
            val tempo = System.currentTimeMillis() - inicio
            val servidor = conexao.getHeaderField("Server") ?: "Desconhecido"

            HttpResult(protocolo, codigo, true, "Sucesso", servidor, tempo)

        } catch (e: Exception) {
            val msg = when (e) {
                is UnknownHostException -> "DNS não pôde resolver o domínio."
                is SocketTimeoutException -> "Timeout (Demorou para responder)."
                is ConnectException -> "Conexão recusada."
                is SSLHandshakeException -> "Falha no handshake SSL."
                else -> e.message ?: "Erro desconhecido."
            }
            HttpResult(protocolo, 0, false, msg)
        } finally {
            conexao?.disconnect() // Libera recursos sempre
        }
    }

    // Agora é uma função 'suspend' para ser chamada dentro de uma Coroutine
    suspend fun analisar(host: String): String = coroutineScope {
        // Executa ambos em paralelo
        val deferredHttp = async(Dispatchers.IO) { verificar("http://$host") }
        val deferredHttps = async(Dispatchers.IO) { verificar("https://$host") }

        val http = deferredHttp.await()
        val https = deferredHttps.await()

        // Montagem do resultado
        val texto = StringBuilder("🌐 Análise: $host\n════════════════════════════\n")
        
        listOf(http, https).forEach { res ->
            texto.append("► ${res.protocolo}: ${if (res.sucesso) "✅ ONLINE" else "❌ INDISPONÍVEL"}\n")
            if (res.sucesso) {
                texto.append("  Status: ${res.codigo} | Tempo: ${res.tempo}ms | Servidor: ${res.servidor}\n")
            } else {
                texto.append("  Motivo: ${res.motivo}\n")
            }
        }

        texto.append("════════════════════════════\n")
        val statusFinal = when {
            http.sucesso && https.sucesso -> "✅ HTTP e HTTPS disponíveis."
            https.sucesso -> "✅ Apenas HTTPS disponível."
            http.sucesso -> "✅ Apenas HTTP disponível."
            else -> "❌ Host inacessível."
        }
        texto.append(statusFinal)
        
        texto.toString()
    }
}
