package com.i230786i230504.studybuddy

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest

class AddTask : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        val title = findViewById<EditText>(R.id.etNewPhone)
        val desc = findViewById<EditText>(R.id.desc)
        val dueDate = findViewById<EditText>(R.id.Duedate)
        val dueTime = findViewById<EditText>(R.id.DueTime)
        val btn = findViewById<Button>(R.id.btnUpdatePhone)

        btn.setOnClickListener {
            val url = BaseURL.BASE_URL + "add_task.php"

            val request = object : StringRequest(Method.POST, url,
                Response.Listener { res ->
                    if (res == "success") finish()
                },
                Response.ErrorListener {}
            ) {
                override fun getParams(): MutableMap<String, String> {
                    return hashMapOf(
                        "title" to title.text.toString(),
                        "description" to desc.text.toString(),
                        "due_date" to dueDate.text.toString(),
                        "due_time" to dueTime.text.toString()
                    )
                }
            }

            MySingleton.getInstance(this).addToRequestQueue(request)
        }
    }
}
