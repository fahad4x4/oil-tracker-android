package com.oiltracker.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.oiltracker.app.data.prefs.AppSettings
import com.oiltracker.app.ui.navigation.AppNavigation
import com.oiltracker.app.ui.theme.OilTrackerTheme
import java.util.Locale

class MainActivity : ComponentActivity() {

    /**
     * The app ships Arabic only, so it pins its own locale instead of following
     * the device language. Without this, framework and Material components (the
     * date picker in particular) fall back to the system language and appear in
     * English in the middle of an Arabic screen.
     *
     * The `u-nu-latn` extension keeps Western digits, which is how every other
     * number in the app is rendered.
     */
    override fun attachBaseContext(newBase: Context) {
        val configuration = Configuration(newBase.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag("ar-SA-u-nu-latn"))
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as OilTrackerApp).container

        setContent {
            val settings by container.repository.settings.collectAsStateWithLifecycle(
                initialValue = AppSettings()
            )

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                OilTrackerTheme(themeMode = settings.themeMode) {
                    AppNavigation(container = container)
                }
            }
        }
    }
}
