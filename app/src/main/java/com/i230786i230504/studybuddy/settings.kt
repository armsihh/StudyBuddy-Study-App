package com.i230786i230504.studybuddy

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class settings : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val notif = findViewById<RelativeLayout>(R.id.notifsBtn)
        val acct = findViewById<RelativeLayout>(R.id.acctSettingsBtn)
        val securitybtn = findViewById<RelativeLayout>(R.id.securityBtn)
        val del = findViewById<RelativeLayout>(R.id.deleteacctBtn)


        val back = findViewById<ImageView>(R.id.backbtn)
        back.setOnClickListener {
            finish()
        }

        notif.setOnClickListener {
            startActivity(Intent(this, notifsettings::class.java))
        }
        acct.setOnClickListener {
            startActivity(Intent(this, accountsettings::class.java))
        }
        securitybtn.setOnClickListener {
            startActivity(Intent(this, security::class.java))
        }
        del.setOnClickListener {
            startActivity(Intent(this, delacc1::class.java))
        }





    }
}