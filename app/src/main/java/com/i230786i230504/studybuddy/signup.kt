package com.i230786i230504.studybuddy

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class signup : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private val PICK_IMAGE = 1
    private var encodedImage: String? = null
    private lateinit var profilePic: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        sessionManager = SessionManager(this)

        profilePic = findViewById(R.id.profilePic)
        val firstName = findViewById<EditText>(R.id.firstNameInput)
        val lastName = findViewById<EditText>(R.id.lastNameInput)
        val email = findViewById<EditText>(R.id.emailInput)
        val dob = findViewById<EditText>(R.id.dobInput)
        val phone = findViewById<EditText>(R.id.phoneInput)
        val password = findViewById<EditText>(R.id.passwordInput)
        val signUpBtn = findViewById<Button>(R.id.signUpButton)

        // Pick image from gallery
        profilePic.setOnClickListener {
            val galleryIntent = Intent(Intent.ACTION_PICK)
            galleryIntent.type = "image/*"
            startActivityForResult(galleryIntent, PICK_IMAGE)
        }

        signUpBtn.setOnClickListener {
            val f = firstName.text.toString().trim()
            val l = lastName.text.toString().trim()
            val e = email.text.toString().trim()
            val d = dob.text.toString().trim()
            val p = phone.text.toString().trim()
            val pass = password.text.toString().trim()

            if (f.isEmpty() || l.isEmpty() || e.isEmpty() || d.isEmpty() || p.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerUser(f, l, e, d, p, pass)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK) {
            val imageUri: Uri? = data?.data
            profilePic.setImageURI(imageUri)

            val inputStream = contentResolver.openInputStream(imageUri!!)
            val imageBytes = inputStream!!.readBytes()

            encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT)
        }
    }

    private fun registerUser(
        f: String, l: String, e: String, d: String, p: String, pass: String
    ) {
        val url = BaseURL.BASE_URL + "signup.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                val json = JSONObject(response)
                if (json.getString("status") == "success") {
                    val userId = json.optString("user_id", "")
                    sessionManager.saveUser(e, userId)

                    Toast.makeText(this, " Registered Successfully!", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, home::class.java))
                    finish()
                } else {
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error: ${error.message}", Toast.LENGTH_SHORT).show()
                Log.e("VolleyError", error.toString())
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["first_name"] = f
                params["last_name"] = l
                params["email"] = e
                params["dob"] = d
                params["phone"] = p
                params["password"] = pass
                params["profile_pic"] = encodedImage ?: ""
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
