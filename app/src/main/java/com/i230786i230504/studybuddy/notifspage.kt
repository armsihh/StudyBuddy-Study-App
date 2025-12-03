package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class notifspage : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifspage)

        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            val intent = Intent(this, taskspage::class.java)
            startActivity(intent)
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            val intent = Intent(this, studysessions::class.java)
            startActivity(intent)
        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)

        calendarScreen.setOnClickListener {
            val intent = Intent(this, calender::class.java)
            startActivity(intent)
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            //already on notifs
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

    }
}