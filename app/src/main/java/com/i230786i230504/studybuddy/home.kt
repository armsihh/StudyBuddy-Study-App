package com.i230786i230504.studybuddy

import android.content.Intent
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
import org.json.JSONObject

class home : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: HomeTasksAdapter
    private val incompleteTasks = ArrayList<TaskModel>()

    private lateinit var greetingText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        greetingText = findViewById(R.id.greetingText) // make sure you have this TextView in XML

        val sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId() ?: return

        fetchUserName(userId) // fetch first name for greeting

        // Bottom Nav Buttons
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
            // Already on home
        }

        val logoutpopupbtn = findViewById<LinearLayout>(R.id.logoutpopup)
        val logout = findViewById<RelativeLayout>(R.id.logoutBtn)
        logout.setOnClickListener {
            logoutpopupbtn.visibility = LinearLayout.VISIBLE
            val yesBtn = findViewById<TextView>(R.id.yesBtn)
            val noBtn = findViewById<TextView>(R.id.noBtn)

            yesBtn.setOnClickListener {
                sessionManager.logout() // clear session
                val intent = Intent(this, login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }

            noBtn.setOnClickListener {
                logoutpopupbtn.visibility = LinearLayout.GONE
            }

        }

        val profilepage = findViewById<LinearLayout>(R.id.profileBtn)
        profilepage.setOnClickListener {
            startActivity(Intent(this, profile::class.java))
        }

        val settingspage = findViewById<LinearLayout>(R.id.settingsBtn)
        settingspage.setOnClickListener {
            startActivity(Intent(this, settings::class.java))
        }

        // Recycler Setup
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
        val url = BaseURL.BASE_URL + "fetch_incomplete_tasks.php"

        val request = com.android.volley.toolbox.JsonArrayRequest(
            url,
            { response ->
                incompleteTasks.clear()
                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    val task = TaskModel(
                        obj.getInt("id"),
                        obj.getString("title"),
                        obj.getString("description"),
                        obj.getString("due_date"),
                        obj.getString("due_time"),
                        obj.getInt("is_completed")
                    )

                    incompleteTasks.add(task)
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
