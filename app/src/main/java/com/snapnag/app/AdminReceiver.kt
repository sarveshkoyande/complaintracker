package com.snapnag.app

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

/**
 * Device Admin receiver used purely as a tamper alert. To uninstall the app the
 * user must first turn off Device Admin, which triggers onDisableRequested — at
 * that point we notify the accountability partner that it's being removed.
 */
class AdminReceiver : DeviceAdminReceiver() {

    override fun onDisableRequested(context: Context, intent: Intent): CharSequence {
        val partner = AccountabilityPrefs.number(context)
        Forwarder.sendToWhatsApp(
            context,
            partner,
            "⚠️ Heads up: SnapNag spend-sharing is being turned off / removed on this phone."
        )
        return "Turning this off stops sharing your spending — your accountability partner will be notified."
    }
}
