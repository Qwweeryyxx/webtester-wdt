package com.AkiQwer.postgetmen.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.AkiQwer.postgetmen.MainActivity
import com.AkiQwer.postgetmen.R

object NotificationHelper {

    const val CHANNEL_PING = "channel_ping"
    const val CHANNEL_REQUEST = "channel_request"

    fun createChannels(context: Context) {
        val manager = ContextCompat.getSystemService(context, NotificationManager::class.java)
            ?: return

        val pingChannel = NotificationChannel(
            CHANNEL_PING,
            context.getString(R.string.channel_ping_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.channel_ping_desc)
        }

        val requestChannel = NotificationChannel(
            CHANNEL_REQUEST,
            context.getString(R.string.channel_request_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = context.getString(R.string.channel_request_desc)
        }

        manager.createNotificationChannel(pingChannel)
        manager.createNotificationChannel(requestChannel)
    }

    fun showPingFailure(context: Context, url: String, reason: String) {
        val manager = ContextCompat.getSystemService(context, NotificationManager::class.java)
            ?: return

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_PING)
            .setSmallIcon(android.R.drawable.stat_notify_error)
            .setContentTitle(context.getString(R.string.ping_failed_title))
            .setContentText(url)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$url\n\n$reason")
            )
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(url.hashCode(), notif)
    }

    fun showScheduledRequestResult(
        context: Context,
        url: String,
        method: String,
        statusCode: Int?,
        ok: Boolean
    ) {
        val manager = ContextCompat.getSystemService(context, NotificationManager::class.java)
            ?: return

        val title = if (ok) {
            context.getString(R.string.scheduled_ok_title)
        } else {
            context.getString(R.string.scheduled_fail_title)
        }
        val body = "$method $url -> ${statusCode ?: "—"}"

        val notif = NotificationCompat.Builder(context, CHANNEL_REQUEST)
            .setSmallIcon(
                if (ok) android.R.drawable.stat_notify_chat
                else android.R.drawable.stat_notify_error
            )
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setPriority(
                if (ok) NotificationCompat.PRIORITY_LOW
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .build()

        manager.notify(("req-" + url + method).hashCode(), notif)
    }
}
