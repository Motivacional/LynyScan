package com.mv.networktools

import java.net.InetAddress

class ReverseDnsChecker {

    fun consultar(host: String): String {

        val alvo = host.trim()

        if (alvo.isEmpty()) {
            return "❌ Informe um host ou IP."
        }

        return try {

            val endereco = InetAddress.getByName(alvo)

            val ip = endereco.hostAddress

            val hostname = endereco.canonicalHostName

            buildString {

                appendLine("📥 Host informado")
                appendLine(alvo)
                appendLine()

                appendLine("📍 IP")
                appendLine(ip)
                appendLine()

                appendLine("🌐 Hostname")

                if (hostname.equals(ip, true)) {

                    appendLine("Nenhum Reverse DNS encontrado.")

                } else {

                    appendLine(hostname)

                }

                appendLine()
                appendLine("✅ Consulta finalizada.")

            }

        } catch (e: Exception) {

            buildString {

                appendLine("❌ Erro")
                appendLine()
                appendLine(e.message ?: "Erro desconhecido.")

            }

        }

    }

}