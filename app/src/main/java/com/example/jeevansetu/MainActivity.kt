package com.example.jeevansetu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.telephony.SmsManager
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var tts: TextToSpeech

    private val requestPermissions =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { map ->
            val allGranted = map.values.all { it }
            if (allGranted) startService(Intent(this, ShakeDetectionService::class.java))
            else Toast.makeText(this, "Please grant permissions", Toast.LENGTH_LONG).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts.language = Locale.getDefault() }

        findViewById<Button>(R.id.callButton).setOnClickListener { callEmergency() }
        findViewById<Button>(R.id.smsButton).setOnClickListener { sendSOS() }
        findViewById<Button>(R.id.guideButton).setOnClickListener { speakGuidance() }
        findViewById<Button>(R.id.profileButton).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        // request permissions
        requestPermissions.launch(arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.SEND_SMS,
            Manifest.permission.CALL_PHONE
        ))

        // If permissions were already granted, start service anyway
        startService(Intent(this, ShakeDetectionService::class.java))
    }

    private fun callEmergency() {
        val number = "+911234567890" // replace with default or use saved profile
        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$number"))
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            startActivity(intent)
        } else Toast.makeText(this, "Call permission not granted", Toast.LENGTH_SHORT).show()
    }

    private fun sendSOS() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                val link = if (loc != null) "https://maps.google.com/?q=${loc.latitude},${loc.longitude}" else "Location unavailable"
                val phone = ProfileActivity.getEmergencyContact(this) ?: "+911234567890"
                SmsManager.getDefault().sendTextMessage(phone, null, "SOS! My location: $link", null, null)
                Toast.makeText(this, "SOS sent", Toast.LENGTH_SHORT).show()
            }.addOnFailureListener { Toast.makeText(this, "Location error", Toast.LENGTH_SHORT).show() }
        } else Toast.makeText(this, "Location permission not granted", Toast.LENGTH_SHORT).show()
    }

    private fun speakGuidance() {
        val msg = "Check surroundings for danger. Call emergency services."
        tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "guidance")
    }

    override fun onDestroy() {
        if (::tts.isInitialized) { tts.shutdown() }
        super.onDestroy()
    }
}
