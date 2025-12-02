package com.i230786i230504.studybuddy

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.NumberPicker
import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager

class focusmodemusic : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler()

    private lateinit var finishSessionReceiver: BroadcastReceiver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodemusic)

        // Receive session time from previous activity
        val sessionMinutes = intent.getIntExtra("minutes", 10)

        // NumberPicker setup
        val picker = findViewById<NumberPicker>(R.id.trackPicker)
        val tracks = arrayOf("Track 1", "Track 2", "Track 3", "Track 4")

        picker.minValue = 0
        picker.maxValue = tracks.size - 1
        picker.displayedValues = tracks
        picker.value = 0
        picker.wrapSelectorWheel = true
        picker.descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS

        // Checkbox setup
        val noMusicCheck = findViewById<CheckBox>(R.id.noMusicCheck)

        // Initial colors
        val defaultCheckboxColor = getColor(R.color.greyblue)
        val neonYellow = getColor(R.color.neonyellow)
        val grey = Color.parseColor("#808080") // NumberPicker disabled color

        // Listen to checkbox changes
        noMusicCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                noMusicCheck.setTextColor(neonYellow)
                setNumberPickerTextColor(picker, grey)
                picker.isEnabled = false
                stopPreview()
            } else {
                noMusicCheck.setTextColor(defaultCheckboxColor)
                setNumberPickerTextColor(picker, defaultCheckboxColor)
                picker.isEnabled = true
                playPreview(picker.value) // play preview of selected track
            }
        }

        // Play preview whenever a new track is selected (if checkbox not checked)
        picker.setOnValueChangedListener { _, _, newVal ->
            if (!noMusicCheck.isChecked) {
                playPreview(newVal)
            }
        }

        // Next button
        findViewById<Button>(R.id.nextBtn).setOnClickListener {
            stopPreview()
            val trackId = if (noMusicCheck.isChecked) -1 else picker.value
            val intent = Intent(this, focusmodenamesession::class.java)
            intent.putExtra("minutes", sessionMinutes)
            intent.putExtra("trackId", trackId)
            startActivity(intent)
        }

        // Back button
        findViewById<View>(R.id.backbtn).setOnClickListener {
            stopPreview()
            finish()
        }

        // Start preview for default track
        if (!noMusicCheck.isChecked) {
            playPreview(picker.value)
        }

        finishSessionReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                stopPreview()
                finish()
            }
        }
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(finishSessionReceiver, IntentFilter("END_PREVIOUS_SESSION"))

    }

    // Play 20-second snippet of selected track
    private fun playPreview(trackIndex: Int) {
        stopPreview() // stop any currently playing track

        val trackResId = when (trackIndex) {
            0 -> R.raw.track1
            1 -> R.raw.track2
            2 -> R.raw.track3
            3 -> R.raw.track4
            else -> return
        }

        mediaPlayer = MediaPlayer.create(this, trackResId)
        mediaPlayer?.start()

        // Stop after 20 seconds
        handler.postDelayed({
            stopPreview()
        }, 20_000)
    }

    private fun stopPreview() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        handler.removeCallbacksAndMessages(null)
    }

    // Helper function to set NumberPicker text color
    private fun setNumberPickerTextColor(numberPicker: NumberPicker, color: Int) {
        try {
            val count = numberPicker.childCount
            for (i in 0 until count) {
                val child = numberPicker.getChildAt(i)
                if (child is android.widget.EditText) {
                    child.setTextColor(color)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopPreview()
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(finishSessionReceiver)
    }
}
