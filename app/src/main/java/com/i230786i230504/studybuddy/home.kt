package com.i230786i230504.studybuddy

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.android.volley.toolbox.JsonArrayRequest
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class home : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HomeTasksAdapter
    private lateinit var sessionManager: SessionManager
    private lateinit var greetingText: TextView

    private val incompleteTasks = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId() ?: return

        greetingText = findViewById(R.id.greetingText)
        fetchUserName(userId)

        // Setup Bottom Navigation
        findViewById<ImageView>(R.id.tasksBtn).setOnClickListener {
            startActivity(Intent(this, taskspage::class.java))
        }
        findViewById<ImageView>(R.id.studysessionBtn).setOnClickListener {
            startActivity(Intent(this, studysessions::class.java))
        }
        findViewById<ImageView>(R.id.calendarBtn).setOnClickListener {
            startActivity(Intent(this, calender::class.java))
        }
        findViewById<ImageView>(R.id.notifsBtn).setOnClickListener {
            startActivity(Intent(this, notifspage::class.java))
        }
        findViewById<ImageView>(R.id.homeBtn).setOnClickListener {
            // Already here
        }

        // Logout Popup
        val logoutPopup = findViewById<LinearLayout>(R.id.logoutpopup)
        findViewById<RelativeLayout>(R.id.logoutBtn).setOnClickListener {

            val dialog = Dialog(this)
            dialog.setContentView(R.layout.logout_popup)
            dialog.setCancelable(false) // Prevent click outside to close

            // Transparent background so round corners show properly
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            val yesBtn = dialog.findViewById<TextView>(R.id.yesBtn)
            val noBtn = dialog.findViewById<TextView>(R.id.noBtn)

            yesBtn.setOnClickListener {
                sessionManager.logout()
                val intent = Intent(this, login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                dialog.dismiss()
            }

            noBtn.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        // Menu Buttons
        findViewById<LinearLayout>(R.id.profileBtn).setOnClickListener {
            startActivity(Intent(this, profile::class.java))
        }
        findViewById<LinearLayout>(R.id.settingsBtn).setOnClickListener {
            startActivity(Intent(this, settings::class.java))
        }

        // Recycler
        recyclerView = findViewById(R.id.tasksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = HomeTasksAdapter(this, incompleteTasks)
        recyclerView.adapter = adapter

        loadIncompleteTasks()
    }

    override fun onResume() {
        super.onResume()
        loadIncompleteTasks()
    }

    private fun loadIncompleteTasks() {
        val userId = sessionManager.getUserId() ?: return
        val url = BaseURL.BASE_URL + "fetch_incomplete_tasks.php?user_id=$userId"

        val request = JsonArrayRequest(
            url,
            { response ->
                incompleteTasks.clear()

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) // match DB format
                val today = sdf.parse(sdf.format(Date()))!!  // Convert today to same format

                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    val taskDueDateStr = obj.getString("due_date")
                    val dueDate = sdf.parse(taskDueDateStr)

                    // Only add tasks that are due today or later
                    if (dueDate != null && !dueDate.before(today)) {
                        incompleteTasks.add(
                            TaskModel(
                                obj.getInt("id"),
                                obj.getString("title"),
                                obj.getString("description"),
                                obj.getString("due_date"),
                                obj.getString("due_time"),
                                obj.getInt("is_completed")
                            )
                        )
                    }
                }

                adapter.notifyDataSetChanged()
            },
            { it.printStackTrace() }
        )

        Volley.newRequestQueue(this).add(request)
    }


    private fun fetchUserName(userId: String) {
        val url = BaseURL.BASE_URL + "get_user_profile.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") == "success") {
                        val firstName = obj.getJSONObject("user").getString("first_name")
                        greetingText.text = "What are we studying today, $firstName?"
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            { it.printStackTrace() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("user_id" to userId)
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
