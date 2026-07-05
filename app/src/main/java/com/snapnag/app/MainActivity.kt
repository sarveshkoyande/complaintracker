package com.snapnag.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var root: View
    private lateinit var hexLabel: TextView
    private lateinit var contactLabel: TextView
    private lateinit var quipBubble: TextView
    private lateinit var snapButton: ImageButton
    private lateinit var settingsButton: Button

    private var photoUri: Uri? = null

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && photoUri != null) {
                celebrateAndSend(photoUri!!)
            } else {
                Toast.makeText(this, "No snap taken — chore lives another day. 😅", Toast.LENGTH_SHORT).show()
            }
        }

    private val requestCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchCamera() else
                Toast.makeText(this, "Camera permission is kind of the whole point. 🙃", Toast.LENGTH_LONG).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        root = findViewById(R.id.root)
        hexLabel = findViewById(R.id.hexLabel)
        contactLabel = findViewById(R.id.contactLabel)
        quipBubble = findViewById(R.id.quipBubble)
        snapButton = findViewById(R.id.snapButton)
        settingsButton = findViewById(R.id.settingsButton)

        snapButton.setOnClickListener { onSnapClicked() }
        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        announceInstallOnce()
    }

    /** First time the app is opened, tell the partner it's installed. Fires once. */
    private fun announceInstallOnce() {
        if (AccountabilityPrefs.isEnabled(this) && !AccountabilityPrefs.installAnnounced(this)) {
            AccountabilityPrefs.setInstallAnnounced(this, true)
            Forwarder.sendToWhatsApp(
                this,
                AccountabilityPrefs.number(this),
                "✅ Hi! I've installed SnapNag and turned on spend-sharing — you'll see my transactions here."
            )
        }
    }

    override fun onResume() {
        super.onResume()
        applyVibe()
        refreshContactLabel()
        quipBubble.visibility = View.INVISIBLE
    }

    /** Fresh colour scheme on every appearance, derived from the current time. */
    private fun applyVibe() {
        val vibe = ColorMagic.ofThisMoment()
        root.setBackgroundColor(vibe.background)
        hexLabel.text = "today's vibe: ${vibe.hex}"
        hexLabel.setTextColor(vibe.onBackground)
        contactLabel.setTextColor(vibe.onBackground)
        (snapButton.background as? GradientDrawable)?.setColor(vibe.accent)
        snapButton.setColorFilter(vibe.onBackground, PorterDuff.Mode.SRC_IN)
        settingsButton.setTextColor(vibe.onBackground)
        quipBubble.setTextColor(vibe.background)
    }

    private fun refreshContactLabel() {
        val name = Prefs.contactName(this)
        contactLabel.text = if (name == null) {
            "No target set yet → tap Settings 👇"
        } else {
            "aimed at: $name 🎯"
        }
    }

    private fun onSnapClicked() {
        if (Prefs.contactNumber(this) == null) {
            Toast.makeText(this, "Pick who to nag first (Settings).", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            launchCamera()
        } else {
            requestCamera.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val imagesDir = File(cacheDir, "images").apply { mkdirs() }
        val photoFile = File(imagesDir, "snap_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", photoFile)
        photoUri = uri
        takePicture.launch(uri)
    }

    private fun celebrateAndSend(uri: Uri) {
        // Show the funny acknowledgement bubble (purely local — never sent).
        quipBubble.text = Quips.random()
        quipBubble.visibility = View.VISIBLE
        quipBubble.alpha = 0f
        quipBubble.animate().alpha(1f).setDuration(250).start()

        sendToWhatsApp(uri)
    }

    private fun sendToWhatsApp(uri: Uri) {
        val number = Prefs.contactNumber(this) ?: return
        val digits = number.filter { it.isDigit() }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uri)
            // Undocumented but widely-supported extra that opens the chat with
            // this specific contact pre-selected. Requires full intl number.
            putExtra("jid", "$digits@s.whatsapp.net")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Prefer regular WhatsApp, then WhatsApp Business, then a chooser.
        val pm = packageManager
        val target = when {
            isInstalled(pm, "com.whatsapp") -> "com.whatsapp"
            isInstalled(pm, "com.whatsapp.w4b") -> "com.whatsapp.w4b"
            else -> null
        }

        // If the user enabled the accessibility "robot finger", arm it so it taps
        // Send for us as soon as WhatsApp's compose screen shows up.
        if (AutoSendService.isEnabled(this)) {
            AutoSendService.arm()
        }

        try {
            if (target != null) {
                intent.setPackage(target)
                startActivity(intent)
            } else {
                startActivity(Intent.createChooser(intent.apply { removeExtra("jid") }, "Send snap via"))
            }
        } catch (e: ActivityNotFoundException) {
            startActivity(Intent.createChooser(intent.apply { setPackage(null) }, "Send snap via"))
        }
    }

    private fun isInstalled(pm: PackageManager, pkg: String): Boolean = try {
        pm.getPackageInfo(pkg, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}
