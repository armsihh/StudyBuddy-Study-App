package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.BaseBundle
import android.os.Bundle
import android.util.Base64
import android.util.DisplayMetrics
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSnapHelper
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class addresource : AppCompatActivity() {

    private var subjectId = -1
    private val images = ArrayList<String>()
    private lateinit var imgAdapter: AddImageAdapter
    private lateinit var recycler: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addresource)

        subjectId = intent.getIntExtra("subject_id", -1)
        Log.d("ADDRESOURCE", "subjectId = $subjectId")

        recycler = findViewById(R.id.imagesRecycler)
        val layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        recycler.layoutManager = layoutManager

        // Snap effect & center first item
        val snapHelper = LinearSnapHelper()
        snapHelper.attachToRecyclerView(recycler)

        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        val screenWidth = displayMetrics.widthPixels
        val itemWidth = resources.getDimensionPixelSize(R.dimen.resource_image_width)
        val sidePadding = (screenWidth - itemWidth) / 2
        recycler.setPadding(sidePadding, 0, sidePadding, 0)
        recycler.clipToPadding = false

        imgAdapter = AddImageAdapter(images)
        recycler.adapter = imgAdapter

        val titleEt = findViewById<EditText>(R.id.resourceTitle)
        val pageCounter = findViewById<TextView>(R.id.pageCount)

        // Initialize counter
        pageCounter.text = "0 / ${images.size}"

        // Update counter when scrolling
        recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(rv: RecyclerView, newState: Int) {
                super.onScrollStateChanged(rv, newState)
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    val snappedView = snapHelper.findSnapView(layoutManager)
                    snappedView?.let {
                        val pos = layoutManager.getPosition(it)
                        pageCounter.text = "${pos + 1} / ${images.size}"
                    }
                }
            }
        })

        findViewById<LinearLayout>(R.id.addimage).setOnClickListener {
            pickImage()
        }

        findViewById<Button>(R.id.btnAddResource).setOnClickListener {
            val title = titleEt.text.toString().trim()
            Log.d("ADDRESOURCE", "Uploading with title: $title")
            upload(title)
        }

        val back = findViewById<ImageView>(R.id.backbtn)
        back.setOnClickListener { finish() }
    }

    private fun pickImage() {
        val i = Intent(Intent.ACTION_PICK)
        i.type = "image/*"
        startActivityForResult(i, 11)
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req == 11 && res == RESULT_OK && data != null) {
            val uri = data.data ?: return
            val bytes = contentResolver.openInputStream(uri)?.readBytes() ?: return
            val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)

            images.add(b64)
            imgAdapter.notifyDataSetChanged()

            // Update page counter immediately after adding
            val pageCounter = findViewById<TextView>(R.id.pageCount)
            pageCounter.text = "${recycler.layoutManager?.let {
                (it as LinearLayoutManager).findFirstVisibleItemPosition() + 1
            } ?: 1} / ${images.size}"
        }
    }


    private fun upload(title: String) {
        if (title.isEmpty()) {
            Toast.makeText(this, "Enter title", Toast.LENGTH_SHORT).show()
            return
        }
        if (images.isEmpty()) {
            Toast.makeText(this, "Add at least 1 image", Toast.LENGTH_SHORT).show()
            return
        }

        val url = BaseURL.BASE_URL + "addresource.php"
        val userId = SessionManager(this).getUserId()?.toInt() ?: return

        val params = HashMap<String, String>()
        params["user_id"] = userId.toString()
        params["subject_id"] = subjectId.toString()
        params["title"] = title
        params["date_added"] = System.currentTimeMillis().toString()
        params["images"] = JSONArray(images).toString()

        val req = object : StringRequest(Method.POST, url,
            { res ->
                Log.d("ADDRESOURCE", "Server response: $res")
                Toast.makeText(this, "Uploaded", Toast.LENGTH_SHORT).show()
                finish()
            },
            { err ->
                Log.e("ADDRESOURCE", "Volley error: ${err.message}", err)
                Toast.makeText(this, "Error: ${err.message}", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> = params
        }

        Volley.newRequestQueue(this).add(req)
    }
}
