package com.topepp.app.ui

import com.topepp.app.logica.enlaceAscii
import platform.Foundation.NSURL
import platform.UIKit.UIAlertAction
import platform.UIKit.UIAlertActionStyleDefault
import platform.UIKit.UIAlertController
import platform.UIKit.UIAlertControllerStyleAlert
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController

/** Abre WhatsApp, el teléfono, el correo o un PDF. En «tel:», iOS pregunta antes de llamar. */
fun UIViewController.abrir(enlace: String) {
    val direccion = NSURL.URLWithString(enlaceAscii(enlace)) ?: return avisarSinApp()
    UIApplication.sharedApplication.openURL(direccion, emptyMap<Any?, Any>()) { abierto ->
        if (!abierto) avisarSinApp()
    }
}

private fun UIViewController.avisarSinApp() {
    val aviso = UIAlertController.alertControllerWithTitle(
        null, "No hay ninguna app para abrir este enlace.", UIAlertControllerStyleAlert,
    )
    aviso.addAction(UIAlertAction.actionWithTitle("Aceptar", UIAlertActionStyleDefault, null))
    presentViewController(aviso, animated = true, completion = null)
}
