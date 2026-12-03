package com.gt610.lunadial.util

import android.content.Context
import android.content.res.Configuration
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
