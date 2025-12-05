package com.i230786i230504.studybuddy

import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.util.*

class addsubject : AppCompatActivity() {

    private var selectedImageBase64: String? = null
    private var selectedColor: String? = null

    private lateinit var coverPreview: ImageView
    private lateinit var colorPicker: LinearLayout
    private lateinit var btnAdd: Button
    private lateinit var titleInput: EditText
    private lateinit var descInput: EditText
    private lateinit var coverBtn: LinearLayout

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {

            // convert image
            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            selectedImageBase64 = Base64.encodeToString(bytes, Base64.DEFAULT)

            // reset color selection
            selectedColor = null
            clearColorHighlights()

            // preview image
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes!!.size)
            coverPreview.setImageBitmap(bitmap)

            // indicate image selected
            coverBtn.background = ContextCompat.getDrawable(this, R.drawable.cover_selected_outline)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_addsubject)

        coverPreview = findViewById(R.id.coverPreview)
        colorPicker = findViewById(R.id.colorPicker)
        titleInput = findViewById(R.id.subjectTitle)
        descInput = findViewById(R.id.description)
        btnAdd = findViewById(R.id.btnAdd)
        coverBtn = findViewById(R.id.addcoverImageBtn)

        var back = findViewById<ImageView>(R.id.backbtn)
        back.setOnClickListener {
            finish()
        }


        handleCoverImagePick()
        handleColorPicker()
        handleSubmit()
    }

    // ----------------------------------------------------------
    // image picker
    // ----------------------------------------------------------
    private fun handleCoverImagePick() {
        coverBtn.setOnClickListener {

            // if color was selected → remove it
            if (selectedColor != null) {
                selectedColor = null
                clearColorHighlights()
            }

            pickImage.launch("image/*")
        }
    }

    // ----------------------------------------------------------
    // color picker logic
    // ----------------------------------------------------------
    private fun handleColorPicker() {
        for (i in 0 until colorPicker.childCount) {
            val view = colorPicker.getChildAt(i)

            view.setOnClickListener {

                // if image was selected → clear image
                if (selectedImageBase64 != null) {
                    selectedImageBase64 = null
                    coverPreview.setImageResource(R.drawable.galleryicon)
                    coverBtn.background = ContextCompat.getDrawable(this, R.drawable.cover_neutral_outline)
                }

                // set selected color
                selectedColor = when (view.id) {
                    R.id.coralCover -> "#E46B6B"
                    R.id.lightcoralCover -> "#F08787"
                    R.id.peachCover -> "#FFC7A7"
                    R.id.lightpeachCover -> "#FFF1D7"
                    R.id.neonyellowCover -> "#F8FAB4"
                    R.id.blueCover -> "#7A7AA2"
                    R.id.navyCover -> "#222230"
                    else -> null
                }

                selectedImageBase64 = null

                highlightSelectedColor(view)
            }
        }
    }

    // ----------------------------------------------------------
    // highlight selected color
    // ----------------------------------------------------------
    private fun highlightSelectedColor(selectedView: View) {
        for (i in 0 until colorPicker.childCount) {
            val v = colorPicker.getChildAt(i)
            v.background = ContextCompat.getDrawable(this, R.drawable.color_circle)
        }

        // highlight clicked
        selectedView.background = ContextCompat.getDrawable(this, R.drawable.color_circle_selected)

        // indicate image is not selected
        coverBtn.background = ContextCompat.getDrawable(this, R.drawable.cover_neutral_outline)
    }

    private fun clearColorHighlights() {
        for (i in 0 until colorPicker.childCount) {
            val v = colorPicker.getChildAt(i)
            v.background = ContextCompat.getDrawable(this, R.drawable.color_circle)
        }
    }

    // ----------------------------------------------------------
    // submit form
    // ----------------------------------------------------------
    private fun handleSubmit() {
        btnAdd.setOnClickListener {

            val userId = SessionManager(this).getUserId()?.toInt() ?: return@setOnClickListener
            val title = titleInput.text.toString().trim()
            val desc = descInput.text.toString().trim()
            val dateAdded = System.currentTimeMillis()

            // title required
            if (title.isEmpty()) {
                Toast.makeText(this, "Enter subject title.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // image or color required
            if (selectedImageBase64 == null && selectedColor == null) {
                Toast.makeText(this, "Select a cover image or a color", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = BaseURL.BASE_URL + "addsubject.php"

            val request = object : StringRequest(Method.POST, url,
                { response ->
                    val json = JSONObject(response)
                    if (json.optBoolean("success")) {
                        Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show()
                        finish()  // finish activity only after success
                    } else {
                        Toast.makeText(this, json.optString("error", "Unknown error"), Toast.LENGTH_SHORT).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val map = HashMap<String, String>()
                    map["user_id"] = userId.toString()
                    map["title"] = title
                    map["description"] = desc
                    map["material_count"] = "0"
                    map["date_added"] = dateAdded.toString()

                    if (selectedImageBase64 != null) {
                        map["cover_type"] = "image"
                        map["cover_value"] = selectedImageBase64!!
                    } else if (selectedColor != null) {
                        map["cover_type"] = "color"
                        map["cover_value"] = selectedColor!!
                    }

                    return map
                }
            }


            Volley.newRequestQueue(this).add(request)
        }
    }

}
