package com.i230786i230504.studybuddy

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class AddTask : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val etTitle = findViewById<EditText>(R.id.etNewPhone)
        val etDesc = findViewById<EditText>(R.id.desc)
        val etDate = findViewById<EditText>(R.id.Duedate)
        val etTime = findViewById<EditText>(R.id.DueTime)
        val btnSave = findViewById<Button>(R.id.btnUpdatePhone)
        val ivBack = findViewById<ImageView>(R.id.ivBack)

        ivBack.setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val desc = etDesc.text.toString().trim()
            val date = etDate.text.toString().trim()
            val time = etTime.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(this, "Enter Title", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            addTaskToServer(title, desc, date, time)
        }
    }

    private fun addTaskToServer(title: String, desc: String, date: String, time: String) {
        val url = BaseURL.BASE_URL + "insert_task.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                val obj = JSONObject(response)
                if (obj.getString("status") == "success") {
                    Toast.makeText(this, "Task Added!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Error adding task.", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Server Error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val data = HashMap<String, String>()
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
