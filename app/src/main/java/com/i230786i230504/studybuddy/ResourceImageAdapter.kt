package com.i230786i230504.studybuddy

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import java.net.URL

class ResourceImageAdapter(
    private val list: ArrayList<ResourceImageModel>
) : RecyclerView.Adapter<ResourceImageAdapter.Holder>() {

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val img = v.findViewById<ImageView>(R.id.resourceItemImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource_image, parent, false)
        return Holder(v)
    }

    override fun onBindViewHolder(h: Holder, position: Int) {
        val fullUrl = BaseURL.BASE_URL + list[position].path

        // Clear any previous image first
        h.img.setImageDrawable(null)

        // Load image in background thread
        Thread {
            try {
                val url = URL(fullUrl)
                val connection = url.openConnection()
                connection.doInput = true
                connection.connect()
                val stream = connection.getInputStream()
                val bmp = BitmapFactory.decodeStream(stream)

                // Set image on the main thread
                h.img.post {
                    h.img.setImageBitmap(bmp)
                }

                stream.close()
            } catch (e: Exception) {
                e.printStackTrace()
                // Optionally, you can set a placeholder/error image here
                h.img.post {
                    h.img.setImageResource(R.drawable.whitedino) // replace with your placeholder
                }
            }
        }.start()
    }


    override fun getItemCount() = list.size
}
