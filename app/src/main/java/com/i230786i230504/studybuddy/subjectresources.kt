package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class subjectresources : AppCompatActivity() {

    private var subjectId = -1
    private var subjectName = ""
    private var materialCount = 0

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ResourceAdapter

    private val list = ArrayList<SubjectResourceModel>()      // displayed list
    private val fullList = ArrayList<SubjectResourceModel>()  // original full list

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subjectresources)

        subjectId = intent.getIntExtra("subject_id", -1)
        subjectName = intent.getStringExtra("subject_name") ?: ""
        materialCount = intent.getIntExtra("material_count", 0)

        findViewById<TextView>(R.id.topTitle).text = subjectName

        val addBtn = findViewById<RelativeLayout>(R.id.addResourcebtn)
        addBtn.setOnClickListener {
            val i = Intent(this, addresource::class.java)
            i.putExtra("subject_id", subjectId)
            startActivity(i)
        }

        findViewById<ImageButton>(R.id.backbtn).setOnClickListener {
            finish()
        }

        recycler = findViewById(R.id.resourceRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = ResourceAdapter(list) { item ->
            val intent = Intent(this, viewresource::class.java)
            intent.putExtra("resource_id", item.id)
            intent.putExtra("resource_title", item.title)
            startActivity(intent)
        }
        recycler.adapter = adapter

        val searchBox = findViewById<EditText>(R.id.searchbox)
        searchBox.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterLocal(s.toString())
            }
        })

        loadResources()
    }

    private fun loadResources() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "getresource.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val obj = org.json.JSONObject(response)

                    if (obj.getString("status") != "success") {

                    }

                    val resources = obj.getJSONArray("resources")

                    fullList.clear()
                    list.clear()

                    for (i in 0 until resources.length()) {
                        val r = resources.getJSONObject(i)
                        val item = SubjectResourceModel(
                            id = r.getInt("id"),
                            title = r.getString("title")
                        )
                        fullList.add(item)
                        list.add(item)
                    }

                    adapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    Log.e("RESOURCE_ERR", "json error: ${e.message}")
                }
            },
            { error ->
                Log.e("RESOURCE_ERR", "volley error: $error")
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

    private fun filterLocal(keyword: String) {
        list.clear()

        if (keyword.isEmpty()) {
            list.addAll(fullList)
        } else {
            val key = keyword.lowercase()
            for (item in fullList) {
                if (item.title.lowercase().contains(key)) {
                    list.add(item)
                }
            }
        }

        adapter.notifyDataSetChanged()
    }

    override fun onResume() {
        super.onResume()
        loadResources()
    }
}
