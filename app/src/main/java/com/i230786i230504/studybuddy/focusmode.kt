package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class focusmode : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmode)

        var backbtn = findViewById<ImageButton>(R.id.backbtn)
        backbtn.setOnClickListener {
            finish()
        }

        var sessionhistorybtn = findViewById<Button>(R.id.sessionhistorybtn)
        sessionhistorybtn.setOnClickListener {
            startActivity(Intent(this, focusmodesessionhistory::class.java))
            finish()
        }

        var newsessionbtn = findViewById<Button>(R.id.newsessionbtn)
        newsessionbtn.setOnClickListener {
            startActivity(Intent(this, focusmodesplash::class.java))
        }

    }
}