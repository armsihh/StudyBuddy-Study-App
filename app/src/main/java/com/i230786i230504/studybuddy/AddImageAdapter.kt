package com.i230786i230504.studybuddy

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class AddImageAdapter(private val list: ArrayList<String>)
    : RecyclerView.Adapter<AddImageAdapter.Holder>() {

    inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
        val img = v.findViewById<ImageView>(R.id.resourceItemImage)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_resource_image, parent, false)
        return Holder(v)
    }

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val decoded = Base64.decode(list[pos], Base64.NO_WRAP)
        val bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
        h.img.setImageBitmap(bmp)
    }

    override fun getItemCount() = list.size
}
