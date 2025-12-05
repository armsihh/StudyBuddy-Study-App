package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class splashscreen : AppCompatActivity() {

    private val SPLASH_TIMEOUT: Long = 2000

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splashscreen)

        Handler(Looper.getMainLooper()).postDelayed({

            val sessionManager = SessionManager(this)
            val userId = sessionManager.getUserId()

            val intent = if (userId != null) {
                Intent(this@splashscreen, home::class.java)
            } else {
                Intent(this@splashscreen, login::class.java)
            }

            startActivity(intent)
            finish()

        }, SPLASH_TIMEOUT)
    }
}
