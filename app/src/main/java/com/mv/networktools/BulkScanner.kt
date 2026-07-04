package com.mv.networktools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

class BulkScanner {
    private val client = OkHttpClient()

    // O retorno agora é formatado para facilitar a coloração no terminal
    suspend fun testarHttp(host: String): String = withContext(Dispatchers.IO) {
        try {
            val url = if (host.startsWith("http")) host else "https://$host"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                val server = response.header("Server") ?: "Unknown"
                // Retorno formatado: "200 [ServerName]"
                "${response.code} [$server]"
            }
        } catch (e: Exception) {
            // Retorno de erro curto para o terminal
            "ERR [Offline]"
        }
    }
}
