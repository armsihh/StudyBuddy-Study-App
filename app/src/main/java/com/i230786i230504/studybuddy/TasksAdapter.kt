package com.i230786i230504.studybuddy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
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

        // Set circle UI
        holder.circle.setImageResource(
            if (task.is_completed == 1) R.drawable.ellipse_filled else R.drawable.ellipse_3
        )

        // 🔹 DEBUG CLICK — only show notification
        holder.itemView.setOnClickListener {
            Toast.makeText(context, "Clicked: ${task.title}", Toast.LENGTH_SHORT).show()

            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            if (prefs.getBoolean("notifEnabled", true)) {
                showTaskNotification(task)
            }
        }


        // 🔹 EDIT BUTTON — only open edit screen
        holder.editBtn.setOnClickListener {
            if (task.is_completed == 1) {
                Toast.makeText(context, "Completed tasks cannot be edited", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            Toast.makeText(context, "Editing: ${task.title}", Toast.LENGTH_SHORT).show()
            onEditClicked(task)
        }

        // 🔹 Toggle completion on circle
        holder.circle.setOnClickListener {
            Toast.makeText(context, "Toggle: ${task.title}", Toast.LENGTH_SHORT).show()
            toggleTaskCompleted(task, position)
        }
    }

    override fun getItemCount(): Int = taskList.size

    private fun toggleTaskCompleted(task: TaskModel, position: Int) {
        val newStatus = if (task.is_completed == 1) 0 else 1

        Toast.makeText(context, "Updating DB: ${task.title}", Toast.LENGTH_SHORT).show()

        val request = object : StringRequest(
            Method.POST,
            BaseURL.BASE_URL + "mark_complete.php",
            {
                task.is_completed = newStatus
                notifyItemChanged(position)
                Toast.makeText(context, "Updated: ${task.title}", Toast.LENGTH_SHORT).show()
            },
            {
                Toast.makeText(context, "DB FAIL! ${task.title}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "id" to task.id.toString(),
                    "is_completed" to newStatus.toString()
                )
            }
        }

        Volley.newRequestQueue(context).add(request)
    }

    /** 🔔 LOCAL NOTIFICATION to debug */
    private fun showTaskNotification(task: TaskModel) {

        Toast.makeText(context, "Notif for: ${task.title}", Toast.LENGTH_SHORT).show()

        val channelId = "task_reminder_channel"
        val nm =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            nm.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "Task Notifs",
                    NotificationManager.IMPORTANCE_HIGH
                )
            )
        }

        val dueMsg = "Due on ${task.due_date} at ${task.due_time}"

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.vector)
            .setContentTitle(task.title)
            .setContentText(dueMsg)
            .setAutoCancel(true)
            .build()

        nm.notify(task.id, notif)
    }
}
