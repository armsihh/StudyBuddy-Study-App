package com.i230786i230504.studybuddy

import android.os.Bundle
import android.util.DisplayMetrics
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class viewresource : AppCompatActivity() {

    private var resourceId = -1
    private lateinit var imageRecycler: RecyclerView
    private lateinit var imageAdapter: ResourceImageAdapter
    private val imageList = ArrayList<ResourceImageModel>()

    private lateinit var pageIndicator: TextView
    private lateinit var back: ImageView
    private lateinit var delete: ImageView
    private lateinit var snapHelper: LinearSnapHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewresource)

        resourceId = intent.getIntExtra("resource_id", -1)
        Log.d("VIEW_RES", "Resource ID = $resourceId")
        val resourceName = intent.getStringExtra("resource_title") ?: ""

        imageRecycler = findViewById(R.id.resourceRecycler)
        pageIndicator = findViewById(R.id.pageIndicator)
        back = findViewById(R.id.backbtn)
        delete = findViewById(R.id.deletebtn)

        val title = findViewById<TextView>(R.id.resourceTitle)
        title.text = resourceName

        // Horizontal layout manager
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        imageRecycler.layoutManager = layoutManager

        // Snap helper
        snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(imageRecycler)

        // Padding to center first and last items
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenWidth = displayMetrics.widthPixels
        val itemWidth = resources.getDimensionPixelSize(R.dimen.resource_image_width)
        val sidePadding = (screenWidth - itemWidth) / 2
        imageRecycler.setPadding(sidePadding, 0, sidePadding, 0)
        imageRecycler.clipToPadding = false

        // Adapter
        imageAdapter = ResourceImageAdapter(imageList)
        imageRecycler.adapter = imageAdapter

        // Initialize page indicator
        pageIndicator.text = "1 / ${imageList.size}"

        // Back button
        back.setOnClickListener { finish() }

        // Delete button (delete current snapped image)
        delete.setOnClickListener {
            val position = getCurrentSnappedPosition()
            if (position != RecyclerView.NO_POSITION && position < imageList.size) {
                val imageToDelete = imageList[position]

                // Optional: confirm with user
                // AlertDialog.Builder(this)
                //     .setTitle("Delete Image")
                //     .setMessage("Are you sure you want to delete this image?")
                //     .setPositiveButton("Yes") { _, _ -> deleteImage(imageToDelete, position) }
                //     .setNegativeButton("Cancel", null)
                //     .show()

                deleteImage(imageToDelete, position)
            }
        }

        // Update page indicator on scroll
        imageRecycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    updatePageIndicator()
                }
            }
        })

        loadImages()
    }

    private fun getCurrentSnappedPosition(): Int {
        val layoutManager = imageRecycler.layoutManager as LinearLayoutManager
        val snapView = snapHelper.findSnapView(layoutManager)
        return if (snapView != null) layoutManager.getPosition(snapView) else RecyclerView.NO_POSITION
    }

    private fun updatePageIndicator() {
        val position = getCurrentSnappedPosition()
        pageIndicator.text = if (position != RecyclerView.NO_POSITION)
            "${position + 1} / ${imageList.size}"
        else
            "1 / ${imageList.size}"
    }

    private fun loadImages() {
        val url = BaseURL.BASE_URL + "get_resource_images.php"

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") != "success"){

                    }

                    val arr = obj.getJSONArray("images")
                    imageList.clear()
                    for (i in 0 until arr.length()) {
                        val img = arr.getJSONObject(i)
                        imageList.add(ResourceImageModel(path = img.getString("image_path")))
                    }

                    imageAdapter.notifyDataSetChanged()
                    updatePageIndicator()

                } catch (e: Exception) {
                    Log.e("IMG_ERR", e.toString())
                }
            },
            { error ->
                Log.e("IMG_ERR", error.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> =
                hashMapOf("resource_id" to resourceId.toString())
        }

        Volley.newRequestQueue(this).add(req)
    }

    private fun deleteImage(image: ResourceImageModel, position: Int) {
        val url = BaseURL.BASE_URL + "delete_resource_image.php" // your PHP endpoint

        val req = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") == "success") {
                        // Remove from list & update RecyclerView
                        imageList.removeAt(position)
                        imageAdapter.notifyItemRemoved(position)
                        updatePageIndicator()
                    } else {
                        Log.e("DELETE_ERR", "Failed to delete: ${obj.getString("message")}")
                    }
                } catch (e: Exception) {
                    Log.e("DELETE_ERR", e.toString())
                }
            },
            { error ->
                Log.e("DELETE_ERR", error.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> =
                hashMapOf(
                    "resource_id" to resourceId.toString(),
                    "image_path" to image.path  // or "id" if you send the DB row ID
                )
        }

        Volley.newRequestQueue(this).add(req)
    }
}
