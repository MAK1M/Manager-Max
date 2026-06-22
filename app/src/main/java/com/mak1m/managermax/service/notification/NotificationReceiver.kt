package com.mak1m.managermax.service.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationReceiver : BroadcastReceiver() {
    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1)
        if (taskId == -1L) return

        when (intent.action) {
            ACTION_SHOW_NOTIFICATION -> {
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Task Reminder"
                val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
                notificationHelper.showTaskReminderNotification(taskId, title, message)
            }
            ACTION_COMPLETE_TASK -> {
                // Handle task completion from notification
            }
            ACTION_SNOOZE -> {
                // Handle snooze action
            }
            ACTION_START_TASK -> {
                // Handle start task action
            }
            ACTION_POSTPONE -> {
                // Handle postpone action
            }
        }
    }

    companion object {
        const val ACTION_SHOW_NOTIFICATION = "com.mak1m.managermax.ACTION_SHOW_NOTIFICATION"
        const val ACTION_COMPLETE_TASK = "com.mak1m.managermax.ACTION_COMPLETE_TASK"
        const val ACTION_SNOOZE = "com.mak1m.managermax.ACTION_SNOOZE"
        const val ACTION_START_TASK = "com.mak1m.managermax.ACTION_START_TASK"
        const val ACTION_POSTPONE = "com.mak1m.managermax.ACTION_POSTPONE"

        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
    }
}