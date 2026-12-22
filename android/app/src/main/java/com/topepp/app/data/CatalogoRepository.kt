package com.topepp.app.data

import android.content.res.AssetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

/**
 * Único punto de acceso a los datos. Hoy lee archivos incluidos en la app;
 * al conectar una base de datos solo cambia el interior de estas dos funciones.
 */
class CatalogoRepository(private val assets: AssetManager) {
    // Empieza al crear la app, sin esperar a que una pantalla lo pida.
    private val carga = CoroutineScope(SupervisorJob() + Dispatchers.IO).async {
        Catalogo(json.decodeFromString<Indice>(leer("indice.json")))
    }

    suspend fun catalogo(): Catalogo = carga.await()

    suspend fun detalle(sku: String): Detalle = withContext(Dispatchers.IO) {
        json.decodeFromString<Detalle>(leer("detalle/$sku.json"))
    }

    private fun leer(ruta: String) = assets.open(ruta).bufferedReader().use { it.readText() }
}
