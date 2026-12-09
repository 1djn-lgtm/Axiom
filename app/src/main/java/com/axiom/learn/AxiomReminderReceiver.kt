package com.axiom.learn

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat

internal class AxiomReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val saved = context.getSharedPreferences("axiom_reminder", Context.MODE_PRIVATE)
            if (saved.getBoolean("enabled", false)) {
                AxiomReminderScheduler.schedule(
                    context,
                    saved.getInt("hour", 19),
                    saved.getInt("minute", 0),
                    saved.getString("language", "RU") ?: "RU"
                )
            }
            return
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(NotificationManager::class.java)
        val channelId = "axiom_daily_learning"
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(
                NotificationChannel(
                    channelId,
                    "Axiom daily practice",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Daily reminders to continue learning" }
            )
        }

        val language = intent.getStringExtra("language") ?: "RU"
        val title = when (language) {
            "EN" -> "A little progress today?"
            "ZH" -> "今天也来进步一点吧？"
            else -> "Продолжим открывать новое?"
        }
        val message = when (language) {
            "EN" -> "Finn and Nova are ready for a short maths and physics session."
            "ZH" -> "Finn 和 Nova 已准备好开始一小段数学与物理练习。"
            else -> "Финн и Нова ждут тебя на коротком уроке математики и физики."
        }

        val openApp = PendingIntent.getActivity(
            context, 4719, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(context, channelId)
        } else {
            Notification.Builder(context)
        }
        val notification = builder
            .setSmallIcon(R.drawable.ic_axiom_icon)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(Notification.BigTextStyle().bigText(message))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(4718, notification)
    }
}
