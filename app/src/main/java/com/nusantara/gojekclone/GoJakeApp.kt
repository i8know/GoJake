package com.nusantara.gojekclone

import android.app.Application
import com.nusantara.gojekclone.di.AppContainer

class GoJakeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
