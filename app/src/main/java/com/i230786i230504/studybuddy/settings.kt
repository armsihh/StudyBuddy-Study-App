package com.i230786i230504.studybuddy

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class settings : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val del = findViewById<TextView>(R.id.del)

        del.setOnClickListener{
            startActivity(Intent(this, delacc1::class.java))
        }


val notif = findViewById<TextView>(R.id.notif)

        notif.setOnClickListener{
            startActivity(Intent(this, notifsettings::class.java))
        }

    }
}