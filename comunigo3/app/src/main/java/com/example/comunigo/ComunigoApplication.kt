package com.example.comunigo

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.example.comunigo.utils.ThemeManager
import com.example.comunigo3.R

class ComunigoApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val themeManager = ThemeManager(this)
        ThemeManager.applyThemeSettings(themeManager.getTheme())

        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityPreCreated(activity: Activity, savedInstanceState: Bundle?) {
                super.onActivityPreCreated(activity, savedInstanceState)
                val currentTheme = ThemeManager(activity).getTheme()
                if (currentTheme == ThemeManager.THEME_CUSTOM) {
                    activity.setTheme(R.style.Theme_Comunigo3_Custom)
                }
            }

            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
