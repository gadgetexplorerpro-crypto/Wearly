package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.WearlyDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class WearlyNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val title = intent.getStringExtra(KEY_TITLE) ?: "Wearly Outfit Reminder"
        val message = intent.getStringExtra(KEY_MESSAGE) ?: "Check your planned outfit for today."
        val reminderType = intent.getStringExtra(KEY_TYPE) ?: "TOMORROW_OUTFIT"

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = WearlyDatabase.getInstance(context.applicationContext)
                val prefs = db.wearlyDao().getAppPreferencesOnce()

                val shouldSend = when (reminderType) {
                    "TOMORROW_OUTFIT" -> prefs?.notifyTomorrowOutfit ?: true
                    "UPCOMING_EVENT" -> prefs?.notifyUpcomingEvents ?: true
                    "PACKING" -> prefs?.notifyPacking ?: true
                    "WISHLIST" -> prefs?.notifyWishlist ?: false
                    "WARDROBE_ORG" -> prefs?.notifyWardrobeOrganization ?: true
                    else -> true
                }

                if (shouldSend) {
                    WearlyNotificationHelper.postNotification(
                        context = context.applicationContext,
                        title = title,
                        message = message,
                        notificationId = (System.currentTimeMillis() % 100000).toInt()
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val KEY_TITLE = "reminder_title"
        const val KEY_MESSAGE = "reminder_message"
        const val KEY_TYPE = "reminder_type"
    }
}

object WearlyNotificationHelper {

    const val CHANNEL_ID = "wearly_style_reminders"

    fun ensureChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Wearly Outfit & Wardrobe Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Scheduled outfit plans, travel packing checklists, and wardrobe reminders."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun computeDelayMinutes(targetDateIso: String, targetTime: String): Long {
        return runCatching {
            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
            val targetDate = sdf.parse("$targetDateIso $targetTime") ?: return 1L
            val diffMillis = targetDate.time - System.currentTimeMillis()
            val mins = TimeUnit.MILLISECONDS.toMinutes(diffMillis)
            mins.coerceAtLeast(1L)
        }.getOrDefault(1L)
    }

    fun scheduleReminderWork(
        context: Context,
        uniqueTag: String,
        title: String,
        message: String,
        type: String,
        targetDateIso: String? = null,
        targetTime: String? = null,
        delayMinutes: Long = 1L
    ) {
        ensureChannelCreated(context)
        val computedDelay = if (!targetDateIso.isNullOrBlank() && !targetTime.isNullOrBlank()) {
            computeDelayMinutes(targetDateIso, targetTime)
        } else {
            delayMinutes.coerceAtLeast(1L)
        }
        val triggerAtMillis = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(computedDelay)
        val intent = Intent(context, WearlyNotificationReceiver::class.java).apply {
            action = "com.example.action.REMINDER_$uniqueTag"
            putExtra(WearlyNotificationReceiver.KEY_TITLE, title)
            putExtra(WearlyNotificationReceiver.KEY_MESSAGE, message)
            putExtra(WearlyNotificationReceiver.KEY_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            uniqueTag.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    fun cancelReminderWork(context: Context, uniqueTag: String) {
        val intent = Intent(context, WearlyNotificationReceiver::class.java).apply {
            action = "com.example.action.REMINDER_$uniqueTag"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            uniqueTag.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun postNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = 1001
    ) {
        ensureChannelCreated(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
