package com.i230786i230504.studybuddy

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.i230786i230504.studybuddy.FocusSessionHistoryAdapter
import java.util.Locale

class FocusSessionHistoryAdapter (private val sessions: List<focussession>) :
    RecyclerView.Adapter<FocusSessionHistoryAdapter.SessionViewHolder>() {

        class SessionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name = view.findViewById<TextView>(R.id.sessionName)
            val timeFocused = view.findViewById<TextView>(R.id.timefocused)
            val status = view.findViewById<TextView>(R.id.status)
            val breaks = view.findViewById<TextView>(R.id.breakstaken)
            val date = view.findViewById<TextView>(R.id.date)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SessionViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_sessionhistory, parent, false)
            return SessionViewHolder(view)
        }

        override fun onBindViewHolder(holder: SessionViewHolder, position: Int) {
            val s = sessions[position]

            holder.name.text = s.sessionName
            holder.status.text = s.status
            holder.breaks.text = s.breakCount.toString()
            holder.timeFocused.text = formatDuration(s.duration)
            holder.date.text = formatDate(s.sessionDate)
        }

        override fun getItemCount() = sessions.size

        private fun formatDuration(ms: Long): String {
            val hrs = (ms / 1000) / 3600
            val mins = ((ms / 1000) % 3600) / 60
            val secs = (ms / 1000) % 60
            return String.format("%02d:%02d:%02d", hrs, mins, secs)
        }

        private fun formatDate(unixSeconds: Long): String {
            val date = java.util.Date(unixSeconds * 1000)
            val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            return sdf.format(date)
        }
    }
