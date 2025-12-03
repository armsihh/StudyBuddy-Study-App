package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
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

        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            val intent = Intent(this, taskspage::class.java)
            startActivity(intent)
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            //already on studysessions
        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)

        calendarScreen.setOnClickListener {
            val intent = Intent(this, calender::class.java)
            startActivity(intent)
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            val intent = Intent(this, notifspage::class.java)
            startActivity(intent)
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }


    }
}