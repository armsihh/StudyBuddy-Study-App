package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DueSoonAdapter(private val taskList: List<TaskModel>) :
    RecyclerView.Adapter<DueSoonAdapter.SoonHolder>() {

    inner class SoonHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.taskTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SoonHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_duesoon, parent, false)
        return SoonHolder(view)
    }

    override fun onBindViewHolder(holder: SoonHolder, position: Int) {
        holder.tvTitle.text = taskList[position].title
    }

    override fun getItemCount(): Int = taskList.size
}
