package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class subjectresources : AppCompatActivity() {

    private var subjectId = -1
    private var subjectName = ""
    private var materialCount = 0
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ResourceAdapter
    private val list = ArrayList<SubjectResourceModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subjectresources)

        // receive data
        subjectId = intent.getIntExtra("subject_id", -1)
        Log.d("SUBJECTPARAMS", "subjectId: $subjectId")

        subjectName = intent.getStringExtra("subject_name") ?: ""
        Log.d("SUBJECTPARAMS", "subjectName: $subjectName")

        materialCount = intent.getIntExtra("material_count", 0)
        Log.d("SUBJECTPARAMS", "materialCount: $materialCount")


        // add resource button
        val addBtn = findViewById<RelativeLayout>(R.id.addResourcebtn)
        addBtn.setOnClickListener {
            val i = Intent(this, addresource::class.java)
            i.putExtra("subject_id", subjectId)
            startActivity(i)
        }

        // top bar title
        findViewById<TextView>(R.id.topTitle).text = subjectName

        // back button
        findViewById<ImageButton>(R.id.backbtn).setOnClickListener {
            finish()
        }


        recycler = findViewById(R.id.resourceRecycler)
        recycler.layoutManager = LinearLayoutManager(this) // ← REQUIRED !!

        adapter = ResourceAdapter(list) { item ->
            val intent = Intent(this, viewresource::class.java)
            intent.putExtra("resource_id", item.id)
            intent.putExtra("resource_title", item.title)
            startActivity(intent)
        }
        recycler.adapter = adapter


        // load API data
        loadResources()
    }


    private fun loadResources() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "getresource.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    Log.d("RESOURCE_API", response)

                    val obj = org.json.JSONObject(response)

                    if (!obj.getString("status").equals("success")) {
                        Log.e("RESOURCE_API", "API returned failure")
                    }

                    val resources = obj.getJSONArray("resources")

                    list.clear()

                    for (i in 0 until resources.length()) {
                        val r = resources.getJSONObject(i)
                        list.add(
                            SubjectResourceModel(
                                id = r.getInt("id"),
                                title = r.getString("title")
                            )
                        )
                    }

                    adapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    Log.e("RESOURCE_ERR", "JSON parse error: ${e.message}")
                }
            },
            { error ->
                Log.e("RESOURCE_ERR", "Volley error: $error")
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId.toString(),
                    "subject_id" to subjectId.toString()
                )
            }
        }

        Volley.newRequestQueue(this).add(req)
    }

    override fun onResume() {
        super.onResume()
        loadResources()
    }

}

