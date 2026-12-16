package com.selcuk.zenithplanner

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.DisposableEffect
import com.selcuk.zenithplanner.notifications.ReminderScheduler
import com.selcuk.zenithplanner.ui.ZenithPlannerApp
import com.selcuk.zenithplanner.ui.theme.ThemeSettings
import com.selcuk.zenithplanner.ui.theme.ZenithPlannerTheme
import com.selcuk.zenithplanner.ui.theme.isPlannerDark

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ThemeSettings.load(this)
        ReminderScheduler.ensureChannel(this)
        ReminderScheduler.restoreIfEnabled(this)
        setContent {
            val dark = isPlannerDark()
            // Keep status/navigation bar icon colors in sync with the in-app theme choice.
            DisposableEffect(dark) {
                val style = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            ZenithPlannerTheme {
                ZenithPlannerApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        (application as ZenithPlannerApplication).subscriptionManager.refreshPurchases()
    }
}
