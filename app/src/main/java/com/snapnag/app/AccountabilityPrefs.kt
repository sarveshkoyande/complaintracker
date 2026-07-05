package com.snapnag.app

import android.content.Context

/**
 * Settings for the "spend accountability" feature: the partner's number that
 * transaction SMS get forwarded to, whether the feature is on, and one-time
 * flags for the install announcement.
 */
object AccountabilityPrefs {
    private const val FILE = "snapnag_accountability"
    private const val KEY_NUMBER = "partner_number"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_INSTALL_ANNOUNCED = "install_announced"

    /** Default partner number, editable in Settings. */
    const val DEFAULT_NUMBER = "9619885919"

    /** Only forward SMS whose body begins with this (case-insensitive). */
    const val TRIGGER_PREFIX = "Sent Rs"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun number(ctx: Context): String =
        prefs(ctx).getString(KEY_NUMBER, DEFAULT_NUMBER) ?: DEFAULT_NUMBER

    fun setNumber(ctx: Context, number: String) {
        prefs(ctx).edit().putString(KEY_NUMBER, number).apply()
    }

    fun isEnabled(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_ENABLED, true)

    fun setEnabled(ctx: Context, enabled: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun installAnnounced(ctx: Context): Boolean =
        prefs(ctx).getBoolean(KEY_INSTALL_ANNOUNCED, false)

    fun setInstallAnnounced(ctx: Context, done: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_INSTALL_ANNOUNCED, done).apply()
    }
}
