package com.gt610.lunadial

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gt610.lunadial.data.SettingsStore
import com.gt610.lunadial.model.AppSettings
import com.gt610.lunadial.model.LocaleOption
import com.gt610.lunadial.ui.clock.ClockScreen
import com.gt610.lunadial.ui.settings.SettingsScreen
import com.gt610.lunadial.ui.theme.LunaDialTheme
import com.gt610.lunadial.util.clearStoredAppLocale

@Composable
fun LunaDialApp(settingsStore: SettingsStore) {
  val settings by settingsStore.settings.collectAsStateWithLifecycle()
  var showSettings by rememberSaveable { mutableStateOf(false) }

  ApplyLanguage(settings)

  LunaDialTheme(settings = settings) {
    Surface(
      modifier = Modifier.fillMaxSize(),
      color = MaterialTheme.colorScheme.background,
    ) {
      if (showSettings) {
        BackHandler { showSettings = false }
        SettingsScreen(
          settings = settings,
          onUpdate = settingsStore::update,
          onBack = { showSettings = false },
        )
      } else {
        ClockScreen(
          settings = settings,
          onUpdate = settingsStore::update,
          onOpenSettings = { showSettings = true },
        )
      }
    }
  }
}

/**
 * Applies the stored language. A change recreates the activity, because the
 * activity handles configuration changes itself and the new context picks the
 * language up in [MainActivity.attachBaseContext]. The remembered value keeps
 * the recreation from looping on startup.
 */
@Composable
private fun ApplyLanguage(settings: AppSettings) {
  val activity = LocalActivity.current ?: return
  val applied = remember { mutableStateOf(settings.locale) }
  LaunchedEffect(settings.locale) {
    // Following the system also has to drop the app locale the AppCompat build
    // stored on Android 13 and later, or the platform keeps applying it.
    val cleared = settings.locale == LocaleOption.SYSTEM && clearStoredAppLocale(activity)
    if (cleared || settings.locale != applied.value) {
      applied.value = settings.locale
      activity.recreate()
    }
  }
}
