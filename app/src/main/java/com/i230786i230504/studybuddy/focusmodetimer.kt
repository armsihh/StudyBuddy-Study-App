package com.i230786i230504.studybuddy

import android.media.MediaPlayer
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import android.widget.Toast
import androidx.activity.addCallback

class focusmodetimer : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftMillis: Long = 0
    private var isPaused = false

    private var breakCount = 0
    private var totalFocusTime: Long = 0

    var sessionName = "dummy name"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodetimer)

        onBackPressedDispatcher.addCallback(this) {
            Toast.makeText(
                this@focusmodetimer,
                "You can't go back from this page!",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Receive data
        val minutes = intent.getIntExtra("minutes", 10)
        val trackId = intent.getIntExtra("trackId", -1)
        sessionName = intent.getStringExtra("sessionName") ?: "Focus Session #1"

        // UI references
        val sessionTitle = findViewById<TextView>(R.id.sessionTitle)
        val timerView = findViewById<TextView>(R.id.timerView)
        val pauseBtn = findViewById<ImageButton>(R.id.pauseBtn)
        val playBtn = findViewById<ImageButton>(R.id.playBtn)
        val endsessionBtn = findViewById<ImageButton>(R.id.stopsessionbtn)
        val overlay = findViewById<View>(R.id.overlay)
        val yesBtn = overlay.findViewById<TextView>(R.id.yesBtn)
        val noBtn = overlay.findViewById<TextView>(R.id.noBtn)
        val musicplaybtn = findViewById<ImageButton>(R.id.soundonbtn)
        val musicstopbtn = findViewById<ImageButton>(R.id.soundoffbtn)

        musicstopbtn.setOnClickListener {
            mediaPlayer?.pause()
            musicplaybtn.visibility = View.VISIBLE
            musicstopbtn.visibility = View.GONE
        }

        musicplaybtn.setOnClickListener {
            mediaPlayer?.start()
            musicplaybtn.visibility = View.GONE
            musicstopbtn.visibility = View.VISIBLE
        }


        sessionTitle.text = sessionName

        timeLeftMillis = minutes * 60 * 1000L
        totalFocusTime = minutes * 60 * 1000L

        startTimer(timerView)

        // Pause/Resume buttons
        pauseBtn.setOnClickListener {
            breakCount++
            pauseTimer()
            pauseBtn.visibility = View.GONE
            playBtn.visibility = View.VISIBLE
        }

        playBtn.setOnClickListener {
            resumeTimer(timerView)
            pauseBtn.visibility = View.VISIBLE
            playBtn.visibility = View.GONE
        }

        // Stop session button
        endsessionBtn.setOnClickListener {
            pauseTimer() // Pause timer
            overlay.visibility = View.VISIBLE // Show overlay
        }

        // Overlay buttons
        yesBtn.setOnClickListener {
            countDownTimer?.cancel()
            endSession("incomplete", sessionName)
        }


        noBtn.setOnClickListener {
            overlay.visibility = View.GONE // Hide overlay
            resumeTimer(timerView) // Resume timer
        }

        // Play track if selected
        if (trackId in 0..3) {
            val trackResId = when (trackId) {
                0 -> R.raw.track1
                1 -> R.raw.track2
                2 -> R.raw.track3
                3 -> R.raw.track4
                else -> null
            }

            trackResId?.let {
                mediaPlayer = MediaPlayer.create(this, it)
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
            }
        }
    }

    private fun startTimer(timerView: TextView) {
        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(timeLeftMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                if (!isPaused) {
                    timeLeftMillis = millisUntilFinished
                    timerView.text = formatTime(timeLeftMillis)
                }
            }

            override fun onFinish() {
                if (!isFinishing) {
                    timerView.text = "00:00:00"
                    endSession("complete", sessionName)
                }
            }


        }.start()
    }

    private fun pauseTimer() {
        isPaused = true
        mediaPlayer?.pause()
    }

    private fun resumeTimer(timerView: TextView) {
        if (isPaused) {
            isPaused = false
            mediaPlayer?.start()
            startTimer(timerView)
        }
    }

    private fun formatTime(millis: Long): String {
        val hours = (millis / 1000) / 3600
        val minutes = ((millis / 1000) % 3600) / 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
        try { mediaPlayer?.release() } catch (_: Exception) {}
        mediaPlayer = null
    }

    private fun endSession(status: String, sessionName: String) {
        val intent = Intent(this, focusmodesessioncomplete::class.java)

        intent.putExtra("sessionName", sessionName)
        intent.putExtra("breakCount", breakCount)
        intent.putExtra("status", status)
        intent.putExtra("date", System.currentTimeMillis())

        val focused = totalFocusTime - timeLeftMillis
        intent.putExtra("timeFocused", focused)

        // safe release
        try { mediaPlayer?.stop() } catch (_: Exception) {}
        mediaPlayer?.release()
        mediaPlayer = null

        startActivity(intent)
        finish()
    }



}


