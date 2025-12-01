package com.i230786i230504.studybuddy

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val PREF_NAME = "studybuddy_session"
    private val KEY_EMAIL = "email"

    private val sharedPref: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun saveUser(email: String) {
        val editor = sharedPref.edit()
        editor.putString(KEY_EMAIL, email)
        editor.apply()
    }

    fun getUser(): String? {
        return sharedPref.getString(KEY_EMAIL, null)
    }

    fun logout() {
        sharedPref.edit().clear().apply()
    }
}
