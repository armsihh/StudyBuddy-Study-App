package com.i230786i230504.studybuddy

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class EditTask : AppCompatActivity() {

    private var taskId = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_task)

        val titleET = findViewById<EditText>(R.id.etNewPhone)
        val descET = findViewById<EditText>(R.id.desc)
        val dateET = findViewById<EditText>(R.id.Duedate)
        val timeET = findViewById<EditText>(R.id.DueTime)
        val updateBtn = findViewById<Button>(R.id.btnUpdatePhone)
        val back = findViewById<ImageView>(R.id.ivBack)

        // Get sent data
        taskId = intent.getIntExtra("id", 0)
        titleET.setText(intent.getStringExtra("title"))
        descET.setText(intent.getStringExtra("description"))
        dateET.setText(intent.getStringExtra("due_date"))
        timeET.setText(intent.getStringExtra("due_time"))

        back.setOnClickListener { finish() }

        updateBtn.setOnClickListener {
            val newTitle = titleET.text.toString().trim()
            val newDesc = descET.text.toString().trim()
            val newDate = dateET.text.toString().trim()
            val newTime = timeET.text.toString().trim()

            updateTask(newTitle, newDesc, newDate, newTime)
        }
    }

    private fun updateTask(title: String, desc: String, date: String, time: String) {
        val url = BaseURL.BASE_URL + "update_task.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                val obj = JSONObject(response)
                if (obj.getString("status") == "success") {
                    Toast.makeText(this, "Task Updated!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Update Error!", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Server Error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val data = HashMap<String, String>()
                data["id"] = taskId.toString()
                data["title"] = title
                data["description"] = desc
                data["due_date"] = date
                data["due_time"] = time
                return data
            }
        }

        Volley.newRequestQueue(this).add(req)
    }
}
