package com.i230786i230504.studybuddy

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import kotlin.math.floor

class analytics : AppCompatActivity() {

    private val TAG = "ANALYTICS_FETCH"

    private lateinit var tvCompleted: TextView
    private lateinit var tvMissed: TextView
    private lateinit var tvSubjects: TextView
    private lateinit var tvFocusSessions: TextView
    private lateinit var tvMaterials: TextView
    private lateinit var tvFocusTime: TextView
    private lateinit var pieChart: ImageView
    private lateinit var back: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        // ---- INIT UI ----
        back = findViewById(R.id.backbtn)
        back.setOnClickListener { finish() }

        tvCompleted = findViewById(R.id.taskcompletedcount)
        tvMissed = findViewById(R.id.tasksmissedcount)
        tvSubjects = findViewById(R.id.tvSubjectsCount)
        tvFocusSessions = findViewById(R.id.tvFocusSessionCount)
        tvMaterials = findViewById(R.id.tvMaterialCount)
        tvFocusTime = findViewById(R.id.tvFocusTimeCount)
        pieChart = findViewById(R.id.pieChart)

        // ---- FETCH USER ID ----
        val sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId()?.toInt()
        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // ---- LOAD ANALYTICS ----
        loadAnalytics(userId)
    }

    // =====================================================================
    //                        LOAD ANALYTICS FUNCTION
    // =====================================================================
    private fun loadAnalytics(userId: Int) {

        val url = BaseURL.BASE_URL + "get_analytics.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d(TAG, "Analytics Response: $response")
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") != "success") {
                        Toast.makeText(this, obj.optString("message", "Failed to fetch analytics"), Toast.LENGTH_SHORT).show()

                    }

                    val data = obj.getJSONObject("analytics")
                    val analytics = AnalyticsData(
                        totalSessions = data.getInt("total_focus_sessions"),
                        tasksCompleted = data.getInt("tasks_completed"),
                        tasksMissed = data.getInt("tasks_missed"),
                        totalSubjects = data.getInt("total_subjects_added"),
                        totalMaterials = data.getInt("total_material_added"),
                        totalFocusTime = data.getInt("total_focus_time") // seconds
                    )

                    updateUI(analytics)

                } catch (e: Exception) {
                    Log.e(TAG, "JSON Parse Error: ${e.message}")
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e(TAG, "Volley Error: ${error.message}")
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("user_id" to userId.toString())
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    // =====================================================================
    //                    UPDATE UI WITH ANALYTICS
    // =====================================================================
    private fun updateUI(analytics: AnalyticsData) {
        tvCompleted.text = analytics.tasksCompleted.toString()
        tvMissed.text = analytics.tasksMissed.toString()
        tvSubjects.text = analytics.totalSubjects.toString()
        tvFocusSessions.text = analytics.totalSessions.toString()
        tvMaterials.text = analytics.totalMaterials.toString()
        tvFocusTime.text = convertToTimeFormat(analytics.totalFocusTime)
    }

    // Convert milliseconds to HH:MM:SS
    private fun convertToTimeFormat(totalMillis: Int): String {
        val totalSeconds = totalMillis / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }



}