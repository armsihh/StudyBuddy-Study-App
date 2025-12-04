package com.i230786i230504.studybuddy

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HomeTasksAdapter(
    private val context: Context,
    private val taskList: List<TaskModel>
) : RecyclerView.Adapter<HomeTasksAdapter.HomeTaskHolder>() {

    inner class HomeTaskHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTaskName: TextView = view.findViewById(R.id.taskName)
        val taskIcon: ImageView = view.findViewById(R.id.taskCheckIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeTaskHolder {
        val view = LayoutInflater.from(context)
            .inflate(R.layout.item_hometask, parent, false)
        return HomeTaskHolder(view)
    }

    override fun onBindViewHolder(holder: HomeTaskHolder, position: Int) {
        val task = taskList[position]
        holder.tvTaskName.text = task.title

        // Future enhancement: click to mark complete
    }

    override fun getItemCount(): Int = taskList.size
}
