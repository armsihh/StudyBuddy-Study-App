package com.i230786i230504.studybuddy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager

class focusmodeduration : AppCompatActivity() {

    private lateinit var finishSessionReceiver: BroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodeduration)

        // NumberPicker setup
        val picker = findViewById<NumberPicker>(R.id.timePicker)

        val times = arrayOf("5 minutes", "10 minutes", "15 minutes", "25 minutes", "30 minutes", "45 minutes", "60 minutes")

        picker.minValue = 0
        picker.maxValue = times.size - 1
        picker.displayedValues = times
        picker.value = 1   // default = “10 min”
        picker.wrapSelectorWheel = true
        picker.descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS // avoid keyboard popup

        // Back button (optional)
        findViewById<View>(R.id.backbtn).setOnClickListener {
            finish()
        }

        // Next button — get selected time and pass to next activity
        findViewById<Button>(R.id.nextBtn).setOnClickListener {
            val selectedIndex = picker.value
            val selectedTimeText = times[selectedIndex] // e.g., "25 min"
            val minutes = selectedTimeText.split(" ")[0].toInt()

            val intent = Intent(this, focusmodemusic::class.java)
            intent.putExtra("minutes", minutes)
            startActivity(intent)
        }

        finishSessionReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                finish()  // finish this activity when broadcast is received
            }
        }

        LocalBroadcastManager.getInstance(this)
            .registerReceiver(finishSessionReceiver, IntentFilter("END_PREVIOUS_SESSION"))
    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(finishSessionReceiver)
    }
}
