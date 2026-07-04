package com.mv.networktools

import java.net.InetAddress

class PingUtils {

    fun ping(host: String): String {

        return try {

            val inet = InetAddress.getByName(host)

            val inicio = System.currentTimeMillis()
            val ok = inet.isReachable(3000)
            val fim = System.currentTimeMillis()

            if (ok) {
                """
✅ Host acessível.

🌐 IP: ${inet.hostAddress}
⏱ Tempo: ${fim - inicio} ms
                """.trimIndent()
            } else {
                "❌ Host não respondeu."
            }

        } catch (e: Exception) {
            "Erro:\n${e.message}"
        }
    }
}