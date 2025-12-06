package com.i230786i230504.studybuddy

import android.app.AlertDialog
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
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
        val url = BaseURL.BASE_URL + "delete_account.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                val json = JSONObject(response)

                when (json.getString("status")) {
                    "success" -> {
                        sessionManager.logout()
                        Toast.makeText(this, "Account Deleted!", Toast.LENGTH_LONG).show()

                        val i = Intent(this, login::class.java)
                        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(i)
                        finish()
                    }
                    "invalid" -> Toast.makeText(this, "Incorrect Password!", Toast.LENGTH_SHORT).show()
                    else -> Toast.makeText(this, "Delete Failed!", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "Server Error", Toast.LENGTH_LONG).show()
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
