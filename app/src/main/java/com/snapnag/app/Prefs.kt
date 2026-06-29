package com.snapnag.app

import android.content.Context

/** Tiny wrapper around SharedPreferences for the chosen "nag target". */
object Prefs {
    private const val FILE = "snapnag_prefs"
    private const val KEY_NAME = "contact_name"
    private const val KEY_NUMBER = "contact_number"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun saveContact(ctx: Context, name: String, number: String) {
        prefs(ctx).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_NUMBER, number)
            .apply()
    }

    fun contactName(ctx: Context): String? = prefs(ctx).getString(KEY_NAME, null)

    fun contactNumber(ctx: Context): String? = prefs(ctx).getString(KEY_NUMBER, null)
}
