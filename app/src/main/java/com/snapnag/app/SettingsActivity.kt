package com.snapnag.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var currentTarget: TextView
    private lateinit var autoSendStatus: TextView

    private val pickContact =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uri = result.data?.data
            if (result.resultCode == RESULT_OK && uri != null) {
                readContact(uri)
            }
        }

    private val requestContacts =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) openContactPicker() else
                Toast.makeText(this, "Need contacts access to pick your victim. 😇", Toast.LENGTH_LONG).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        currentTarget = findViewById(R.id.currentTarget)
        autoSendStatus = findViewById(R.id.autoSendStatus)
        findViewById<Button>(R.id.pickButton).setOnClickListener { onPickClicked() }
        findViewById<Button>(R.id.autoSendButton).setOnClickListener {
            // Opens system Accessibility settings where the user flips on SnapNag Auto-Send.
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Find \"SnapNag Auto-Send\" and switch it on. ⚡", Toast.LENGTH_LONG).show()
        }

        refresh()
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val name = Prefs.contactName(this)
        val number = Prefs.contactNumber(this)
        currentTarget.text = if (name != null) {
            "Currently nagging:\n$name\n$number"
        } else {
            "No one selected yet."
        }
        autoSendStatus.text = if (AutoSendService.isEnabled(this)) {
            "⚡ One-tap auto-send: ON\nSnaps send themselves — no extra tap."
        } else {
            "One-tap auto-send: OFF\nTurn it on so WhatsApp's Send gets tapped for you."
        }
    }

    private fun onPickClicked() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            openContactPicker()
        } else {
            requestContacts.launch(Manifest.permission.READ_CONTACTS)
        }
    }

    private fun openContactPicker() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = ContactsContract.CommonDataKinds.Phone.CONTENT_TYPE
        }
        pickContact.launch(intent)
    }

    private fun readContact(uri: Uri) {
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val name = cursor.getString(0) ?: "Someone"
                val number = cursor.getString(1) ?: ""
                Prefs.saveContact(this, name, number)
                refresh()
                Toast.makeText(this, "Locked on: $name 🎯", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
