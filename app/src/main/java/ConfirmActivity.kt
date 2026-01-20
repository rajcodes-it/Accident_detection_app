package com.example.jeevansetu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class ConfirmActivity : AppCompatActivity() {

    private var cancelled = false
    private lateinit var timerText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm)

        timerText = findViewById(R.id.timerText)
        val cancelButton = findViewById<Button>(R.id.cancelButton)

        cancelButton.setOnClickListener {
            cancelled = true
            finish()
        }

        object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timerText.text = "Calling in ${millisUntilFinished/1000}..."
            }
            override fun onFinish() {
                if (!cancelled) { performSOS() }
                finish()
            }
        }.start()
    }

    private fun performSOS() {
        val phone = ProfileActivity.getEmergencyContact(this) ?: "+917021130027"
        // call
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$phone")))
        } else {
            Toast.makeText(this, "Call permission missing", Toast.LENGTH_SHORT).show()
        }
        // sms (optional — you might also want to include location)
        // SmsManager.getDefault().sendTextMessage(phone, null, "SOS - Need help", null, null)
    }
}
