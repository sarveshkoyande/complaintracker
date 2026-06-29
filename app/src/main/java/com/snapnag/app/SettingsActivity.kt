package com.snapnag.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class SettingsActivity : AppCompatActivity() {

    private lateinit var currentTarget: TextView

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
        findViewById<Button>(R.id.pickButton).setOnClickListener { onPickClicked() }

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
