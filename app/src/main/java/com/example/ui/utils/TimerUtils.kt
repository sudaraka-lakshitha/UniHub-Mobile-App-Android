package com.example.ui.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

fun getFileName(context: Context, uri: Uri): String {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/') ?: -1
        if (cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result ?: "Custom Track.mp3"
}

private var activeRingtone: android.media.Ringtone? = null

fun triggerAlarm(context: Context) {
    try {
        stopAlarm()
        var alarmUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
        if (alarmUri == null) {
            alarmUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
        }
        val ringtone = android.media.RingtoneManager.getRingtone(context, alarmUri)
        activeRingtone = ringtone
        ringtone?.play()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun stopAlarm() {
    try {
        if (activeRingtone != null && activeRingtone!!.isPlaying) {
            activeRingtone!!.stop()
        }
        activeRingtone = null
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@android.annotation.SuppressLint("MissingPermission")
fun showNotification(context: Context, title: String, message: String) {
    try {
        val channelId = "unihub_timer_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = android.app.NotificationChannel(
                channelId,
                "UniHub Timer Alerts",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for UniHub Focus Timers"
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        val builder = androidx.core.app.NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(androidx.core.app.NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            
        notificationManager.notify(1001, builder.build())
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
