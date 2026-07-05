package com.snapnag.app

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast

/**
 * Sends a plain-text message to a WhatsApp number, arming the accessibility
 * auto-send so it goes out on its own. Used for forwarding transaction SMS and
 * for the install / tamper announcements.
 *
 * Note: launching WhatsApp works reliably while the screen is on. When the phone
 * is locked/idle, Android blocks background activity starts, so delivery may be
 * deferred until the screen is next on.
 */
object Forwarder {

    fun sendToWhatsApp(ctx: Context, number: String, text: String) {
        val digits = normalize(number)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra("jid", "$digits@s.whatsapp.net")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        val pkg = when {
            isInstalled(ctx, "com.whatsapp") -> "com.whatsapp"
            isInstalled(ctx, "com.whatsapp.w4b") -> "com.whatsapp.w4b"
            else -> null
        }
        if (pkg != null) intent.setPackage(pkg)

        if (AutoSendService.isEnabled(ctx)) AutoSendService.arm()

        try {
            ctx.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(ctx, "Couldn't reach WhatsApp to forward. 😕", Toast.LENGTH_SHORT).show()
        }
    }

    /** Digits only; prepend India country code for bare 10-digit numbers. */
    private fun normalize(number: String): String {
        val digits = number.filter { it.isDigit() }
        return if (digits.length == 10) "91$digits" else digits
    }

    private fun isInstalled(ctx: Context, pkg: String): Boolean = try {
        ctx.packageManager.getPackageInfo(pkg, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
