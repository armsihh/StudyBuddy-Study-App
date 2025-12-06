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

class updatepassword : AppCompatActivity() {

    private lateinit var currentPass: EditText
    private lateinit var newPass: EditText
    private lateinit var confirmPass: EditText
    private lateinit var updateBtn: Button
    private lateinit var backBtn: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_updatepassword)

        currentPass = findViewById(R.id.currentpass)
        newPass = findViewById(R.id.newpass)
        confirmPass = findViewById(R.id.confirmpass)
        updateBtn = findViewById(R.id.updatepasswordBtn) // Button ID in XML
        backBtn = findViewById(R.id.backbtn)

        backBtn.setOnClickListener {
            finish()
        }

        updateBtn.setOnClickListener {
            updatePassword()
        }
    }

    private fun updatePassword() {
        val current = currentPass.text.toString().trim()
        val newP = newPass.text.toString().trim()
        val confirm = confirmPass.text.toString().trim()

        if (current.isEmpty() || newP.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
            return
        }

        if (newP != confirm) {
            Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show()
            return
        }

        val userId = SessionManager(this).getUserId()?.toInt() ?: return
        val url = BaseURL.BASE_URL + "update_password.php"

        val request = object : StringRequest(
            Request.Method.POST, url,
            { response ->
                try {
                    val json = JSONObject(response)
                    Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()

                    if (json.getString("status") == "success") {
                        finish() // close activity on success
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error parsing response", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                error.printStackTrace()
                Toast.makeText(this, "Network error: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return mutableMapOf(
                    "user_id" to userId.toString(),
                    "current_password" to current,
                    "new_password" to newP
                )
            }
        }

        Volley.newRequestQueue(this).add(request)
    }
}
