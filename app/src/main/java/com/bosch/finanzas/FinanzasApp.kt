package com.bosch.finanzas

import android.app.Application
import com.bosch.finanzas.data.TokenStore
import com.bosch.finanzas.data.local.InvitadoLocal

class FinanzasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        TokenStore.init(this)
        InvitadoLocal.init(this)
    }
}