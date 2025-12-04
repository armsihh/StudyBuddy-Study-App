package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DoneRecentlyAdapter(private val taskList: List<TaskModel>) :
    RecyclerView.Adapter<DoneRecentlyAdapter.DoneHolder>() {

    inner class DoneHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.taskTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoneHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_donerecently, parent, false)
        return DoneHolder(view)
    }

    override fun onBindViewHolder(holder: DoneHolder, position: Int) {
        holder.tvTitle.text = taskList[position].title
    }

    override fun getItemCount(): Int = taskList.size
}
