package com.mv.networktools

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent

class ClipboardUtils(private val context: Context) {

    fun copiar(texto: String) {

        val clipboard =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("Resultado", texto)

        clipboard.setPrimaryClip(clip)

    }

    fun compartilhar(texto: String) {

        val intent = Intent(Intent.ACTION_SEND)

        intent.type = "text/plain"

        intent.putExtra(Intent.EXTRA_TEXT, texto)

        context.startActivity(
            Intent.createChooser(intent, "Compartilhar")
        )

    }

}