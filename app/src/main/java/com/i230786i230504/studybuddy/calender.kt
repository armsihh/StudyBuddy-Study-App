package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar

class calender : AppCompatActivity() {

    private lateinit var monthText: TextView
    private lateinit var yearText: TextView
    private lateinit var dateGrid: GridLayout
    private lateinit var prevMonth: ImageView
    private lateinit var nextMonth: ImageView

    private val calendar = Calendar.getInstance()
    private val dateViews = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calender)

        val tasksBtn = findViewById<ImageView>(R.id.tasksBtn)
        tasksBtn.setOnClickListener {
            val intent = Intent(this, taskspage::class.java)
            startActivity(intent)
        }

        val studysessionScreen = findViewById<ImageView>(R.id.studysessionBtn)
        studysessionScreen.setOnClickListener {
            val intent = Intent(this, studysessions::class.java)
            startActivity(intent)
        }

        val calendarScreen = findViewById<ImageView>(R.id.calendarBtn)

        calendarScreen.setOnClickListener {
            //already on calender
        }

        val notifsScreen = findViewById<ImageView>(R.id.notifsBtn)
        notifsScreen.setOnClickListener {
            val intent = Intent(this, notifspage::class.java)
            startActivity(intent)
        }

        val homeScreen = findViewById<ImageView>(R.id.homeBtn)
        homeScreen.setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
        }

        monthText = findViewById(R.id.monthText)
        yearText = findViewById(R.id.yearText)
        dateGrid = findViewById(R.id.dateGrid)
        prevMonth = findViewById(R.id.prevMonth)
        nextMonth = findViewById(R.id.nextMonth)

        // Collect all TextViews from GridLayout
        for (i in 0 until dateGrid.childCount) {
            val tv = dateGrid.getChildAt(i) as TextView
            dateViews.add(tv)
        }

        // Initial display
        updateCalendar()

        prevMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            updateCalendar()
        }

        nextMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            updateCalendar()
        }

    }

    private fun updateCalendar() {
        val monthNames = arrayOf(
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
        )

        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)

        monthText.text = monthNames[month]
        yearText.text = year.toString()

        // First day of month
        val tempCal = calendar.clone() as Calendar
        tempCal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDay = tempCal.get(Calendar.DAY_OF_WEEK) // Sunday = 1

        // Number of days in month
        val maxDay = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Today's date
        val todayCal = Calendar.getInstance()
        val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
        val todayMonth = todayCal.get(Calendar.MONTH)
        val todayYear = todayCal.get(Calendar.YEAR)

        // Clear grid and reset to default style
        for (tv in dateViews) {
            tv.text = ""
            tv.setBackgroundResource(R.drawable.date_bg_plain) // default background
            tv.setTextColor(resources.getColor(R.color.dullyellow, null)) // default text color
        }

        // Fill dates
        var dayCounter = 1
        for (i in firstDay-1 until firstDay-1 + maxDay) {
            if (i < dateViews.size) {
                val tv = dateViews[i]
                tv.text = dayCounter.toString()

                // Highlight today with neon yellow circle and coral text
                if (dayCounter == todayDay && month == todayMonth && year == todayYear) {
                    tv.setBackgroundResource(R.drawable.date_bg_today) // neon yellow circle drawable
                    tv.setTextColor(resources.getColor(R.color.coral, null))
                }

                dayCounter++
            }
        }
    }

    override fun onResume() {
        super.onResume()

        updateCalendar()
    }

}