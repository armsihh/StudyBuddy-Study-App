package com.i230786i230504.studybuddy

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val PREF_NAME = "studybuddy_session"
    private val KEY_EMAIL = "email"
    private val KEY_USER_ID = "user_id"
    private val KEY_PROFILE_PIC = "profile_pic"  // new key

    private val sharedPref: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    // Save email, userId and optional profile picture
    fun saveUser(email: String, userId: String, profilePic: String? = null) {
        val editor = sharedPref.edit()
        editor.putString(KEY_EMAIL, email)
        editor.putString(KEY_USER_ID, userId)
        if (profilePic != null) editor.putString(KEY_PROFILE_PIC, profilePic)
        editor.apply()
    }

    fun getEmail(): String? = sharedPref.getString(KEY_EMAIL, null)
    fun getUserId(): String? = sharedPref.getString(KEY_USER_ID, null)
    fun getProfilePic(): String? = sharedPref.getString(KEY_PROFILE_PIC, null) // new getter

    fun logout() {
        sharedPref.edit().clear().apply()
    }
}
