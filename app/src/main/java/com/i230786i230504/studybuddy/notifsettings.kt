package com.i230786i230504.studybuddy

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity

class notifsettings : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifsettings)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notifSwitch = findViewById<Switch>(R.id.notificationSwitch)

        // Load saved state
        val prefs = getSharedPreferences("settings", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("notifEnabled", true)
        notifSwitch.isChecked = isEnabled

        // Apply saved state on launch
        notificationManager.setNotificationsEnabled(isEnabled)

        notifSwitch.setOnCheckedChangeListener { _, checked ->
            // Save state
            prefs.edit().putBoolean("notifEnabled", checked).apply()

            // Turn notifications on/off
            notificationManager.setNotificationsEnabled(checked)
        }
    }
}

// Extension function to toggle notifications
fun NotificationManager.setNotificationsEnabled(enabled: Boolean) {
    if (!enabled) {
        this.cancelAll() // Stops notifications immediately
    }
}
