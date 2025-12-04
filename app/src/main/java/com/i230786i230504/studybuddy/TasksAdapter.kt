package com.i230786i230504.studybuddy

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class TasksAdapter(
    private val context: Context,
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

        // --- circle icon based on completion ---
        if (task.is_completed == 1) {
            holder.circle.setImageResource(R.drawable.ellipse_filled)
        } else {
            holder.circle.setImageResource(R.drawable.ellipse_3)
        }

        // --- EDIT BUTTON BEHAVIOUR ---
        if (task.is_completed == 1) {
            // completed: visually disabled + no edit
            holder.editBtn.alpha = 0.4f
            holder.editBtn.isEnabled = false
            holder.editBtn.setOnClickListener {
                Toast.makeText(context, "Completed tasks cannot be edited", Toast.LENGTH_SHORT).show()
            }
        } else {
            // uncompleted: normal edit
            holder.editBtn.alpha = 1f
            holder.editBtn.isEnabled = true
            holder.editBtn.setOnClickListener {
                onEditClicked(task)
            }
        }

        // --- toggle completion when circle clicked ---
        holder.circle.setOnClickListener {
            toggleTaskCompleted(task, position)
        }
    }

    override fun getItemCount(): Int = taskList.size

    private fun toggleTaskCompleted(task: TaskModel, position: Int) {
        val newStatus = if (task.is_completed == 1) 0 else 1
        val url = BaseURL.BASE_URL + "mark_complete.php"

        val request = object : StringRequest(
            Method.POST, url,
            {
                task.is_completed = newStatus
                notifyItemChanged(position)
                val msg = if (newStatus == 1) "Task marked as completed" else "Task marked as not completed"
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            },
            {
                Toast.makeText(context, "Failed to update task", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val data = HashMap<String, String>()
                data["id"] = task.id.toString()
                data["is_completed"] = newStatus.toString()
                return data
            }
        }

        Volley.newRequestQueue(context).add(request)
    }
}
