package com.i230786i230504.studybuddy

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.android.volley.toolbox.StringRequest
import com.android.volley.Request
import com.android.volley.toolbox.Volley

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM_TOKEN", "New token: $token")
        sendTokenToServer(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
    }

    private fun sendTokenToServer(token: String) {

        val sessionManager = SessionManager(applicationContext)
        val userId = sessionManager.getUserId() ?: return

        val url = BaseURL.BASE_URL + "update_fcm_token.php"

        val request = object : StringRequest(
            Method.POST, url,
            {},
            { error -> error.printStackTrace() }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId
                params["fcm_token"] = token
                return params
            }
        }

        Volley.newRequestQueue(applicationContext).add(request)
    }
}
