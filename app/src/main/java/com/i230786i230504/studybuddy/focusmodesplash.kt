package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class focusmodesplash : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodesplash)

        val welcome = findViewById<View>(R.id.welcometxt)
        val focus = findViewById<View>(R.id.focusmodetext)
        val desc = findViewById<View>(R.id.focusmodedesc)
        val tap = findViewById<View>(R.id.tapcontinue)

        // Start all views fully transparent
        welcome.alpha = 0f
        focus.alpha = 0f
        desc.alpha = 0f
        tap.alpha = 0f

        // Fade-in durations
        val fadeDur = 600L

        // 1. Welcome
        welcome.animate()
            .alpha(1f)
            .setDuration(fadeDur)
            .start()

        // 2. Focus Mode text
        welcome.postDelayed({
            focus.animate()
                .alpha(1f)
                .setDuration(fadeDur)
                .start()
        }, 800)

        // 3. Description
        welcome.postDelayed({
            desc.animate()
                .alpha(1f)
                .setDuration(fadeDur)
                .start()
        }, 1600)

        // 4. Tap to continue
        welcome.postDelayed({
            tap.animate()
                .alpha(1f)
                .setDuration(fadeDur)
                .start()
        }, 2400)

        // Tap anywhere
        findViewById<View>(R.id.root_layout).setOnClickListener {
            val i = Intent(this, focusmodeduration::class.java)
            startActivity(i)
            finish()
        }
    }
}
