package com.topepp.app.logica

import kotlinx.coroutines.delay

enum class MetodoPago(val texto: String) { TARJETA("Tarjeta de crédito o débito"), YAPE("Yape"), PLIN("Plin") }

/**
 * DELICADO (dinero): pago de demostración. No cobra, no pide datos de tarjeta y no usa la red.
 *
 * Al conectar Culqi, esta función llamará a un servidor de TopEpp. La llave secreta vive allí,
 * nunca en la app: cualquiera puede abrir un APK y leerla.
 */
suspend fun pagarDemostracion(aprobar: Boolean): Boolean {
    delay(1500)
    return aprobar
}
