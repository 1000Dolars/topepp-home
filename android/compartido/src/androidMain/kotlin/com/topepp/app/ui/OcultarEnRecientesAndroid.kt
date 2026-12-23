package com.topepp.app.ui

import android.view.WindowManager.LayoutParams.FLAG_SECURE
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/** También impide hacer capturas de esa pantalla. */
@Composable
actual fun OcultarEnRecientes() {
    val ventana = LocalActivity.current?.window ?: return
    DisposableEffect(ventana) {
        ventana.addFlags(FLAG_SECURE)
        onDispose { ventana.clearFlags(FLAG_SECURE) }
    }
}
