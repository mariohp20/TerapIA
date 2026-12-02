package com.pe.terapia

import android.app.Application
import com.pe.terapia.di.adminModule
import com.pe.terapia.di.authModule
import com.pe.terapia.di.citaModule
import com.pe.terapia.di.apiModule
import com.pe.terapia.di.dashboardModule
import com.pe.terapia.di.firebaseModule
import com.pe.terapia.di.pagoModule
import com.pe.terapia.di.historiaClinicaModule
import com.pe.terapia.di.perfilModule
import com.pe.terapia.di.tiempoModule
import com.pe.terapia.di.roomModule
import com.pe.terapia.di.pdfModule
import com.pe.terapia.di.chatModule
import com.pe.terapia.di.notificacionesModule
import com.pe.terapia.di.temaModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class TerapiaApp : Application(){
    override fun onCreate() {
        super.onCreate()

        AppCheckInitializer.initialize()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@TerapiaApp)
            modules(listOf(firebaseModule, authModule, citaModule, apiModule, perfilModule, pagoModule, adminModule,
                historiaClinicaModule, tiempoModule, roomModule, pdfModule, chatModule,
                dashboardModule, notificacionesModule, temaModule
            ))
        }
    }
}
