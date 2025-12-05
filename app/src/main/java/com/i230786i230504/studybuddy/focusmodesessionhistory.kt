package com.i230786i230504.studybuddy

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class focusmodesessionhistory : AppCompatActivity() {

    private lateinit var adapter: FocusSessionHistoryAdapter
    private val sessionList = mutableListOf<focussession>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_focusmodesessionhistory)

        val back = findViewById<ImageButton>(R.id.backbtn)
        val clear= findViewById<LinearLayout>(R.id.clearBtn)

        back.setOnClickListener {
            finish()
        }

        clear.setOnClickListener {
            clearSessions()
        }

        val rv = findViewById<RecyclerView>(R.id.rv)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = FocusSessionHistoryAdapter(sessionList)
        rv.adapter = adapter

        loadSessions()
    }

    private fun loadSessions() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "get_focus_sessions.php?user_id=$userId"

        val req = StringRequest(
            Request.Method.GET, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {

                        val arr = json.getJSONArray("sessions")
                        sessionList.clear()

                        for (i in 0 until arr.length()) {
                            val o = arr.getJSONObject(i)

                            val session = focussession(
                                id = o.getInt("id"),
                                sessionName = o.getString("session_name"),
                                status = o.getString("status"),
                                breakCount = o.getInt("break_count"),
                                duration = o.getLong("duration"),
                                sessionDate = o.getLong("session_date")
                            )

                            sessionList.add(session)
                        }

                        adapter.notifyDataSetChanged()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Parse error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { err ->
                Toast.makeText(this, "Network error: ${err.message}", Toast.LENGTH_LONG).show()
            }
        )

        Volley.newRequestQueue(this).add(req)
    }

    private fun clearSessions() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        Log.d("USERIFFROMSESSION", "userId: $userId")

        val url = BaseURL.BASE_URL + "clear_focus_sessions.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {
                        Toast.makeText(this, "All sessions cleared!", Toast.LENGTH_SHORT).show()

                        sessionList.clear()
                        adapter.notifyDataSetChanged()
                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Parse error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(req)
    }

}
