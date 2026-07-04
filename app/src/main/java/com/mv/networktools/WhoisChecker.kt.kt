package com.mv.networktools

import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.InetSocketAddress
import java.net.Socket

class WhoisChecker {

    private val timeout = 8000

    fun consultar(dominio: String): String {

        val host = dominio.trim().lowercase()

        if (host.isEmpty()) {
            return "❌ Informe um domínio."
        }

        return try {

            val servidorWhois = descobrirServidor(host)

            if (servidorWhois == null) {
                return "❌ Não foi possível localizar o servidor WHOIS."
            }

            val resposta = consultarServidor(
                servidorWhois,
                host
            )

            formatarResultado(
                host,
                servidorWhois,
                resposta
            )

        } catch (e: Exception) {

            """
❌ Erro ao consultar WHOIS

${e.message}
            """.trimIndent()

        }

    }

    private fun descobrirServidor(dominio: String): String? {

        val resposta = consultarServidor(
            "whois.iana.org",
            dominio
        )

        resposta.lineSequence().forEach { linha ->

            if (linha.startsWith("refer:", true)) {

                return linha.substringAfter(":").trim()

            }

        }

        return when {

            dominio.endsWith(".br") ->
                "whois.registro.br"

            dominio.endsWith(".com") ->
                "whois.verisign-grs.com"

            dominio.endsWith(".net") ->
                "whois.verisign-grs.com"

            dominio.endsWith(".org") ->
                "whois.pir.org"

            dominio.endsWith(".info") ->
                "whois.afilias.net"

            dominio.endsWith(".biz") ->
                "whois.nic.biz"

            dominio.endsWith(".io") ->
                "whois.nic.io"

            dominio.endsWith(".xyz") ->
                "whois.nic.xyz"

            else ->
                null

        }

    }

    private fun consultarServidor(
        servidor: String,
        dominio: String
    ): String {

        val socket = Socket()

        socket.connect(
            InetSocketAddress(
                servidor,
                43
            ),
            timeout
        )

        socket.soTimeout = timeout

        socket.getOutputStream().write(
            "$dominio\r\n".toByteArray()
        )

        val leitor = BufferedReader(
            InputStreamReader(
                socket.getInputStream()
            )
        )

        val resposta = StringBuilder()

        var linha: String?

        while (true) {

            linha = leitor.readLine() ?: break

            resposta.append(linha)
                .append("\n")

        }

        leitor.close()
        socket.close()

        return resposta.toString()

    }

    private fun formatarResultado(
        dominio: String,
        servidor: String,
        resposta: String
    ): String {

        return buildString {

            appendLine("🌐 Domínio")
            appendLine(dominio)
            appendLine()

            appendLine("🖥 Servidor WHOIS")
            appendLine(servidor)
            appendLine()

            appendLine("📄 Resultado")
            appendLine()

            append(
                resposta.trim()
            )

        }

    }

}