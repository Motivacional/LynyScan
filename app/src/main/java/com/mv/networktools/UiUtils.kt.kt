package com.mv.networktools

import android.widget.TextView

class UiUtils(
    private val txtStatus: TextView,
    private val txtResultado: TextView
) {

    fun atualizarStatus(texto: String) {

        txtStatus.post {

            txtStatus.text = texto

        }

    }

    fun atualizarResultado(texto: String) {

        txtResultado.post {

            txtResultado.text = texto

        }

    }

    fun limpar() {

        txtStatus.post {

            txtStatus.text = "🟢 Pronto"

        }

        txtResultado.post {

            txtResultado.text = ""

        }

    }

}