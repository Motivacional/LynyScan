package com.mv.networktools

import java.net.URL
import javax.net.ssl.HttpsURLConnection

class SslChecker {

    fun verificar(host: String): String {

        return try {

            val url = URL("https://$host")

            val conexao = url.openConnection() as HttpsURLConnection

            conexao.connectTimeout = 5000
            conexao.readTimeout = 5000
            conexao.connect()

            val protocolo = conexao.cipherSuite

            """
🔒 SSL / HTTPS
══════════════════════

Status:
✅ Certificado válido

Criptografia:
$protocolo

HTTPS:
Disponível
            """.trimIndent()

        } catch (e: Exception) {

            """
🔒 SSL / HTTPS
══════════════════════

❌ HTTPS indisponível

Erro:
${e.message}
            """.trimIndent()

        }

    }

}