package com.topepp.app

import android.app.Application
import com.topepp.app.data.CatalogoRepository

class TopEppApp : Application() {
    lateinit var catalogo: CatalogoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        catalogo = CatalogoRepository(assets)
    }
}
