package com.i230786i230504.studybuddy

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TasksAdapter(
    private val context: Context,
    private val list: ArrayList<Task>,
    private val onComplete: (Int) -> Unit
) : RecyclerView.Adapter<TasksAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title = v.findViewById<TextView>(R.id.taskTitle)
        val date = v.findViewById<TextView>(R.id.taskDate)
        val edit = v.findViewById<ImageView>(R.id.editIcon)
        val complete = v.findViewById<ImageView>(R.id.completeIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val v = LayoutInflater.from(context).inflate(R.layout.item_tasks, parent, false)
        return TaskViewHolder(v)
    }

    override fun onBindViewHolder(h: TaskViewHolder, pos: Int) {
        val t = list[pos]

        h.title.text = t.title
        h.date.text = "${t.due_date} • ${t.due_time}"

        h.edit.setOnClickListener {
            val i = Intent(context, EditTask::class.java)
            i.putExtra("task_id", t.id)
            i.putExtra("title", t.title)
            i.putExtra("description", t.description)
            i.putExtra("due_date", t.due_date)
            i.putExtra("due_time", t.due_time)
            context.startActivity(i)
        }

        h.complete.setOnClickListener {
            onComplete(t.id)
        }
    }

    override fun getItemCount(): Int = list.size
}
