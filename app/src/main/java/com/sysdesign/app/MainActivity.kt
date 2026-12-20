package com.sysdesign.app

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.sysdesign.app.notify.Routes
import com.sysdesign.app.ui.navigation.SysDesignNavHost
import com.sysdesign.app.ui.theme.SysDesignTheme
import com.sysdesign.app.ui.theme.isThemeDark
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    /** Route requested by a notification tap, consumed by the nav host. */
    private val pendingRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingRoute.value = intent?.getStringExtra(Routes.EXTRA_ROUTE)
        lifecycleScope.launch { container.repository.applyStreakFreeze() }
        setContent {
            val state by container.repository.state.collectAsStateWithLifecycle()
            val dark = isThemeDark(state.settings.themeMode)
            DisposableEffect(dark) {
                val style = if (dark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose {}
            }
            SysDesignTheme(mode = state.settings.themeMode) {
                SysDesignNavHost(
                    state = state,
                    repository = container.repository,
                    pendingRoute = pendingRoute.value,
                    onRouteConsumed = { pendingRoute.value = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(Routes.EXTRA_ROUTE)?.let { pendingRoute.value = it }
    }
}
