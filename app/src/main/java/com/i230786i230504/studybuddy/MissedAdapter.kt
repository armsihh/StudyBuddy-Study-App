package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MissedAdapter(private val taskList: List<TaskModel>) :
    RecyclerView.Adapter<MissedAdapter.MissedHolder>() {

    inner class MissedHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.taskTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MissedHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_missed, parent, false)
        return MissedHolder(view)
    }

    override fun onBindViewHolder(holder: MissedHolder, position: Int) {
        holder.tvTitle.text = taskList[position].title
    }

    override fun getItemCount(): Int = taskList.size
}
