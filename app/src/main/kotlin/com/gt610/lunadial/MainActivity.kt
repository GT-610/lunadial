package com.gt610.lunadial

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.gt610.lunadial.data.SettingsStore
import com.gt610.lunadial.util.withAppLocale

class MainActivity : ComponentActivity() {
  override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(newBase.withAppLocale(SettingsStore.storedLocale(newBase)))
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    val settingsStore = (application as LunaDialApplication).settingsStore
    setContent {
      LunaDialApp(settingsStore = settingsStore)
    }
  }
}
