package com.i230786i230504.studybuddy

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class SubjectAdapter(
    private val subjects: List<subject>
) : RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder>() {

    class SubjectViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.subjectImage)
        val title: TextView = view.findViewById(R.id.subjectName)
        val count: TextView = view.findViewById(R.id.materialCount)
        val date: TextView = view.findViewById(R.id.dateAdded)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubjectViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_subject, parent, false)
        return SubjectViewHolder(v)
    }

    override fun onBindViewHolder(holder: SubjectViewHolder, position: Int) {
        val subject = subjects[position]

        holder.title.text = subject.title
        holder.count.text = "${subject.material_count} items"

        // Convert date
        val date = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(subject.date_added))
        holder.date.text = date

        // Cover: image or color
        if (subject.cover_type == "image" && subject.cover_value.isNotEmpty()) {
            try {
                // Build full URL (adjust BaseURL if needed)
                val fullUrl = BaseURL.BASE_URL + subject.cover_value
                Picasso.get()
                    .load(fullUrl)
                    .placeholder(R.drawable.galleryicon)
                    .error(R.drawable.galleryicon)
                    .into(holder.image)
            } catch (e: Exception) {
                holder.image.setBackgroundColor(Color.LTGRAY)
            }
        } else { // color
            try {
                holder.image.setBackgroundColor(Color.parseColor(subject.cover_value))
                holder.image.setImageDrawable(null)
            } catch (_: Exception) {
                holder.image.setBackgroundColor(Color.GRAY)
            }
        }

        // Click to open subject resources
        holder.itemView.setOnClickListener {
            val ctx = holder.itemView.context
            val intent = Intent(ctx, subjectresources::class.java)
            intent.putExtra("subject_id", subject.id)
            intent.putExtra("subject_name", subject.title)
            intent.putExtra("material_count", subject.material_count)
            ctx.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = subjects.size
}
