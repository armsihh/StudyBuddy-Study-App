package com.i230786i230504.studybuddy

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class updatemail : AppCompatActivity() {

    private lateinit var etCurrentEmail: EditText
    private lateinit var etNewEmail: EditText
    private lateinit var btnUpdateEmail: Button
    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_updatemail)

        // Views
        etCurrentEmail = findViewById(R.id.etCurrentPhone) // you can rename in XML to etCurrentEmail
        etNewEmail = findViewById(R.id.etNewPhone) // rename to etNewEmail
        btnUpdateEmail = findViewById(R.id.btnUpdatePhone) // rename to btnUpdateEmail
        backBtn = findViewById(R.id.backbtn)

        backBtn.setOnClickListener { finish() }

        // Load current email
        loadCurrentEmail()

        // Update button click
        btnUpdateEmail.setOnClickListener {
            updateEmail()
        }
    }

    private fun loadCurrentEmail() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "get_user_email.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {
                        val user = json.getJSONObject("user")
                        val currentEmail = user.getString("email")
                        etCurrentEmail.setText(currentEmail)
                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf("user_id" to (SessionManager(this@updatemail).getUserId() ?: ""))
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun updateEmail() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val newEmail = etNewEmail.text.toString().trim()

        if (newEmail.isEmpty()) {
            Toast.makeText(this, "Enter a new email", Toast.LENGTH_SHORT).show()
            return
        }

        val url = BaseURL.BASE_URL + "update_email.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    if (json.getString("status") == "success") {
                        /*etCurrentEmail.setText(newEmail)
                        etNewEmail.setText("")*/
                        finish()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Parse error", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Network error", Toast.LENGTH_SHORT).show()
            }) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "user_id" to userId.toString(),
                    "email" to newEmail
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
