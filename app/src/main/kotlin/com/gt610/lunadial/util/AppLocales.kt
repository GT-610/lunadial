package com.gt610.lunadial.util

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import com.gt610.lunadial.model.LocaleOption
import java.util.Locale

/** Locale that [LocaleOption] asks for, or null to follow the system. */
fun LocaleOption.toLocale(): Locale? = languageTag?.let { Locale.forLanguageTag(it) }

/** Wraps [this] so its resources use the stored app language. */
fun Context.withAppLocale(option: LocaleOption): Context {
  val locale = option.toLocale() ?: return this
  val configuration = Configuration(resources.configuration)
  configuration.setLocales(LocaleList(locale))
  configuration.setLayoutDirection(locale)
  return createConfigurationContext(configuration)
}

/**
 * Drops the app-specific locale that the AppCompat build stored through
 * `AppCompatDelegate`. Android 13 and later keep that value across app updates,
 * so choosing "follow the system" would otherwise keep the language that was
 * picked before the update.
 *
 * Returns true when a stored locale was actually cleared.
 */
fun clearStoredAppLocale(context: Context): Boolean {
  if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
  val manager = context.getSystemService(LocaleManager::class.java) ?: return false
  if (manager.applicationLocales.isEmpty) return false
  manager.applicationLocales = LocaleList.getEmptyLocaleList()
  return true
}
