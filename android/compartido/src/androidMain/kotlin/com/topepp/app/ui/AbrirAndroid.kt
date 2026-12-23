package com.topepp.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

/** Abre WhatsApp, el teléfono, el correo o un PDF con la app que tenga el cliente. */
fun Context.abrir(enlace: String) {
    val accion = when (enlace.substringBefore(':')) {
        "tel" -> Intent.ACTION_DIAL // solo marca: el cliente decide si llama
        "mailto" -> Intent.ACTION_SENDTO
        else -> Intent.ACTION_VIEW
    }
    try {
        startActivity(Intent(accion, Uri.parse(enlace)))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, "No hay ninguna app para abrir este enlace.", Toast.LENGTH_LONG).show()
    }
}
