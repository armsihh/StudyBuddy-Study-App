package com.i230786i230504.studybuddy

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.squareup.picasso.Picasso
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream

class editprofile : AppCompatActivity() {

    private lateinit var fname: EditText
    private lateinit var lname: EditText
    private lateinit var level: EditText
    private lateinit var program: EditText
    private lateinit var institute: EditText
    private lateinit var changepfp: de.hdodenhof.circleimageview.CircleImageView
    private lateinit var updateBtn: Button

    private var selectedImageUri: Uri? = null
    private var sessionManager: SessionManager? = null

    private val PICK_IMAGE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editprofile)

        sessionManager = SessionManager(this)

        // UI
        fname = findViewById(R.id.fnamefield)
        lname = findViewById(R.id.lnamefield)
        level = findViewById(R.id.levelfield)
        program = findViewById(R.id.programfield)
        institute = findViewById(R.id.institutefield)
        changepfp = findViewById(R.id.changePfpBtn)
        updateBtn = findViewById(R.id.updateBtn)

        // Back button
        findViewById<ImageView>(R.id.backbtn).setOnClickListener { finish() }

        val userId = sessionManager?.getUserId()?.toInt() ?: return

        // Load user profile
        loadUserProfile(userId)

        // Pick image
        changepfp.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, PICK_IMAGE)
        }

        // Update profile
        updateBtn.setOnClickListener {
            updateUserProfile(userId)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            selectedImageUri = data.data
            selectedImageUri?.let { uri ->
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                if (bitmap != null) {
                    changepfp.setImageBitmap(bitmap)
                } else {
                    changepfp.setImageResource(R.drawable.mypfp)
                }
            }
        }
    }

    private fun loadUserProfile(userId: Int) {
        val url = BaseURL.BASE_URL + "get_user_profile.php"

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("status") == "success") {
                    val user = json.getJSONObject("user")
                    val edu = json.getJSONArray("education").getJSONObject(0)

                    fname.setText(user.getString("first_name"))
                    lname.setText(user.getString("last_name"))
                    level.setText(edu.getString("level"))
                    program.setText(edu.getString("program"))
                    institute.setText(edu.getString("institute"))

                    val profilePath = user.optString("profile_pic", "")
                    if (profilePath.isNotEmpty()) {
                        val fullUrl = BaseURL.BASE_URL + profilePath
                        Picasso.get()
                            .load(fullUrl)
                            .placeholder(R.drawable.mypfp)
                            .error(R.drawable.mypfp)
                            .into(changepfp)
                    } else {
                        changepfp.setImageResource(R.drawable.mypfp)
                    }

                } else {
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_LONG).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf("user_id" to userId.toString())
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun updateUserProfile(userId: Int) {
        val url = BaseURL.BASE_URL + "update_user_profile.php"

        val request = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    val message = json.getString("message")
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()

                    // If updated profile path is returned, update session manager
                    json.optString("profile_pic")?.let {
                        if (it.isNotEmpty()) sessionManager?.saveUser(
                            sessionManager?.getEmail() ?: "",
                            sessionManager?.getUserId() ?: "",
                            it
                        )
                    }

                    // Only finish activity after successful update
                    if (json.getString("status") == "success") {
                        finish()
                    }

                } catch (e: Exception) {
                    Toast.makeText(this, "Error parsing server response", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_LONG).show()
            }) {

            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["first_name"] = fname.text.toString()
                params["last_name"] = lname.text.toString()
                params["level"] = level.text.toString()
                params["program"] = program.text.toString()
                params["institute"] = institute.text.toString()

                // If new image selected, send Base64
                if (selectedImageUri != null) {
                    val inputStream = contentResolver.openInputStream(selectedImageUri!!)
                    val bytes = inputStream?.readBytes()
                    if (bytes != null) {
                        val encoded = Base64.encodeToString(bytes, Base64.DEFAULT)
                        params["profile_pic"] = encoded
                    }
                } else {
                    params["profile_pic"] = "" // keep old
                }
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }


}
