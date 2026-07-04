package com.mv.networktools

import java.net.InetAddress

class DnsUtils {

    fun lookup(host: String): String {

        return try {

            val ips = InetAddress.getAllByName(host)

            val texto = StringBuilder()

            texto.append("🌐 DNS Lookup\n\n")
            texto.append("Host: $host\n\n")

            ips.forEachIndexed { index, ip ->
                texto.append("${index + 1}. ${ip.hostAddress}\n")
            }

            texto.toString()

        } catch (e: Exception) {

            "Erro:\n${e.message}"

        }

    }

}