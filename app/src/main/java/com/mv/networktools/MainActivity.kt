package com.mv.networktools

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*

class MainActivity : AppCompatActivity() {

    private lateinit var etHost: EditText
    private lateinit var txtResultado: TextView
    private var scanJob: Job? = null 
    private var animJob: Job? = null 

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etHost = findViewById(R.id.etHost)
        txtResultado = findViewById(R.id.txtResultado)

        // Botões das ferramentas
        val btnBulk = findViewById<Button>(R.id.btnBulkHttp)
        val btnPing = findViewById<CardView>(R.id.btnPing)
        val btnDns = findViewById<CardView>(R.id.btnDns)
        val btnHttp = findViewById<CardView>(R.id.btnHttp)
        val btnPort = findViewById<CardView>(R.id.btnPort)
        val btnSub = findViewById<CardView>(R.id.btnSubdomain)
        val btnWhois = findViewById<CardView>(R.id.btnWhois)
        val btnStop = findViewById<Button>(R.id.btnStop)
        val btnCopy = findViewById<Button>(R.id.btnCopy)

        fun iniciarAnimacao(msg: String) {
            animJob?.cancel()
            animJob = lifecycleScope.launch(Dispatchers.Main) {
                var cont = 0
                while (isActive) {
                    val pontos = ".".repeat((cont % 3) + 1)
                    txtResultado.text = "> $msg $pontos"
                    delay(500)
                    cont++
                }
            }
        }

        // Ações das ferramentas
        btnPing.setOnClickListener { iniciarAnimacao("Pingando"); executarAcao { PingUtils().ping(etHost.text.toString().trim()) } }
        btnDns.setOnClickListener { iniciarAnimacao("Consultando DNS"); executarAcao { DnsUtils().lookup(etHost.text.toString().trim()) } }
        btnHttp.setOnClickListener { iniciarAnimacao("Analisando HTTP"); executarAcao { HttpChecker().analisar(etHost.text.toString().trim()) } }
        btnPort.setOnClickListener { iniciarAnimacao("Scaneando Portas"); executarAcao { PortScanner().scannerAutomatico(etHost.text.toString().trim()) } }
        btnSub.setOnClickListener { iniciarAnimacao("Buscando Subdomínios"); executarAcao { SubdomainScanner().scan(etHost.text.toString().trim()) } }
        btnWhois.setOnClickListener { iniciarAnimacao("Consultando WHOIS"); executarAcao { WhoisChecker().consultar(etHost.text.toString().trim()) } }

        // Ações de controle
        btnStop.setOnClickListener {
            scanJob?.cancel()
            animJob?.cancel()
            txtResultado.text = "> [SCAN INTERROMPIDO]"
            Toast.makeText(this, "Processo parado!", Toast.LENGTH_SHORT).show()
        }

        btnCopy.setOnClickListener {
            val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("LynxScanLogs", txtResultado.text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Logs copiados!", Toast.LENGTH_SHORT).show()
        }
    }

    // Esta função deve ficar DENTRO da classe MainActivity, antes da última chave '}'
    private fun executarAcao(bloco: suspend () -> String) {
        scanJob?.cancel()
        scanJob = lifecycleScope.launch(Dispatchers.IO) {
            try {
                val resultado = bloco()
                withContext(Dispatchers.Main) { 
                    animJob?.cancel()
                    txtResultado.text = resultado ?: "> Sem retorno."
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { 
                    animJob?.cancel()
                    txtResultado.text = "> Erro: ${e.message}" 
                }
            }
        }
    }
} // <--- Esta chave final fecha a classe MainActivity
