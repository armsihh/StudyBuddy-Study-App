package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class studysessions : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_studysessions)

        var focusmodebtn = findViewById<RelativeLayout>(R.id.focusCard)
        var materialbtn = findViewById<RelativeLayout>(R.id.materialCard)

        focusmodebtn.setOnClickListener {
            startActivity(Intent(this, focusmode::class.java))
        }

        materialbtn.setOnClickListener {
            startActivity(Intent(this, subjects::class.java))
        }


    }
}