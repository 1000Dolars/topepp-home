package com.topepp.app.ui

import androidx.compose.runtime.Composable

/** DELICADO (datos personales): mientras se ve la pantalla que lo llama, el sistema no guarda ninguna foto de ella. */
@Composable
expect fun OcultarEnRecientes()
