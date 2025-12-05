package com.i230786i230504.studybuddy

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.ImageView
import android.widget.LinearLayout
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

    private lateinit var pfp: de.hdodenhof.circleimageview.CircleImageView
    private lateinit var name: TextView
    private lateinit var email: TextView
    private lateinit var eduinfo: TextView
    private lateinit var greeting: TextView

    private lateinit var sessionManager: SessionManager
    private var userId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        sessionManager = SessionManager(this)
        userId = sessionManager.getUserId()

        pfp = findViewById(R.id.profileImage)
        name = findViewById(R.id.profileName)
        email = findViewById(R.id.profileEmail)
        eduinfo = findViewById(R.id.profileInfo)
        greeting = findViewById(R.id.greetingText)

        val backbtn = findViewById<ImageView>(R.id.backbtn)
        backbtn.setOnClickListener { finish() }

        val logout = findViewById<RelativeLayout>(R.id.logoutBtn)
        logout.setOnClickListener {
            sessionManager.logout()
            startActivity(Intent(this, login::class.java))
            finish()
        }

        findViewById<LinearLayout>(R.id.btnEditProfile).setOnClickListener {
            startActivity(Intent(this, editprofile::class.java))
        }

        findViewById<LinearLayout>(R.id.btnViewAnalytics).setOnClickListener {
            startActivity(Intent(this, analytics::class.java))
        }

        val accsettings= findViewById<RelativeLayout>(R.id.acctSettings)
        accsettings.setOnClickListener {
            startActivity(Intent(this, accountsettings::class.java))
        }

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        loadUserData()
    }

    // ------------------------------------------------
    //                LOAD USER PROFILE
    // ------------------------------------------------
    private fun loadUserData() {
        val url = BaseURL.BASE_URL + "get_user_profile.php"

        val req = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.d(TAG, "API Response: $response")
                try {
                    val obj = JSONObject(response)

                    if (obj.getString("status") != "success") {
                        Toast.makeText(this, "Failed to load profile", Toast.LENGTH_SHORT).show()
                    }

                    val user = obj.getJSONObject("user")
                    val first = user.getString("first_name")
                    val last = user.getString("last_name")
                    val emailStr = user.getString("email")
                    var profilePic = user.optString("profile_pic", "")

                    greeting.text = "Hey, $first."
                    name.text = "$first $last"
                    email.text = emailStr

                    loadProfilePicture(profilePic)
                    loadEducation(obj)

                } catch (e: Exception) {
                    Log.e(TAG, "JSON Error: ${e.message}")
                }
            },
            { error ->
                Log.e(TAG, "Volley error: ${error.message}")
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> =
                hashMapOf("user_id" to userId!!)
        }

        Volley.newRequestQueue(this).add(req)
    }

    // ------------------------------------------------
    //            PROFILE PICTURE DECODING
    // ------------------------------------------------
    private fun loadProfilePicture(base64Str: String) {
        if (base64Str.isEmpty()) {
            pfp.setImageResource(R.drawable.coraldino)
            return
        }

        try {
            val cleaned = base64Str.substringAfter(",")
            val bytes = Base64.decode(cleaned, Base64.DEFAULT)

            val bitmap = safeDecodeBitmap(bytes)
            if (bitmap != null) pfp.setImageBitmap(bitmap)
            else pfp.setImageResource(R.drawable.coraldino)

        } catch (e: Exception) {
            Log.e(TAG, "Decode error: ${e.message}")
            pfp.setImageResource(R.drawable.coraldino)
        }
    }

    private fun safeDecodeBitmap(bytes: ByteArray): Bitmap? {
        return try {
            val opts = BitmapFactory.Options()
            opts.inSampleSize = calculateSampleSize(bytes)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        } catch (e: Exception) {
            Log.e(TAG, "Bitmap error: ${e.message}")
            null
        }
    }

    private fun calculateSampleSize(bytes: ByteArray): Int {
        return when {
            bytes.size > 1_000_000 -> 4
            bytes.size > 500_000 -> 2
            else -> 1
        }
    }

    // ------------------------------------------------
    //              EDUCATION INFO HANDLER
    // ------------------------------------------------
    private fun loadEducation(obj: JSONObject) {
        val eduArray = obj.getJSONArray("education")

        if (eduArray.length() == 0) {
            eduinfo.text = "Education info incomplete"
            return
        }

        val e = eduArray.getJSONObject(0)
        val level = e.getString("level")
        val program = e.getString("program")
        val institute = e.getString("institute")

        // If any field is empty → incomplete
        if (level.isBlank() || program.isBlank() || institute.isBlank()) {
            eduinfo.text = "Education info incomplete"
        } else {
            eduinfo.text = "$level in $program\n$institute"
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()
    }
}
