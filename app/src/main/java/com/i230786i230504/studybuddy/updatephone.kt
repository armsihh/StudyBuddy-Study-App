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

class updatephone : AppCompatActivity() {

    private lateinit var etCurrentPhone: EditText
    private lateinit var etNewPhone: EditText
    private lateinit var btnUpdatePhone: Button
    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_updatephone)

        // Views
        etCurrentPhone = findViewById(R.id.etCurrentPhone)
        etNewPhone = findViewById(R.id.etNewPhone)
        btnUpdatePhone = findViewById(R.id.btnUpdatePhone)
        backBtn = findViewById(R.id.backbtn)

        backBtn.setOnClickListener { finish() }

        // Load current phone number from server
        loadCurrentPhone()

        // Update button click
        btnUpdatePhone.setOnClickListener {
            updatePhoneNumber()
        }
    }

    private fun loadCurrentPhone() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "get_user_phone.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    if (json.getString("status") == "success") {
                        val user = json.getJSONObject("user")
                        val currentPhone = user.getString("phone")
                        etCurrentPhone.setText(currentPhone)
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
                return mutableMapOf("user_id" to userId.toString())
            }
        }

        Volley.newRequestQueue(this).add(request)
    }

    private fun updatePhoneNumber() {
        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val newPhone = etNewPhone.text.toString().trim()

        if (newPhone.isEmpty()) {
            Toast.makeText(this, "Enter a new phone number", Toast.LENGTH_SHORT).show()
            return
        }

        val url = BaseURL.BASE_URL + "update_phone.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_SHORT).show()
                    if (json.getString("status") == "success") {
                        /*// Update current phone EditText
                        etCurrentPhone.setText(newPhone)
                        etNewPhone.setText("")*/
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
                    "phone" to newPhone
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
