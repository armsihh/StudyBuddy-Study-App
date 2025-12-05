package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class subjects : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private val subjectList = ArrayList<subject>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subjects)

        recyclerView = findViewById(R.id.subjectRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        val back = findViewById<ImageView>(R.id.backbtn)
        back.setOnClickListener {
            finish()
        }


        val addBtn = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.addsubjectbtn)
        addBtn.setOnClickListener {
            startActivity(Intent(this, addsubject::class.java))
        }

        loadSubjects()
    }

    private fun loadSubjects() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return

        val url = BaseURL.BASE_URL + "getsubjects.php?user_id=$userId"

        val request = StringRequest(
            com.android.volley.Request.Method.GET,
            url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") == "success") {
                        val arr = obj.getJSONArray("data")

                        subjectList.clear()

                        for (i in 0 until arr.length()) {
                            val s = arr.getJSONObject(i)
                            subjectList.add(
                                subject(
                                    id = s.getInt("id"),
                                    user_id = s.getInt("user_id"),
                                    title = s.getString("title"),
                                    description = s.optString("description"),
                                    cover_type = s.getString("cover_type"),
                                    cover_value = s.getString("cover_value"),
                                    material_count = s.getInt("material_count"),
                                    date_added = s.getLong("date_added")
                                )
                            )
                        }

                        recyclerView.adapter = SubjectAdapter(subjectList)
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Parse error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }
        )


        Volley.newRequestQueue(this).add(request)
    }

    override fun onResume() {
        super.onResume()
        loadSubjects()
    }
}
