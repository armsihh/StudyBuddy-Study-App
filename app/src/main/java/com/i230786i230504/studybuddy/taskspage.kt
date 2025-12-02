package com.i230786i230504.studybuddy

import android.app.VoiceInteractor
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Response
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.StringRequest

class taskspage : AppCompatActivity() {

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        val rv = findViewById<RecyclerView>(R.id.tasksRecyclerView)
        val url = BaseURL.BASE_URL + "get_tasks.php"

        val req = JsonArrayRequest(
            VoiceInteractor.Request.Method.GET, url, null,
            { response ->
                val list = ArrayList<Task>()

                for (i in 0 until response.length()) {
                    val obj = response.getJSONObject(i)
                    list.add(
                        Task(
                            obj.getInt("id"),
                            obj.getString("title"),
                            obj.getString("description"),
                            obj.getString("due_date"),
                            obj.getString("due_time"),
                            obj.getInt("is_completed")
                        )
                    )
                }

                rv.adapter = TasksAdapter(this, list) { id ->
                    markComplete(id)
                }
            },
            {}
        )

        MySingleton.getInstance(this).addToRequestQueue(req)
    }

    private fun markComplete(id: Int) {
        val url = BaseURL.BASE_URL + "complete_task.php"

        val req = object : StringRequest(Method.POST, url,
            Response.Listener { loadTasks() },
            Response.ErrorListener {}
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("id" to id.toString())
            }
        }

        MySingleton.getInstance(this).addToRequestQueue(req)
    }
}
