package br.com.tomapromo.app

import android.app.Application

class TomapromoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        KoinInit(applicationContext).init()
    }
}