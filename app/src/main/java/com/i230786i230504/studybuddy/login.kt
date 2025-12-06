package com.i230786i230504.studybuddy

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.firebase.messaging.FirebaseMessaging
import org.json.JSONObject

class login : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var localDB: LocalDBHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)
        localDB = LocalDBHelper(this)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val signUpText = findViewById<TextView>(R.id.signUpText)

        signUpText.setOnClickListener {
            startActivity(Intent(this, signup::class.java))
        }

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim().lowercase()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isOnline()) {
                handleOfflineLogin(email, password)
            } else {
                handleOnlineLogin(email, password)
            }
        }
    }

    private fun handleOfflineLogin(email: String, password: String) {
        val valid = localDB.validateOfflineLogin(email, password)

        if (valid) {
            Toast.makeText(this, "Offline Login Successful!", Toast.LENGTH_SHORT).show()
            sessionManager.saveUser(email, "offline", null)
            startActivity(Intent(this, home::class.java))
            finish()
        } else {
            Toast.makeText(this, "Invalid Offline Credentials!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleOnlineLogin(email: String, password: String) {
        val url = BaseURL.BASE_URL + "login.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                val json = JSONObject(response)

                if (json.getString("status") == "success") {
                    val userId = json.getString("user_id")
                    val profilePicPath = json.optString("profile_pic", "")

                    sessionManager.saveUser(email, userId, profilePicPath)

                    // Store credentials for offline login
                    localDB.saveUserCredentials(userId, email, password)

                    // Send FCM Token to server
                    FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                        sendFCMTokenToServer(userId, token)
                    }

                    Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show()

                    startActivity(Intent(this, home::class.java))
                    finish()
                } else {
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                }
            },
            {
                Toast.makeText(this, "Network or Server Error!", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "email" to email,
                    "password" to password
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun sendFCMTokenToServer(userId: String, token: String) {
        val url = BaseURL.BASE_URL + "update_fcm_token.php"

        val req = object : StringRequest(Method.POST, url, {}, {
            // ignore failure for now
        }) {
            override fun getParams() = hashMapOf(
                "user_id" to userId,
                "fcm_token" to token
            )
        }

        Volley.newRequestQueue(this).add(req)
    }

    private fun isOnline(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val actNet = cm.getNetworkCapabilities(net) ?: return false
        return actNet.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || actNet.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }
}
