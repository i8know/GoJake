package com.nusantara.gojekclone

import android.app.Application
import com.nusantara.gojekclone.di.AppContainer
import java.io.File
import org.osmdroid.config.Configuration

class GoJakeApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        configureOsmDroid()
        container = AppContainer(this)
    }

    private fun configureOsmDroid() {
        val prefs = getSharedPreferences("osmdroid_cfg", MODE_PRIVATE)
        val osmConfig = Configuration.getInstance()
        osmConfig.load(this, prefs)
        osmConfig.userAgentValue = "$packageName/${BuildConfig.VERSION_NAME}"
        val baseDir = File(cacheDir, "osmdroid").apply { mkdirs() }
        val tileDir = File(baseDir, "tiles").apply { mkdirs() }
        osmConfig.osmdroidBasePath = baseDir
        osmConfig.osmdroidTileCache = tileDir
        osmConfig.save(this, prefs)
    }
}
