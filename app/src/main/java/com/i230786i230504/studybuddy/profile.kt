package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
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
import com.squareup.picasso.Picasso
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

        findViewById<ImageView>(R.id.backbtn).setOnClickListener { finish() }

        val logoutpopupbtn = findViewById<LinearLayout>(R.id.logoutpopup)
        val logout = findViewById<RelativeLayout>(R.id.logoutBtn)
        logout.setOnClickListener {
            logoutpopupbtn.visibility = LinearLayout.VISIBLE
            val yesBtn = findViewById<TextView>(R.id.yesBtn)
            val noBtn = findViewById<TextView>(R.id.noBtn)

            yesBtn.setOnClickListener {
                sessionManager.logout() // clear session
                val intent = Intent(this, login::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }

            noBtn.setOnClickListener {
                logoutpopupbtn.visibility = LinearLayout.GONE
            }

        }

        findViewById<LinearLayout>(R.id.btnEditProfile).setOnClickListener {
            startActivity(Intent(this, editprofile::class.java))
        }

        findViewById<LinearLayout>(R.id.btnViewAnalytics).setOnClickListener {
            startActivity(Intent(this, analytics::class.java))
        }

        findViewById<RelativeLayout>(R.id.acctSettings).setOnClickListener {
            startActivity(Intent(this, accountsettings::class.java))
        }

        findViewById<ImageView>(R.id.tasksBtn).setOnClickListener {
            startActivity(Intent(this, taskspage::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.studysessionBtn).setOnClickListener {
            startActivity(Intent(this, studysessions::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.calendarBtn).setOnClickListener {
            startActivity(Intent(this, calender::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.notifsBtn).setOnClickListener {
            startActivity(Intent(this, notifspage::class.java))
            finish()
        }

        findViewById<ImageView>(R.id.homeBtn).setOnClickListener {
            startActivity(Intent(this, home::class.java))
            finish()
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

                    greeting.text = "Hey, $first."
                    name.text = "$first $last"
                    email.text = emailStr

                    // Load profile pic from session first
                    val sessionPfp = sessionManager.getProfilePic()
                    if (!sessionPfp.isNullOrEmpty()) {
                        loadProfilePictureFromPath(sessionPfp)
                    } else {
                        // fallback to API path if session empty
                        val profilePicFromApi = user.optString("profile_pic", "")
                        loadProfilePictureFromPath(profilePicFromApi)
                    }

                    loadEducation(obj)

                } catch (e: Exception) {
                    Log.e(TAG, "JSON Error: ${e.message}")
                    Toast.makeText(this, "Failed to parse profile data", Toast.LENGTH_SHORT).show()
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
    //            PROFILE PICTURE WITH PICASSO
    // ------------------------------------------------
    private fun loadProfilePictureFromPath(path: String) {
        if (path.isEmpty()) {
            pfp.setImageResource(R.drawable.coraldino)
            return
        }

        try {
            Picasso.get()
                .load(BaseURL.BASE_URL + path) // full URL to uploads/profilepics
                .placeholder(R.drawable.coraldino)
                .error(R.drawable.coraldino)
                .into(pfp)
        } catch (e: Exception) {
            Log.e(TAG, "Picasso load error: ${e.message}")
            pfp.setImageResource(R.drawable.coraldino)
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

        eduinfo.text = if (level.isBlank() || program.isBlank() || institute.isBlank()) {
            "Education info incomplete"
        } else {
            "$level $program @ $institute"
        }
    }

    override fun onResume() {
        super.onResume()
        loadUserData()

    }
}
