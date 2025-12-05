package com.i230786i230504.studybuddy

import android.content.Intent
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
import java.io.InputStream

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

        // Open gallery picker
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

            if (f.isEmpty() || l.isEmpty() || e.isEmpty()
                || d.isEmpty() || p.isEmpty() || pass.isEmpty() || encodedImage == null
            ) {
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
            if (imageUri != null) {
                try {
                    profilePic.setImageURI(imageUri)
                    val inputStream: InputStream? = contentResolver.openInputStream(imageUri)
                    val bytes = inputStream?.readBytes()

                    if (bytes != null) {
                        // Encode image as Base64 for sending to server
                        encodedImage = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    }

                } catch (e: Exception) {
                    Log.e("IMAGE_ERROR", e.toString())
                }
            }
        }
    }

    private fun registerUser(
        first: String, last: String, email: String,
        dob: String, phone: String, password: String
    ) {
        val url = BaseURL.BASE_URL + "signup.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {

                        val userId = json.optString("user_id", "")
                        val profilePicPath = json.optString("profile_pic", "")

                        // Save session with profile pic path
                        sessionManager.saveUser(email, userId, profilePicPath)

                        Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, home::class.java))
                        finish()

                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Log.e("SIGNUP_ERROR", e.toString())
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "Network Error: ${error.message}", Toast.LENGTH_SHORT).show()
                Log.e("SIGNUP_VOLLEY", error.toString())
            }) {

            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["first_name"] = first
                params["last_name"] = last
                params["email"] = email
                params["dob"] = dob
                params["phone"] = phone
                params["password"] = password
                params["profile_pic"] = encodedImage ?: ""  // send Base64 if selected, else empty
                return params
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
