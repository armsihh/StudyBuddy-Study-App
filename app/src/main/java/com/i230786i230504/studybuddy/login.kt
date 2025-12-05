package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.messaging.FirebaseMessaging
import org.json.JSONObject

class login : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val signUpText = findViewById<TextView>(R.id.signUpText)

        signUpText.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        loginButton.setOnClickListener {
            val e = email.text.toString().trim()
            val p = password.text.toString().trim()

            if (e.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                Toast.makeText(this, "Invalid email format!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val url = BaseURL.BASE_URL + "login.php"

            val request = object : StringRequest(
                Request.Method.POST, url,
                { response ->
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {
                        val userId = json.getString("user_id")
                        val profilePicPath = json.optString("profile_pic", "")

                        // Save session locally
                        sessionManager.saveUser(e, userId, profilePicPath)

                        // 🔥 Fetch and send FCM token to server
                        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val fcmToken = task.result ?: return@addOnCompleteListener
                                sendFCMTokenToServer(userId, fcmToken)
                            }
                        }

                        Toast.makeText(this, "Login successful!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, home::class.java))
                        finish()

                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Network Error: ${error.message}", Toast.LENGTH_LONG).show()
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    return hashMapOf(
                        "email" to e,
                        "password" to p
                    )
                }
            }

            Volley.newRequestQueue(this).add(request)
        }
    }

    private fun sendFCMTokenToServer(userId: String, token: String) {
        val url = BaseURL.BASE_URL + "update_fcm_token.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { /* Success, no UI needed */ },
            { error -> error.printStackTrace() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId,
                    "fcm_token" to token
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
