package com.i230786i230504.studybuddy

import android.content.Intent
import android.media.Image
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley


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
            StringRequest(
            Request.Method.GET, cleanupUrl, {}, {}
        ))

        val url = BaseURL.BASE_URL + "fetch_tasks.php"

        val request = JsonArrayRequest(
            url,
            { response ->
                taskList.clear()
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

                    taskList.add(task)
                }
                adapter.notifyDataSetChanged()
            },
            { error ->
                error.printStackTrace()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }
}
