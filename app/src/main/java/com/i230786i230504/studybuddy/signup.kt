package com.i230786i230504.studybuddy

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.i230786i230504.studybuddy.BaseURL
import com.i230786i230504.studybuddy.SessionManager
import org.json.JSONObject

class signup : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        sessionManager = SessionManager(this)

        val firstName = findViewById<EditText>(R.id.firstNameInput)
        val lastName = findViewById<EditText>(R.id.lastNameInput)
        val email = findViewById<EditText>(R.id.emailInput)
        val dob = findViewById<EditText>(R.id.dobInput)
        val phone = findViewById<EditText>(R.id.phoneInput)
        val password = findViewById<EditText>(R.id.passwordInput)
        val signUpBtn = findViewById<Button>(R.id.signUpButton)

        signUpBtn.setOnClickListener {

            val f = firstName.text.toString().trim()
            val l = lastName.text.toString().trim()
            val e = email.text.toString().trim()
            val d = dob.text.toString().trim()
            val p = phone.text.toString().trim()
            val pass = password.text.toString().trim()

            // ---------- VALIDATION ----------
            if (f.isEmpty() || l.isEmpty() || e.isEmpty() || d.isEmpty() || p.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Optional: Email format check
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                Toast.makeText(this, "Enter a valid email!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Optional: Phone number check
            if (p.length < 10) {
                Toast.makeText(this, "Phone number too short!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Optional: Password strength
            if (pass.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ---------- IF VALID, EXECUTE VOLLEY REQUEST ----------
            val url = BaseURL.BASE_URL + "signup.php"

            val request = object : StringRequest(
                Request.Method.POST, url,
                { response ->
                    val json = JSONObject(response)
                    val status = json.getString("status")

                    if (status == "success") {
                        sessionManager.saveUser(e)
                        Toast.makeText(this, "Registered Successfully!", Toast.LENGTH_LONG).show()
                        val intent = Intent(this, home::class.java)
                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(this, json.getString("message"), Toast.LENGTH_LONG).show()
                    }
                },
                { error ->
                    Toast.makeText(this, "Network Error: ${error.message}", Toast.LENGTH_LONG).show()
                    Log.e("Volley Error", error.toString())
                }
            ) {
                override fun getParams(): MutableMap<String, String> {
                    val params = HashMap<String, String>()
                    params["first_name"] = f
                    params["last_name"] = l
                    params["email"] = e
                    params["dob"] = d
                    params["phone"] = p
                    params["password"] = pass
                    return params
                }
            }

            Volley.newRequestQueue(this).add(request)
        }

    }
}
