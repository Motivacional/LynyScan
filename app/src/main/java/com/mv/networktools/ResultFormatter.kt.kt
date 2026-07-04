package com.mv.networktools

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultFormatter {

    private val linha =
        "════════════════════════════════════════"

    private val separador =
        "────────────────────────────────────────"

    fun titulo(titulo: String): String {

        val data = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        return buildString {

            appendLine(linha)
            appendLine("🔎 MV HOST ANALYZER")
            appendLine(linha)
            appendLine()

            appendLine("📋 $titulo")
            appendLine("📅 $data")
            appendLine()

        }

    }

    fun secao(nome: String): String {

        return buildString {

            appendLine()
            appendLine("📌 $nome")
            appendLine(separador)

        }

    }

    fun info(
        chave: String,
        valor: String
    ): String {

        return "• $chave: $valor\n"

    }

    fun sucesso(texto: String): String {

        return "✅ $texto\n"

    }

    fun alerta(texto: String): String {

        return "⚠️ $texto\n"

    }

    fun erro(texto: String): String {

        return "❌ $texto\n"

    }

    fun fim(tempo: Long): String {

        return buildString {

            appendLine()
            appendLine(linha)
            appendLine("✅ ANÁLISE CONCLUÍDA")
            appendLine(linha)
            appendLine()

            appendLine("⏱ Tempo total: ${tempo} ms")
            appendLine()

            appendLine("Gerado por")
            appendLine("MV Host Analyzer")

        }

    }

}