package com.snapnag.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

/**
 * Listens for incoming SMS. If a message starts with the accountability trigger
 * ("Sent Rs…", i.e. a bank/UPI spend alert), it forwards the text to the
 * partner's WhatsApp. Only runs when the feature is enabled in Settings.
 */
class SmsForwardReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        if (!AccountabilityPrefs.isEnabled(context)) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        // Multi-part SMS arrive as several PDUs; stitch the body back together.
        val body = messages.joinToString("") { it.messageBody ?: "" }

        if (body.trimStart().startsWith(AccountabilityPrefs.TRIGGER_PREFIX, ignoreCase = true)) {
            val partner = AccountabilityPrefs.number(context)
            Forwarder.sendToWhatsApp(context, partner, "💸 Spend alert:\n$body")
        }
    }
}
