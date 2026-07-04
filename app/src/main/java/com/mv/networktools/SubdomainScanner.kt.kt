package com.mv.networktools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class SubdomainScanner {

    suspend fun scan(host: String): String = withContext(Dispatchers.IO) {
        val subdomains = mutableSetOf<String>()
        val texto = StringBuilder()
        texto.append("🌍 SUBDOMÍNIOS (via crt.sh + Hackertarget)\n")
        texto.append("══════════════════════\n\n")

        // Fonte 1: crt.sh
        subdomains.addAll(fetchCrtSh(host))
        
        // Fonte 2: Hackertarget
        subdomains.addAll(fetchHackerTarget(host))

        val sortedList = subdomains.filter { it.contains(host) && !it.startsWith("*") }.sorted()

        if (sortedList.isEmpty()) {
            texto.append("Nenhum subdomínio encontrado.\n")
        } else {
            sortedList.forEach { texto.append(" $it\n") }
            texto.append("\nTotal: ${sortedList.size}\n")
        }

        texto.append("\n══════════════════════\n")
        return@withContext texto.toString()
    }

    private fun fetchCrtSh(host: String): Set<String> {
        return try {
            val url = URL("https://crt.sh/?q=%.$host&output=json")
            val conn = url.openConnection() as HttpURLConnection
            conn.setRequestProperty("User-Agent", "Mozilla/5.0")
            val json = conn.inputStream.bufferedReader().use { it.readText() }
            // Regex simples para extrair common_name sem precisar de GSON para performance
            Regex(""""common_name":"([^"]+)"""").findAll(json).map { it.groupValues[1] }.toSet()
        } catch (e: Exception) { emptySet() }
    }

    private fun fetchHackerTarget(host: String): Set<String> {
        return try {
            val url = URL("https://api.hackertarget.com/hostsearch/?q=$host")
            val conn = url.openConnection() as HttpURLConnection
            conn.inputStream.bufferedReader().useLines { lines ->
                lines.map { it.substringBefore(",") }.toSet()
            }
        } catch (e: Exception) { emptySet() }
    }
}
