package com.topepp.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.topepp.app.data.AlmacenAndroid
import com.topepp.app.ui.AppUi
import com.topepp.app.ui.abrir
import com.topepp.app.ui.tema.TemaTopEpp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // La app es siempre clara: sin esto, en modo oscuro la hora saldría blanca sobre blanco.
        val barra = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = barra, navigationBarStyle = barra)
        super.onCreate(savedInstanceState)
        // DELICADO (seguridad): otra app puede abrir esta pantalla con datos extra, y Android los
        // pasaría a los ViewModel y a la navegación. La app no usa ninguno.
        intent?.replaceExtras(Bundle())
        val repositorio = (application as TopEppApp).catalogo
        // El de la aplicación: el carrito vive más que esta pantalla y no debe retenerla en memoria.
        val almacen = AlmacenAndroid(applicationContext)
        setContent { TemaTopEpp { AppUi(repositorio, almacen, this::abrir) } }
    }
}
