package com.topepp.app

import androidx.compose.ui.window.ComposeUIViewController
import com.topepp.app.data.AlmacenIos
import com.topepp.app.data.CatalogoRepository
import com.topepp.app.data.leerDeLaApp
import com.topepp.app.ui.AppUi
import com.topepp.app.ui.abrir
import com.topepp.app.ui.tema.TemaTopEpp
import platform.UIKit.UIViewController

/** La app entera, para mostrarla desde Swift (ios/TopEpp/TopEppApp.swift). */
fun PantallaIos(): UIViewController {
    // Fuera de la pantalla: el catálogo empieza a leerse ya y no se repite al redibujar.
    val repositorio = CatalogoRepository(::leerDeLaApp)
    val almacen = AlmacenIos()
    lateinit var pantalla: UIViewController
    pantalla = ComposeUIViewController {
        TemaTopEpp { AppUi(repositorio, almacen) { pantalla.abrir(it) } }
    }
    return pantalla
}
