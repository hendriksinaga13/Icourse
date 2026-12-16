package com.example.notifications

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
import com.example.data.remote.AssignmentDoc
import com.example.data.remote.BookingDoc

private const val CHANNEL_ID = "icourse_reminders"
private const val EXTRA_TITLE = "extra_title"
private const val EXTRA_BODY = "extra_body"
private const val EXTRA_NOTIF_ID = "extra_notif_id"

class IcourseReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Pengingat iCourse"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: "Ada jadwal belajar atau tugas yang menanti!"
        val notifId = intent?.getIntExtra(EXTRA_NOTIF_ID, 1001) ?: 1001
        IcourseReminderScheduler.showNotificationNow(context, notifId, title, body)
    }
}

object IcourseReminderScheduler {

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Jadwal & Tugas iCourse",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat kelas Online/Offline dan tugas belajar anak."
            }
            manager?.createNotificationChannel(channel)
        }
    }

    fun showNotificationNow(context: Context, notifId: Int, title: String, body: String) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    fun scheduleBookingReminders(context: Context, booking: BookingDoc) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val now = System.currentTimeMillis()
        val modeLabel = if (booking.deliveryMode == "OFFLINE") {
            "Tatap Muka (${booking.locationName.ifBlank { "Lokasi iCourse" }})"
        } else {
            "Kelas Online (${booking.meetingProvider})"
        }

        if (booking.reminderH1Scheduled) {
            val h1Time = booking.startEpochMs - 24L * 60L * 60L * 1000L
            if (h1Time > now) {
                scheduleInexactAlarm(
                    context = context,
                    requestCode = ("h1_${booking.id}").hashCode(),
                    triggerAtMs = h1Time,
                    title = "Pengingat Kelas Besok: ${booking.sessionTitle}",
                    body = "Untuk ${booking.childNickname} bersama ${booking.teacherName} • $modeLabel."
                )
            }
        }

        if (booking.reminder1hScheduled) {
            val oneHourTime = booking.startEpochMs - 60L * 60L * 1000L
            if (oneHourTime > now) {
                scheduleInexactAlarm(
                    context = context,
                    requestCode = ("1h_${booking.id}").hashCode(),
                    triggerAtMs = oneHourTime,
                    title = "1 Jam Lagi Kelas Dimulai!",
                    body = "${booking.sessionTitle} (${booking.childNickname}) • $modeLabel."
                )
            }
        }
    }

    fun scheduleAssignmentReminder(context: Context, assignment: AssignmentDoc) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val now = System.currentTimeMillis()
        val triggerMs = (assignment.dueEpochMs - 2L * 60L * 60L * 1000L).coerceAtLeast(now + 10_000L)
        if (assignment.dueEpochMs > now) {
            scheduleInexactAlarm(
                context = context,
                requestCode = ("task_${assignment.id}").hashCode(),
                triggerAtMs = triggerMs,
                title = "Pengingat Tugas: ${assignment.title}",
                body = "Dari ${assignment.teacherName}: ${assignment.description.take(110)}"
            )
        }
    }

    private fun scheduleInexactAlarm(
        context: Context,
        requestCode: Int,
        triggerAtMs: Long,
        title: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, IcourseReminderReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIF_ID, requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }
}
