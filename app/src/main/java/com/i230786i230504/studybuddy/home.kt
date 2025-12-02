package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley

class home : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TasksAdapter
    private val incompleteTasks = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val tasksBtn = findViewById<ImageView>(R.id.task)
        tasksBtn.setOnClickListener {
            val intent = Intent(this, taskspage::class.java)
            startActivity(intent)
        }

        recyclerView = findViewById(R.id.tasksRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TasksAdapter(incompleteTasks)
        recyclerView.adapter = adapter

        loadIncompleteTasks()
    }

    override fun onResume() {
        super.onResume()
        loadIncompleteTasks()
    }

    private fun loadIncompleteTasks() {
        val url = BaseURL.BASE_URL + "fetch_incomplete_tasks.php"

        val request = JsonArrayRequest(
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
}
