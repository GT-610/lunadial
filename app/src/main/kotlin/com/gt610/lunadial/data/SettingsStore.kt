package com.gt610.lunadial.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.gt610.lunadial.model.AppSettings
import com.gt610.lunadial.model.LocaleOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Single source of truth for [AppSettings]. Preferences are read once at
 * construction, which keeps the clock screen free of async loading states, and
 * written shortly after the user stops changing them.
 */
class SettingsStore(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(read())
  val settings: StateFlow<AppSettings> = _settings.asStateFlow()

  // One writer thread, so the last settings snapshot is the last one on disk.
  private val writer = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))
  private var pendingWrite: Job? = null

  // Serialises reading the settings with committing them, so a deferred write
  // can never put back a value that was replaced while the job was waiting.
  private val writeLock = Any()

  /** Applies [transform] and persists the result if anything changed. */
  fun update(transform: (AppSettings) -> AppSettings) {
    val previous = _settings.value
    val next = transform(previous)
    if (next == previous) return
    _settings.value = next
    if (next.locale != previous.locale) {
      // The recreation that applies a new language reads the preference in
      // attachBaseContext, so this change cannot wait for the debounce.
      pendingWrite?.cancel()
      writeCurrent()
    } else {
      persist()
    }
  }

  /**
   * Writes the current settings once updates stop for a moment. Sliders and the
   * brightness gesture call [update] on every pointer event; persisting each of
   * those rewrites the whole preferences file dozens of times per second, while
   * only the last value of the gesture matters. In-memory state is already
   * current, so the UI never waits for the disk.
   */
  private fun persist() {
    pendingWrite?.cancel()
    pendingWrite = writer.launch {
      delay(WRITE_DELAY_MILLIS)
      writeCurrent()
    }
  }

  private fun read(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
      themeColor = prefs.getInt(KEY_THEME_COLOR, defaults.themeColor),
      useDynamicColor = prefs.getBoolean(KEY_USE_DYNAMIC_COLOR, defaults.useDynamicColor),
      themeMode = enum(prefs.getString(KEY_THEME_MODE, null), defaults.themeMode),
      keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, defaults.keepScreenOn),
      clockDisplayMode = enum(
        prefs.getString(KEY_CLOCK_DISPLAY_MODE, null),
        defaults.clockDisplayMode,
      ),
      calendarPosition = enum(prefs.getString(KEY_CALENDAR_POSITION, null), defaults.calendarPosition),
      locale = enum(prefs.getString(KEY_LOCALE, null), defaults.locale),
      timeFormat = enum(prefs.getString(KEY_TIME_FORMAT, null), defaults.timeFormat),
      showSeconds = prefs.getBoolean(KEY_SHOW_SECONDS, defaults.showSeconds),
      leadingZero = prefs.getBoolean(KEY_LEADING_ZERO, defaults.leadingZero),
      nightMode = enum(prefs.getString(KEY_NIGHT_MODE, null), defaults.nightMode),
      nightStartMinutes = prefs.getInt(KEY_NIGHT_START, defaults.nightStartMinutes),
      nightEndMinutes = prefs.getInt(KEY_NIGHT_END, defaults.nightEndMinutes),
      burnInProtection = prefs.getBoolean(KEY_BURN_IN, defaults.burnInProtection),
      brightnessMode = enum(prefs.getString(KEY_BRIGHTNESS_MODE, null), defaults.brightnessMode),
      screenBrightness = prefs.getFloat(KEY_SCREEN_BRIGHTNESS, defaults.screenBrightness),
      nightAutoDim = prefs.getBoolean(KEY_NIGHT_AUTO_DIM, defaults.nightAutoDim),
      nightBrightness = prefs.getFloat(KEY_NIGHT_BRIGHTNESS, defaults.nightBrightness),
      brightnessGesture = prefs.getBoolean(
        KEY_BRIGHTNESS_GESTURE,
        defaults.brightnessGesture,
      ),
    )
  }

  private fun writeCurrent() {
    synchronized(writeLock) {
      val settings = _settings.value
      prefs.edit {
        putInt(KEY_THEME_COLOR, settings.themeColor)
        putBoolean(KEY_USE_DYNAMIC_COLOR, settings.useDynamicColor)
        putString(KEY_THEME_MODE, settings.themeMode.name)
        putBoolean(KEY_KEEP_SCREEN_ON, settings.keepScreenOn)
        putString(KEY_CLOCK_DISPLAY_MODE, settings.clockDisplayMode.name)
        putString(KEY_CALENDAR_POSITION, settings.calendarPosition.name)
        putString(KEY_LOCALE, settings.locale.name)
        putString(KEY_TIME_FORMAT, settings.timeFormat.name)
        putBoolean(KEY_SHOW_SECONDS, settings.showSeconds)
        putBoolean(KEY_LEADING_ZERO, settings.leadingZero)
        putString(KEY_NIGHT_MODE, settings.nightMode.name)
        putInt(KEY_NIGHT_START, settings.nightStartMinutes)
        putInt(KEY_NIGHT_END, settings.nightEndMinutes)
        putBoolean(KEY_BURN_IN, settings.burnInProtection)
        putString(KEY_BRIGHTNESS_MODE, settings.brightnessMode.name)
        putFloat(KEY_SCREEN_BRIGHTNESS, settings.screenBrightness)
        putBoolean(KEY_NIGHT_AUTO_DIM, settings.nightAutoDim)
        putFloat(KEY_NIGHT_BRIGHTNESS, settings.nightBrightness)
        putBoolean(KEY_BRIGHTNESS_GESTURE, settings.brightnessGesture)
      }
    }
  }

  private inline fun <reified T : Enum<T>> enum(value: String?, fallback: T): T =
    entryOrNull<T>(value) ?: fallback

  private inline fun <reified T : Enum<T>> entryOrNull(value: String?): T? =
    value?.let { name -> enumValues<T>().firstOrNull { it.name == name } }

  companion object {
    /** The language preference, readable before an Activity has a store. */
    fun storedLocale(context: Context): LocaleOption {
      val name = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
        .getString(KEY_LOCALE, null)
      return LocaleOption.entries.firstOrNull { it.name == name } ?: LocaleOption.SYSTEM
    }

    private const val FILE_NAME = "lunadial_settings"
    private const val WRITE_DELAY_MILLIS = 250L
    private const val KEY_THEME_COLOR = "themeColor"
    private const val KEY_USE_DYNAMIC_COLOR = "useDynamicColor"
    private const val KEY_THEME_MODE = "themeMode"
    private const val KEY_KEEP_SCREEN_ON = "keepScreenOn"
    private const val KEY_CLOCK_DISPLAY_MODE = "clockDisplayMode"
    private const val KEY_CALENDAR_POSITION = "calendarPosition"
    private const val KEY_LOCALE = "locale"
    private const val KEY_TIME_FORMAT = "timeFormat"
    private const val KEY_SHOW_SECONDS = "showSeconds"
    private const val KEY_LEADING_ZERO = "leadingZero"
    private const val KEY_NIGHT_MODE = "nightMode"
    private const val KEY_NIGHT_START = "nightStartMinutes"
    private const val KEY_NIGHT_END = "nightEndMinutes"
    private const val KEY_BURN_IN = "burnInProtection"
    private const val KEY_BRIGHTNESS_MODE = "brightnessMode"
    private const val KEY_SCREEN_BRIGHTNESS = "screenBrightness"
    private const val KEY_NIGHT_AUTO_DIM = "nightAutoDim"
    private const val KEY_NIGHT_BRIGHTNESS = "nightBrightness"
    private const val KEY_BRIGHTNESS_GESTURE = "brightnessGesture"
  }
}


/**
 * True when [minutesOfDay] falls inside the half-open window
 * [startMinutes, endMinutes). A window whose ends coincide covers the whole day,
 * and a window that runs past midnight wraps around, exactly like the Flutter
 * implementation.
 */
fun isWithinNightWindow(minutesOfDay: Int, startMinutes: Int, endMinutes: Int): Boolean {
  if (startMinutes == endMinutes) return true
  return if (startMinutes < endMinutes) {
    minutesOfDay >= startMinutes && minutesOfDay < endMinutes
  } else {
    minutesOfDay >= startMinutes || minutesOfDay < endMinutes
  }
}
