package com.i230786i230504.studybuddy

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val PREF_NAME = "studybuddy_session"
    private val KEY_EMAIL = "email"
    private val KEY_USER_ID = "user_id"

    private val sharedPref: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveUser(email: String, userId: String) {
        val editor = sharedPref.edit()
        editor.putString(KEY_EMAIL, email)
        editor.putString(KEY_USER_ID, userId)
        editor.apply()
    }

    fun getEmail(): String? = sharedPref.getString(KEY_EMAIL, null)
    fun getUserId(): String? = sharedPref.getString(KEY_USER_ID, null)

    fun logout() {
        sharedPref.edit().clear().apply()
    }
}
