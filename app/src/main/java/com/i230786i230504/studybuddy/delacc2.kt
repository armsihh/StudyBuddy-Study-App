package com.i230786i230504.studybuddy

import android.app.AlertDialog
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class delacc2 : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delacc2)

        sessionManager = SessionManager(this)

        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val deleteBtn = findViewById<Button>(R.id.deleteaccountbtn)
        val backBtn = findViewById<ImageView>(R.id.backArrow)

        backBtn.setOnClickListener { finish() }

        deleteBtn.setOnClickListener {
            val password = passwordInput.text.toString().trim()
            val userId = sessionManager.getUserId() ?: ""

            if (password.isEmpty()) {
                Toast.makeText(this, "Enter your password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isNetworkAvailable()) {
                Toast.makeText(this, "Internet required!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            showDeletePopup(userId, password)
        }
    }

    private fun showDeletePopup(userId: String, password: String) {
        val dialogView = LayoutInflater.from(this)
            .inflate(R.layout.delacc_popup, null)

        val builder = AlertDialog.Builder(this)
        builder.setView(dialogView)
        val dialog = builder.create()
        dialog.setCancelable(false)

        val yesBtn = dialogView.findViewById<TextView>(R.id.yesBtn)
        val noBtn = dialogView.findViewById<TextView>(R.id.noBtn)

        yesBtn.setOnClickListener {
            dialog.dismiss()
            deleteAccount(userId, password)
        }

        noBtn.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun deleteAccount(userId: String, password: String) {

        Toast.makeText(this, "UID: $userId | PWD: $password", Toast.LENGTH_LONG).show()
        Log.e("ACCOUNT_DELETE_DATA", "UID=$userId, PWD=$password")

        Toast.makeText(this, "Sending request…", Toast.LENGTH_SHORT).show()
        val url = BaseURL.BASE_URL + "delete_account.php"
        Log.d("DELETE_REQUEST_URL", url)
        Log.d("DELETE_DATA", "UserID: $userId | Password: $password")

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                Log.e("SERVER_RAW", "RAW -> $response")
                Log.d("DELETE_RESPONSE", response)
                Toast.makeText(this, "Response: $response", Toast.LENGTH_LONG).show()

                try {
                    val cleanResponse = response.trim()

                    if (!cleanResponse.startsWith("{")) {
                        Log.e("BAD_RESPONSE", cleanResponse)
                        Toast.makeText(this, "Invalid server response!", Toast.LENGTH_LONG).show()
                        //return@StringRequest
                    }

                    val json = JSONObject(cleanResponse)
                    val status = json.optString("status", "no_status")

                    Toast.makeText(this, "Status: $status", Toast.LENGTH_SHORT).show()

                    when (status) {
                        "success" -> {
                            Toast.makeText(this, "Logout & redirect…", Toast.LENGTH_SHORT).show()
                            sessionManager.logout()

                            val i = Intent(this, login::class.java)
                            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(i)
                        }
                        "invalid" -> {
                            Toast.makeText(this, "Incorrect Password!", Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            Toast.makeText(this, "Delete Failed! ($status)", Toast.LENGTH_LONG).show()
                        }
                    }

                } catch (e: Exception) {
                    Log.e("JSON_ERROR", "Parsing failed -> ${e.message}")
                    Toast.makeText(this, "Server sent invalid JSON!", Toast.LENGTH_LONG).show()
                }

            },
            { error ->
                Log.e("DELETE_ERROR", error.toString())
                Toast.makeText(this, "Server Error: ${error.message}", Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return hashMapOf(
                    "user_id" to userId,
                    "password" to password
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }


    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetworkInfo
        return active != null && active.isConnected
    }
}
