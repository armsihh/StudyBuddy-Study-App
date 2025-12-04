package com.i230786i230504.studybuddy

import android.content.Intent
import android.media.Image
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class taskspage : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TasksAdapter
    private val taskList = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_taskspage)

        recyclerView = findViewById(R.id.tasksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        // Initialize adapter
        adapter = TasksAdapter(this, taskList) { selectedTask ->

            val intent = Intent(this, EditTask::class.java)
            intent.putExtra("id", selectedTask.id)
            intent.putExtra("title", selectedTask.title)
            intent.putExtra("description", selectedTask.description)
            intent.putExtra("due_date", selectedTask.due_date)
            intent.putExtra("due_time", selectedTask.due_time)

            startActivity(intent)
        }

        recyclerView.adapter = adapter

        // Add Task Button
        val addBtn = findViewById<Button>(R.id.addTaskBtn)
        addBtn.setOnClickListener {
            startActivity(Intent(this, AddTask::class.java))
        }

        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            //already on tasks
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            val intent = Intent(this, studysessions::class.java)
            startActivity(intent)

        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)

        calendarScreen.setOnClickListener {
            val intent = Intent(this, calender::class.java)
            startActivity(intent)
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            val intent = Intent(this, notifspage::class.java)
            startActivity(intent)
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        fetchTasks()
    }

    override fun onResume() {
        super.onResume()
        fetchTasks()
    }

    private fun fetchTasks() {
        val cleanupUrl = BaseURL.BASE_URL + "auto_cleanup.php"
        Volley.newRequestQueue(this).add(
            StringRequest(Request.Method.GET, cleanupUrl, { response ->

                // After cleanup, fetch tasks
                fetchTasksFromServer()
            }, { error ->
                // Show a toast in case of error during cleanup
                error.printStackTrace()
            })
        )
    }

    private fun fetchTasksFromServer() {
        // Show a toast before starting the task fetching process
        val url = BaseURL.BASE_URL + "fetch_tasks.php"

        val request = JsonArrayRequest(
            url,
            { response ->
                // Show a toast when tasks are fetched successfully
                taskList.clear()

                val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                val currentDate = Date()  // Get today's date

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

                    // Check if task's due date is before today's date
                    val taskDueDate = task.due_date
                    try {
                        val taskDueDateParsed = sdf.parse(taskDueDate)
                        if (taskDueDateParsed.before(currentDate)) {
                            // Skip this task if the due date is in the past
                            continue
                        }
                    } catch (e: ParseException) {
                        e.printStackTrace()
                    }

                    // Add task to list if it is not missed
                    taskList.add(task)
                }

                // Notify adapter after adding tasks
                adapter.notifyDataSetChanged()
            },
            { error ->
                // Show a toast in case of error during task fetching
                error.printStackTrace()
            }
        )

        // Send the request to the server
        Volley.newRequestQueue(this).add(request)
    }


}
