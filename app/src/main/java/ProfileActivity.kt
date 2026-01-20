package com.example.jeevansetu

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    companion object {
        fun getEmergencyContact(ctx: Context): String? {
            val p = ctx.getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
            return p.getString("contact", null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        val name = findViewById<EditText>(R.id.nameInput)
        val contact = findViewById<EditText>(R.id.contactInput)
        val save = findViewById<Button>(R.id.saveButton)
        val prefs = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        name.setText(prefs.getString("name",""))
        contact.setText(prefs.getString("contact",""))

        save.setOnClickListener {
            if (name.text.isBlank() || contact.text.isBlank()) {
                Toast.makeText(this,"Enter name & contact",Toast.LENGTH_SHORT).show(); return@setOnClickListener
            }
            prefs.edit().putString("name", name.text.toString()).putString("contact", contact.text.toString()).apply()
            Toast.makeText(this,"Saved",Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
