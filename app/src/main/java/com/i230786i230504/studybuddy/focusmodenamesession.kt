package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager

class focusmodenamesession : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodenamesession)

        // 1️⃣ Receive minutes and trackId from previous activity
        val sessionMinutes = intent.getIntExtra("minutes", 10)  // default 10
        val trackId = intent.getIntExtra("trackId", -1)         // default -1 for no music

        // 2️⃣ Get references to views
        val backBtn = findViewById<ImageButton>(R.id.backbtn)
        val sessionNameInput = findViewById<EditText>(R.id.sessionName)
        val beginBtn = findViewById<Button>(R.id.beginBtn)

        // 3️⃣ Back button functionality
        backBtn.setOnClickListener {
            finish()
        }

        // 4️⃣ Begin session button
        beginBtn.setOnClickListener {
            val sessionName = sessionNameInput.text.toString().ifBlank { "Focus Session #1" }

            // 〽️ Send broadcast to finish duration & music activities
            LocalBroadcastManager.getInstance(this)
                .sendBroadcast(Intent("END_PREVIOUS_SESSION"))

            // start timer activity
            val intent = Intent(this, focusmodetimer::class.java)
            intent.putExtra("minutes", sessionMinutes)
            intent.putExtra("trackId", trackId)
            intent.putExtra("sessionName", sessionName)

            startActivity(intent)
            finish() // finish this activity too
        }


    }
}
