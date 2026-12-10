package com.example.securediary

import android.content.Context
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import kotlin.math.min

open class BaseActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val metrics = newBase.resources.displayMetrics
        val smallestWidthPx = min(metrics.widthPixels, metrics.heightPixels)
        val targetDensity = smallestWidthPx / 412f

        val config = Configuration(newBase.resources.configuration)
        config.densityDpi = (targetDensity * 160f).toInt()
        config.fontScale = 1.0f

        val context = newBase.createConfigurationContext(config)
        super.attachBaseContext(context)
    }
}
