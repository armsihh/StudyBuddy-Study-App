package com.i230786i230504.studybuddy

import android.os.Bundle
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class focusmodesessioncomplete : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodesessioncomplete)

        // get data from intent
        val sessionName = intent.getStringExtra("sessionName") ?: "focus session"
        val breakCount = intent.getIntExtra("breakCount", 0)
        val status = intent.getStringExtra("status") ?: "completed"
        val sessionDate = System.currentTimeMillis() / 1000  // seconds since epoch
        val timeFocused = intent.getLongExtra("timeFocused", 0L)

        // send session to server
        saveFocusSession(sessionName, status, breakCount, timeFocused, sessionDate)

        // find views
        val root = findViewById<RelativeLayout>(R.id.root_layout)
        val sessionTitle = findViewById<TextView>(R.id.sessionTitle)
        val sessionCompleted = findViewById<TextView>(R.id.sessionCompleted)
        val timeFocusedTxt = findViewById<TextView>(R.id.timeFocusedTxt)
        val timeFocusedView = findViewById<TextView>(R.id.timeFocused)
        val goodJob = findViewById<TextView>(R.id.goodJob)
        val dino = findViewById<ImageView>(R.id.dino)
        val tap = findViewById<TextView>(R.id.tapcontinue)

        // set text values
        sessionTitle.text = sessionName
        timeFocusedView.text = formatTime(timeFocused)

        // start all views fully transparent
        val views = listOf(sessionTitle, sessionCompleted, timeFocusedTxt, timeFocusedView, goodJob, dino, tap)
        views.forEach { it.alpha = 0f }

        val fadeDur = 600L
        sessionTitle.animate().alpha(1f).setDuration(fadeDur).start()
        sessionTitle.postDelayed({ sessionCompleted.animate().alpha(1f).setDuration(fadeDur).start() }, 500)
        sessionTitle.postDelayed({ timeFocusedTxt.animate().alpha(1f).setDuration(fadeDur).start() }, 1000)
        sessionTitle.postDelayed({ timeFocusedView.animate().alpha(1f).setDuration(fadeDur).start() }, 1500)
        sessionTitle.postDelayed({ goodJob.animate().alpha(1f).setDuration(fadeDur).start() }, 2000)
        sessionTitle.postDelayed({ dino.animate().alpha(1f).setDuration(fadeDur).start() }, 2500)
        sessionTitle.postDelayed({ tap.animate().alpha(1f).setDuration(fadeDur).start() }, 3000)

        // tap anywhere to go back
        root.setOnClickListener { finish() }
    }

    private fun formatTime(millis: Long): String {
        val hours = (millis / 1000) / 3600
        val minutes = ((millis / 1000) % 3600) / 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun saveFocusSession(
        sessionName: String,
        status: String,
        breakCount: Int,
        duration: Long,
        sessionDate: Long
    ) {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "save_focus_session.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {
                        Toast.makeText(this, "Session saved!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString(),
                    "session_name" to sessionName,
                    "status" to status,
                    "break_count" to breakCount.toString(),
                    "duration" to duration.toString(),
                    "session_date" to sessionDate.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
