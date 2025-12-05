package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class notifspage : AppCompatActivity() {

    private lateinit var recyclerDone: RecyclerView
    private lateinit var recyclerDueSoon: RecyclerView
    private lateinit var recyclerMissed: RecyclerView

    private lateinit var adapterDone: DoneRecentlyAdapter
    private lateinit var adapterDueSoon: DueSoonAdapter
    private lateinit var adapterMissed: MissedAdapter

    private lateinit var sessionManager: SessionManager

    private val doneList = ArrayList<TaskModel>()
    private val dueSoonList = ArrayList<TaskModel>()
    private val missedList = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifspage)

        sessionManager = SessionManager(this)

        // bottom nav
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
            // already here
        }
        findViewById<ImageView>(R.id.homeBtn).setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        recyclerDone = findViewById(R.id.recyclerDone)
        recyclerDueSoon = findViewById(R.id.recyclerDueSoon)
        recyclerMissed = findViewById(R.id.recyclerMissed)

        recyclerDone.layoutManager = LinearLayoutManager(this)
        recyclerDueSoon.layoutManager = LinearLayoutManager(this)
        recyclerMissed.layoutManager = LinearLayoutManager(this)

        adapterDone = DoneRecentlyAdapter(doneList)
        adapterDueSoon = DueSoonAdapter(dueSoonList)
        adapterMissed = MissedAdapter(missedList)

        recyclerDone.adapter = adapterDone
        recyclerDueSoon.adapter = adapterDueSoon
        recyclerMissed.adapter = adapterMissed

        loadNotifications()
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        val userId = sessionManager.getUserId() ?: return
        val url = BaseURL.BASE_URL + "fetch_tasks.php?user_id=$userId"

        val request = JsonArrayRequest(
            url,
            { response ->

                doneList.clear()
                dueSoonList.clear()
                missedList.clear()

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                val today = Date()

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

                    try {
                        val dueDate = sdf.parse(task.due_date)

                        when {
                            task.is_completed == 1 -> doneList.add(task)
                            dueDate != null && dueDate.before(today) -> missedList.add(task)
                            else -> dueSoonList.add(task)
                        }

                    } catch (e: ParseException) {
                        Toast.makeText(this, "Date error: ${task.title}", Toast.LENGTH_SHORT).show()
                    }
                }

                adapterDone.notifyDataSetChanged()
                adapterDueSoon.notifyDataSetChanged()
                adapterMissed.notifyDataSetChanged()
            },
            { it.printStackTrace() }
        )

        Volley.newRequestQueue(this).add(request)
    }
}
