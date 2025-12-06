package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class delacc1 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delacc1)

        var delete = findViewById<TextView>(R.id.deleteAccountLink)

        delete.setOnClickListener{
            startActivity(Intent(this, delacc2::class.java))
        }

    }
}