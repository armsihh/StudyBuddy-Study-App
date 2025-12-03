package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NotificationsAdapter(
    private val taskList: List<TaskModel>
) : RecyclerView.Adapter<NotificationsAdapter.NotifHolder>() {

    inner class NotifHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.taskTitle)
        // if you want more fields later, add here
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tasks, parent, false)   // reusing your item_tasks.xml
        return NotifHolder(view)
    }

    override fun onBindViewHolder(holder: NotifHolder, position: Int) {
        val task = taskList[position]
        holder.tvTitle.text = task.title
    }

    override fun getItemCount(): Int = taskList.size
}
