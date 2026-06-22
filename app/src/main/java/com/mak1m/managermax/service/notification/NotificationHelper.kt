package com.mak1m.managermax.service.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mak1m.managermax.MainActivity
import com.mak1m.managermax.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val TASK_REMINDER_CHANNEL_ID = "task_reminders"
        const val POMODORO_ALERT_CHANNEL_ID = "pomodoro_alerts"
        const val POMODORO_PROGRESS_CHANNEL_ID = "pomodoro_progress"
        const val TIMER_CHANNEL_ID = "time_tracking"

        const val NOTIFICATION_ID_TASK_REMINDER = 1000
        const val NOTIFICATION_ID_POMODORO = 2000
        const val NOTIFICATION_ID_TIMER = 3000
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(NotificationManager::class.java)

            // Task Reminders Channel
            val taskChannel = NotificationChannel(
                TASK_REMINDER_CHANNEL_ID,
                context.getString(R.string.notification_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_reminders_desc)
                enableVibration(true)
            }

            // Pomodoro Alert Channel (for phase completion - with sound)
            val pomodoroAlertChannel = NotificationChannel(
                POMODORO_ALERT_CHANNEL_ID,
                context.getString(R.string.notification_channel_pomodoro),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_pomodoro_desc)
                enableVibration(true)
            }

            // Pomodoro Progress Channel (for ongoing timer - silent)
            val pomodoroProgressChannel = NotificationChannel(
                POMODORO_PROGRESS_CHANNEL_ID,
                context.getString(R.string.notification_channel_pomodoro_progress),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_pomodoro_progress_desc)
                setSound(null, null)
                enableVibration(false)
            }

            // Timer Channel
            val timerChannel = NotificationChannel(
                TIMER_CHANNEL_ID,
                context.getString(R.string.notification_channel_time_tracking),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_time_tracking_desc)
            }

            notificationManager.createNotificationChannels(
                listOf(taskChannel, pomodoroAlertChannel, pomodoroProgressChannel, timerChannel)
            )
        }
    }

    fun showTaskReminderNotification(
        taskId: Long,
        title: String,
        message: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("taskId", taskId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, TASK_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_TASK_REMINDER + taskId.toInt(), notification)
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun showPomodoroNotification(
        sessionId: Long,
        title: String,
        message: String,
        isOngoing: Boolean = false,
        progress: Int? = null,
        maxProgress: Int? = null
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("openPomodoro", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_POMODORO,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Use different channel based on notification type
        val channelId = if (isOngoing) POMODORO_PROGRESS_CHANNEL_ID else POMODORO_ALERT_CHANNEL_ID

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(if (isOngoing) NotificationCompat.PRIORITY_LOW else NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setOngoing(isOngoing)
            .setAutoCancel(!isOngoing)
            .setSilent(isOngoing)

        if (progress != null && maxProgress != null) {
            builder.setProgress(maxProgress, progress, false)
        }

        try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_POMODORO, builder.build())
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun showTimerNotification(
        taskId: Long,
        taskTitle: String,
        elapsedTime: String,
        isRunning: Boolean
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("taskId", taskId)
            putExtra("openTimer", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_TIMER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, TIMER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (isRunning) context.getString(R.string.notification_tracking, taskTitle) else context.getString(R.string.notification_paused, taskTitle))
            .setContentText(context.getString(R.string.notification_time, elapsedTime))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setOngoing(isRunning)

        try {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_TIMER, builder.build())
        } catch (e: SecurityException) {
            // Permission not granted
        }
    }

    fun cancelTimerNotification() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_TIMER)
    }

    fun cancelPomodoroNotification() {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_POMODORO)
    }
}