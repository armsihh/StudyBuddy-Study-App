package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import java.text.SimpleDateFormat
import java.util.*

class notifspage : AppCompatActivity() {

    private lateinit var recyclerDone: RecyclerView
    private lateinit var recyclerDueSoon: RecyclerView
    private lateinit var recyclerMissed: RecyclerView

    private lateinit var adapterDone: DoneRecentlyAdapter
    private lateinit var adapterDueSoon: DueSoonAdapter
    private lateinit var adapterMissed: MissedAdapter

    private val doneList = ArrayList<TaskModel>()
    private val dueSoonList = ArrayList<TaskModel>()
    private val missedList = ArrayList<TaskModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifspage)

        // bottom nav
        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            startActivity(Intent(this, taskspage::class.java))
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            startActivity(Intent(this, studysessions::class.java))
        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)
        calendarScreen.setOnClickListener {
            startActivity(Intent(this, calender::class.java))
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            // already here
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        // RecyclerViews
        recyclerDone = findViewById(R.id.recyclerDone)
        recyclerDone.layoutManager = LinearLayoutManager(this)

        recyclerDueSoon = findViewById(R.id.recyclerDueSoon)
        recyclerDueSoon.layoutManager = LinearLayoutManager(this)

        recyclerMissed = findViewById(R.id.recyclerMissed)
        recyclerMissed.layoutManager = LinearLayoutManager(this)

// Attach the different adapters
        adapterDone = DoneRecentlyAdapter( doneList)
        adapterDueSoon = DueSoonAdapter( dueSoonList)
        adapterMissed = MissedAdapter( missedList)


        recyclerDone.adapter = adapterDone
        recyclerDueSoon.adapter = adapterDueSoon
        recyclerMissed.adapter = adapterMissed


        loadNotifications()
    }

    override fun onResume() {
        super.onResume()
        loadNotifications()
    }

    private fun loadNotifications() {
        val url = BaseURL.BASE_URL + "fetch_tasks.php"

        val request = JsonArrayRequest(
            url,
            { response ->
                doneList.clear()
                dueSoonList.clear()
                missedList.clear()

                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

// Today's date as integer: 20251210
                val todayInt = sdf.format(Date()).split("/").reversed().joinToString("").toInt()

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

                    val dateParts = task.due_date.split("/")
                    val dueInt = if (dateParts.size == 3) {
                        // reorder: YYYYMMDD for numeric comparison
                        (dateParts[2] + dateParts[1] + dateParts[0]).toInt()
                    } else {
                        todayInt  // fallback → put it into "due soon"
                    }

                    when {
                        task.is_completed == 1 -> doneList.add(task)
                        dueInt < todayInt -> missedList.add(task)
                        else -> dueSoonList.add(task)
                    }
                }

                adapterDone.notifyDataSetChanged()
                adapterDueSoon.notifyDataSetChanged()
                adapterMissed.notifyDataSetChanged()
            },
            { error ->
                error.printStackTrace()
            }
        )

        Volley.newRequestQueue(this).add(request)
    }
}
