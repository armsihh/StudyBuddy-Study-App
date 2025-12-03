package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TasksAdapter(
    private val taskList: ArrayList<TaskModel>,
    private val onEditClicked: (TaskModel) -> Unit = {}
) : RecyclerView.Adapter<TasksAdapter.TaskHolder>() {

    inner class TaskHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.taskTitle)
        val editBtn: ImageView = view.findViewById(R.id.editTaskIcon)
        val circle: ImageView = view.findViewById(R.id.taskCheckIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tasks, parent, false)
        return TaskHolder(view)
    }

    override fun onBindViewHolder(holder: TaskHolder, position: Int) {
        val task = taskList[position]

        holder.tvTitle.text = task.title

        // Edit button click listener
        holder.editBtn.setOnClickListener {
            onEditClicked(task)
        }

        // Circle icon click listener (if you want check/uncheck later)
        holder.circle.setOnClickListener {
            // optional: toggle completion
        }
    }

    override fun getItemCount(): Int = taskList.size
}
