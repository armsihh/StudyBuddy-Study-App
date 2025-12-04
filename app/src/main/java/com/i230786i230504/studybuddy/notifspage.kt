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

    private val doneList = ArrayList<TaskModel>()
    private val dueSoonList = ArrayList<TaskModel>()
    private val missedList = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifspage)

        // bottom nav
        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            startActivity(Intent(this, taskspage::class.java))
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            startActivity(Intent(this, studysessions::class.java))
        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)
        calendarScreen.setOnClickListener {
            startActivity(Intent(this, calender::class.java))
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            // already here
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        // RecyclerViews
        recyclerDone = findViewById(R.id.recyclerDone)
        recyclerDone.layoutManager = LinearLayoutManager(this)

        recyclerDueSoon = findViewById(R.id.recyclerDueSoon)
        recyclerDueSoon.layoutManager = LinearLayoutManager(this)

        recyclerMissed = findViewById(R.id.recyclerMissed)
        recyclerMissed.layoutManager = LinearLayoutManager(this)

// Attach the different adapters
        adapterDone = DoneRecentlyAdapter( doneList)
        adapterDueSoon = DueSoonAdapter( dueSoonList)
        adapterMissed = MissedAdapter( missedList)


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
        val url = BaseURL.BASE_URL + "fetch_tasks.php"

        val request = JsonArrayRequest(
            url,
            { response ->
                doneList.clear()
                dueSoonList.clear()
                missedList.clear()

                val sdfToday = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                val currentDate = Date()  // Get today's date
                val today = Calendar.getInstance()
                today.time = currentDate
                val todayStr = sdfToday.format(today.time)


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

                    val taskDueDateStr = task.due_date

                    try {
                        // Parse the task due date from the server (assuming the format is yyyy-MM-dd)
                        val sdfDueDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val taskDueDate = sdfDueDate.parse(taskDueDateStr)
                        val taskDueDateFormatted = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(taskDueDate)

                        // Compare the dates using Date objects
                        val taskDate = sdfToday.parse(taskDueDateFormatted)

                        // Check if task is completed or missed
                        if (task.is_completed == 1) {
                            doneList.add(task)
                        } else if (taskDate.before(currentDate)) {
                            // If the task's due date is before today's date
                            missedList.add(task)
                        } else {
                            // Task is due soon or later
                            dueSoonList.add(task)
                        }

                    } catch (e: ParseException) {
                        // Handle parsing errors (e.g., incorrect date format)
                        Toast.makeText(this, "Error parsing due date for task: ${task.title}", Toast.LENGTH_SHORT).show()
                        continue  // Skip this task if the date format is incorrect
                    }
                }

                // Notify the adapters to update the UI
                adapterDone.notifyDataSetChanged()
                adapterDueSoon.notifyDataSetChanged()
                adapterMissed.notifyDataSetChanged()

            },
            { error ->
                // Handle error during the API request
                error.printStackTrace()
            }
        )

        // Add the request to the Volley queue
        Volley.newRequestQueue(this).add(request)
    }


}
