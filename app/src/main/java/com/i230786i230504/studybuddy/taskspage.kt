package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

class taskspage : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TasksAdapter
    private lateinit var sessionManager: SessionManager
    private val taskList = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_taskspage)

        sessionManager = SessionManager(this)

        recyclerView = findViewById(R.id.tasksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TasksAdapter(this, taskList) { task ->
            val intent = Intent(this, EditTask::class.java)
            intent.putExtra("id", task.id)
            intent.putExtra("title", task.title)
            intent.putExtra("description", task.description)
            intent.putExtra("due_date", task.due_date)
            intent.putExtra("due_time", task.due_time)
            startActivity(intent)
        }

        recyclerView.adapter = adapter

        findViewById<Button>(R.id.addTaskBtn).setOnClickListener {
            startActivity(Intent(this, AddTask::class.java))
        }

        findViewById<ImageView>(R.id.homeBtn).setOnClickListener {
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
        val userId = sessionManager.getUserId() ?: return
        val url = BaseURL.BASE_URL + "fetch_tasks.php?user_id=$userId"

        val request = JsonArrayRequest(
            url,
            { response ->
                taskList.clear()

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) // match DB format
                val today = sdf.parse(sdf.format(Date()))!!  // Normalize today's date

                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)

                    val taskDueDateStr = obj.getString("due_date")
                    val dueDate = sdf.parse(taskDueDateStr)

                    // ✨ Only show tasks due today or later AND not completed
                    if (dueDate != null && !dueDate.before(today)) {
                        taskList.add(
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

}
