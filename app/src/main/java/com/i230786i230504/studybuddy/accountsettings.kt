package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class accountsettings : AppCompatActivity() {

    private lateinit var name: TextView
    private lateinit var email: TextView
    private lateinit var subtitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_accountsettings)

        val back = findViewById<ImageView>(R.id.backbtn)
        back.setOnClickListener { finish() }

        name = findViewById(R.id.tvName)
        email = findViewById(R.id.tvEmail)
        subtitle = findViewById(R.id.tvSubtitle)

        val updatephonebtn = findViewById<LinearLayout>(R.id.btnUpdatePhone)
        val updateemailbtn = findViewById<LinearLayout>(R.id.btnUpdateEmail)
        val updatepasswordbtn = findViewById<LinearLayout>(R.id.btnUpdatePassword)

        updatephonebtn.setOnClickListener {
            startActivity(Intent(this, updatephone::class.java))
        }
        updateemailbtn.setOnClickListener {
            startActivity(Intent(this, updatemail::class.java))
        }
        updatepasswordbtn.setOnClickListener {
            startActivity(Intent(this, updatepassword::class.java))
        }

        fetchUserData()
    }

    private fun fetchUserData() {
        val userId = SessionManager(this).getUserId() ?: return
        val url = BaseURL.BASE_URL + "get_user_profile.php" // replace with your PHP file

        val request = object : StringRequest(
            Request.Method.POST,
            url,
            { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("status") == "success") {
                        val user = obj.getJSONObject("user")
                        val edu = obj.getJSONArray("education")

                        val firstName = user.getString("first_name")
                        val lastName = user.getString("last_name")
                        val userEmail = user.getString("email")

                        // Check education info
                        val eduText = if (edu.length() > 0) {
                            val eduObj = edu.getJSONObject(0)
                            val level = eduObj.optString("level", "").trim()
                            val program = eduObj.optString("program", "").trim()
                            val institute = eduObj.optString("institute", "").trim()

                            if (level.isNotEmpty() && program.isNotEmpty() && institute.isNotEmpty()) {
                                "$level $program @ $institute"
                            } else {
                                "Education information incomplete."
                            }
                        } else {
                            "Education information incomplete."
                        }

                        // set text
                        name.text = "$firstName $lastName"
                        email.text = userEmail
                        subtitle.text = eduText

                    } else {
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf("user_id" to userId)
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

}
