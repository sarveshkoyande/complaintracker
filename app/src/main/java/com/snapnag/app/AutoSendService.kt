package com.snapnag.app

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * The "robot finger". After SnapNag hands a photo to WhatsApp it briefly "arms"
 * this service; when WhatsApp's compose screen appears, the service finds the
 * Send button and taps it for the user — turning the flow into a single tap
 * (the shutter). It only ever acts inside WhatsApp, and only within a short
 * window right after a snap, so it never touches anything else.
 */
class AutoSendService : AccessibilityService() {

    companion object {
        @Volatile private var armedUntil: Long = 0L
        private const val WINDOW_MS = 12_000L
        private val WHATSAPP_PKGS = setOf("com.whatsapp", "com.whatsapp.w4b")

        /** Called by the app immediately before launching the WhatsApp share intent. */
        fun arm() {
            armedUntil = SystemClock.elapsedRealtime() + WINDOW_MS
        }

        private fun disarm() {
            armedUntil = 0L
        }

        private fun isArmed() = SystemClock.elapsedRealtime() < armedUntil

        /** Whether the user has switched our accessibility service on in system settings. */
        fun isEnabled(ctx: Context): Boolean {
            val expected = "${ctx.packageName}/${AutoSendService::class.java.name}"
            val enabled = Settings.Secure.getString(
                ctx.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isArmed()) return
        val pkg = event?.packageName?.toString() ?: return
        if (pkg !in WHATSAPP_PKGS) return

        val root = rootInActiveWindow ?: return
        val sendButton = findSendButton(root, pkg)
        if (sendButton != null && clickNode(sendButton)) {
            disarm()
        }
    }

    private fun findSendButton(root: AccessibilityNodeInfo, pkg: String): AccessibilityNodeInfo? {
        // Preferred: WhatsApp's well-known view id for the send FAB.
        for (id in listOf("$pkg:id/send", "$pkg:id/send_btn")) {
            val byId = root.findAccessibilityNodeInfosByViewId(id)
            if (!byId.isNullOrEmpty()) return byId[0]
        }
        // Fallback: a node described as "Send" (covers UI/version differences).
        return findByDescription(root, "Send")
    }

    private fun findByDescription(node: AccessibilityNodeInfo, desc: String): AccessibilityNodeInfo? {
        node.contentDescription?.toString()?.let {
            if (it.equals(desc, ignoreCase = true)) return node
        }
        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            findByDescription(child, desc)?.let { return it }
        }
        return null
    }

    private fun clickNode(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
        }
        return false
    }

    override fun onInterrupt() {
        // Nothing to clean up.
    }
}
