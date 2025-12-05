package com.i230786i230504.studybuddy

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class profile : AppCompatActivity() {

    private val TAG = "PROFILECHECK"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val pfp = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.profileImage)
        val name = findViewById<TextView>(R.id.profileName)
        val email = findViewById<TextView>(R.id.profileEmail)
        val eduinfo = findViewById<TextView>(R.id.profileInfo)
        val backbtn = findViewById<ImageView>(R.id.backbtn)
        val logout = findViewById<RelativeLayout>(R.id.logoutBtn)
        logout.setOnClickListener {
            SessionManager(this).logout()
            startActivity(Intent(this, login::class.java))
            finish()
        }



        val sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId() ?: run {
            Log.e(TAG, "User ID not found in session")
            return
        }

        Log.d(TAG, "Fetching profile for user ID: $userId")
        backbtn.setOnClickListener { finish() }

        val url = BaseURL.BASE_URL + "get_user_profile.php"
        val req = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d(TAG, "API Response: $response")

                try {
                    val obj = JSONObject(response)

                    if (obj.getString("status") != "success") {
                        Log.e(TAG, "API returned failure")
                        Toast.makeText(this, "Error fetching profile", Toast.LENGTH_SHORT).show()
                    }

                    val user = obj.getJSONObject("user")
                    val first = user.getString("first_name")
                    val last = user.getString("last_name")
                    val emailStr = user.getString("email")
                    var profilePic = user.optString("profile_pic", "")

                    var greeting = findViewById<TextView>(R.id.greetingText)
                    greeting.text = "Hey, $first."


                    name.text = "$first $last"
                    email.text = emailStr

                    Log.d(TAG, "Profile pic raw length: ${profilePic.length}")

                    // ----- BASE64 FIX -----
                    if (profilePic.isNotEmpty()) {
                        try {
                            // remove prefix if exists
                            profilePic = profilePic.substringAfter(",", profilePic)
                            Log.d(TAG, "Cleaned base64 length: ${profilePic.length}")

                            val bytes = Base64.decode(profilePic, Base64.DEFAULT)
                            Log.d(TAG, "Decoded bytes: ${bytes.size}")

                            val bitmap = safeDecodeBitmap(bytes)
                            if (bitmap != null) {
                                pfp.setImageBitmap(bitmap)
                                Log.d(TAG, "Bitmap set successfully")
                            } else {
                                Log.e(TAG, "Bitmap decode returned null")
                                pfp.setImageResource(R.drawable.coraldino)
                            }

                        } catch (e: Exception) {
                            Log.e(TAG, "Decode Exception: ${e.message}")
                            pfp.setImageResource(R.drawable.coraldino)
                        }
                    } else {
                        Log.d(TAG, "No profile picture, using fallback")
                        pfp.setImageResource(R.drawable.coraldino)
                    }

                    // EDUCATION
                    val eduArray = obj.getJSONArray("education")
                    if (eduArray.length() > 0) {
                        val e = eduArray.getJSONObject(0)
                        val level = e.getString("level")
                        val program = e.getString("program")
                        val institute = e.getString("institute")
                        eduinfo.text = "$level in $program\n$institute"
                    } else {
                        eduinfo.text = "No education info"
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "JSON Error: ${e.message}")
                    Toast.makeText(this, "Parsing error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e(TAG, "Volley error: ${error.message}")
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> =
                hashMapOf("user_id" to userId)
        }

        Volley.newRequestQueue(this).add(req)
    }


    // ---- SAFE BITMAP DECODER ----
    private fun safeDecodeBitmap(bytes: ByteArray): Bitmap? {
        return try {
            val opts = BitmapFactory.Options()
            opts.inSampleSize = calculateSampleSize(bytes)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (e: Exception) {
            Log.e(TAG, "Bitmap decode crash: ${e.message}")
            null
        }
    }

    private fun calculateSampleSize(bytes: ByteArray): Int {
        return if (bytes.size > 1024 * 1024) 4   // > 1MB = scale 4x
        else if (bytes.size > 500_000) 2        // > 500KB = scale 2x
        else 1
    }
}
