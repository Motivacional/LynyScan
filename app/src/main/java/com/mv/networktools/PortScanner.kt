package com.mv.networktools

import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

class PortScanner {

    private val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.SECONDS)
        .build()

    data class ScanResult(val aberta: Boolean, val status: String, val tempo: Long)

    fun testarServico(host: String, porta: Int): ScanResult {
        // 1. Testa se a porta responde
        try {
            val socket = Socket()
            val inicio = System.currentTimeMillis()
            socket.connect(InetSocketAddress(host, porta), 2000)
            socket.close()
            val tempo = System.currentTimeMillis() - inicio

            // 2. Se abriu, tenta identificar o serviço via HTTP
            if (porta == 80 || porta == 443 || porta == 8080 || porta == 8443) {
                val protocol = if (porta == 443 || porta == 8443) "https" else "http"
                val url = "$protocol://$host:$porta"
                
                return try {
                    val request = Request.Builder().url(url).head().build()
                    client.newCall(request).execute().use { response ->
                        val server = response.header("Server") ?: "Desconhecido"
                        // CORREÇÃO: Removido o espaço entre $ e {
                        ScanResult(true, "[${response.code}] [$server]", tempo)
                    }
                } catch (e: Exception) {
                    ScanResult(true, "[Aberta] [Serviço não HTTP]", tempo)
                }
            }
            return ScanResult(true, "[Aberta]", tempo)
        } catch (e: Exception) {
            return ScanResult(false, "", 0)
        }
    }

    fun scannerAutomatico(host: String): String {
        val portas = listOf(21, 22, 25, 53, 80, 443, 3306, 8080, 8443)
        val texto = StringBuilder()
        
        texto.append("🚀 Service Scanner\n\n")
        
        for (porta in portas) {
            val res = testarServico(host, porta)
            if (res.aberta) {
                texto.append("🟢 $porta: ${res.status} (${res.tempo}ms)\n")
            }
        }
        return texto.toString()
    }
}
