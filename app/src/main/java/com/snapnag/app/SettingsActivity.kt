package com.snapnag.app

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var currentTarget: TextView
    private lateinit var autoSendStatus: TextView
    private lateinit var partnerNumber: EditText
    private lateinit var smsStatus: TextView
    private lateinit var adminStatus: TextView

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

    private val requestSms =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            refresh()
            if (!granted) Toast.makeText(
                this, "Without SMS access, spend alerts can't be forwarded.", Toast.LENGTH_LONG
            ).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        currentTarget = findViewById(R.id.currentTarget)
        autoSendStatus = findViewById(R.id.autoSendStatus)
        partnerNumber = findViewById(R.id.partnerNumber)
        smsStatus = findViewById(R.id.smsStatus)
        adminStatus = findViewById(R.id.adminStatus)

        findViewById<Button>(R.id.pickButton).setOnClickListener { onPickClicked() }
        findViewById<Button>(R.id.autoSendButton).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Find \"SnapNag Auto-Send\" and switch it on. ⚡", Toast.LENGTH_LONG).show()
        }
        findViewById<Button>(R.id.saveNumberButton).setOnClickListener { saveNumber() }
        findViewById<Button>(R.id.smsPermButton).setOnClickListener {
            requestSms.launch(Manifest.permission.RECEIVE_SMS)
        }
        findViewById<Button>(R.id.adminButton).setOnClickListener { enableDeviceAdmin() }

        partnerNumber.setText(AccountabilityPrefs.number(this))
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    // ---- Contact target (for photo snaps) ----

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

    // ---- Accountability ----

    private fun saveNumber() {
        val entered = partnerNumber.text.toString().trim()
        if (entered.filter { it.isDigit() }.length < 10) {
            Toast.makeText(this, "That doesn't look like a valid number.", Toast.LENGTH_SHORT).show()
            return
        }
        AccountabilityPrefs.setNumber(this, entered)
        Toast.makeText(this, "Partner number saved. ✅", Toast.LENGTH_SHORT).show()
        refresh()
    }

    private fun enableDeviceAdmin() {
        val cn = ComponentName(this, AdminReceiver::class.java)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        if (dpm.isAdminActive(cn)) {
            Toast.makeText(this, "Tamper alert already on. 🛡️", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, cn)
            .putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Lets SnapNag warn your partner if spend-sharing is turned off or the app is removed."
            )
        startActivity(intent)
    }

    // ---- Status ----

    private fun refresh() {
        val name = Prefs.contactName(this)
        val number = Prefs.contactNumber(this)
        currentTarget.text = if (name != null) {
            "Snaps go to:\n$name\n$number"
        } else {
            "No snap target selected yet."
        }

        autoSendStatus.text = if (AutoSendService.isEnabled(this)) {
            "⚡ One-tap auto-send: ON"
        } else {
            "One-tap auto-send: OFF\nTurn it on so WhatsApp's Send gets tapped for you."
        }

        val smsGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS) ==
            PackageManager.PERMISSION_GRANTED
        smsStatus.text = if (smsGranted) {
            "SMS forwarding: ON\n\"Sent Rs…\" texts go to ${AccountabilityPrefs.number(this)}."
        } else {
            "SMS forwarding: OFF — grant SMS access to enable."
        }

        val cn = ComponentName(this, AdminReceiver::class.java)
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        adminStatus.text = if (dpm.isAdminActive(cn)) {
            "🛡️ Tamper alert: ON\nPartner is warned if the app is removed."
        } else {
            "Tamper alert: OFF"
        }
    }
}
