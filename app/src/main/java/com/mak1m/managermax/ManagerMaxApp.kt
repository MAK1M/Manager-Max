package com.mak1m.managermax

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ManagerMaxApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Reminders channel - high priority
        val remindersChannel = NotificationChannel(
            CHANNEL_REMINDERS,
            getString(R.string.notification_channel_reminders),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.notification_channel_reminders_desc)
            enableVibration(true)
            enableLights(true)
        }

        // Pomodoro channel - default priority
        val pomodoroChannel = NotificationChannel(
            CHANNEL_POMODORO,
            getString(R.string.notification_channel_pomodoro),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = getString(R.string.notification_channel_pomodoro_desc)
            enableVibration(true)
        }

        // Time tracking channel - low priority (ongoing notification)
        val timeTrackingChannel = NotificationChannel(
            CHANNEL_TIME_TRACKING,
            getString(R.string.notification_channel_time_tracking),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_time_tracking_desc)
            setShowBadge(false)
        }

        notificationManager.createNotificationChannels(
            listOf(remindersChannel, pomodoroChannel, timeTrackingChannel)
        )
    }

    companion object {
        const val CHANNEL_REMINDERS = "reminders"
        const val CHANNEL_POMODORO = "pomodoro"
        const val CHANNEL_TIME_TRACKING = "time_tracking"
    }
}