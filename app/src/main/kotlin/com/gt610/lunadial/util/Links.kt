package com.gt610.lunadial.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.gt610.lunadial.R

/** Where the app points for donations and for its own source. */
const val SPONSOR_URL = "https://gt610.dpdns.org/sponsor/"
const val SOURCE_CODE_URL = "https://github.com/GT-610/lunadial"

/** Hands the URL to whatever app the system has registered for it. */
fun openUrl(context: Context, url: String) {
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
  try {
    context.startActivity(intent)
  } catch (_: ActivityNotFoundException) {
    Toast.makeText(context, R.string.no_browser, Toast.LENGTH_SHORT).show()
  }
}