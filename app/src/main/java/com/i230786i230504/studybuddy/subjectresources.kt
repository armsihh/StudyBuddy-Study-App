package com.i230786i230504.studybuddy

import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView

class subjectresources : AppCompatActivity() {

    private var subjectId = -1
    private var subjectName = ""
    private var materialCount = 0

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


        // top bar text view
        val title = findViewById<TextView>(R.id.topTitle)
        title.text = subjectName

        // back button
        val back = findViewById<ImageButton>(R.id.backbtn)
        back.setOnClickListener { finish() }

        // recycler
        val recycler = findViewById<RecyclerView>(R.id.resourceRecycler)

        // TODO: load resources from api for this subjectId
    }
}
