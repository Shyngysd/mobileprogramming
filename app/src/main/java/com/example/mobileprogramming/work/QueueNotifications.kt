package com.example.mobileprogramming.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.mobileprogramming.data.model.Ticket

private const val CHANNEL_ID = "queue_updates"

fun createQueueNotificationChannel(context: Context) {
    val channel = NotificationChannel(
        CHANNEL_ID,
        "Queue updates",
        NotificationManager.IMPORTANCE_DEFAULT
    )
    channel.description = "Tells you when it is your turn"
    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(channel)
}

fun showYourTurnNotification(context: Context, ticket: Ticket) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("It's your turn!")
        .setContentText("Ticket #${ticket.number} at ${ticket.serviceName}")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(ticket.id, notification)
}
