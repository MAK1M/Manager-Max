package com.mak1m.managermax.service.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class TaskReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1)
        val taskTitle = inputData.getString(KEY_TASK_TITLE) ?: return Result.failure()
        val message = inputData.getString(KEY_MESSAGE) ?: "Task is due soon"

        notificationHelper.showTaskReminderNotification(
            taskId = taskId,
            title = taskTitle,
            message = message
        )

        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TASK_TITLE = "task_title"
        const val KEY_MESSAGE = "message"

        fun schedule(
            context: Context,
            taskId: Long,
            taskTitle: String,
            message: String,
            triggerAtMillis: Long
        ) {
            val delay = triggerAtMillis - System.currentTimeMillis()
            if (delay <= 0) return

            val data = Data.Builder()
                .putLong(KEY_TASK_ID, taskId)
                .putString(KEY_TASK_TITLE, taskTitle)
                .putString(KEY_MESSAGE, message)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<TaskReminderWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag("task_reminder_$taskId")
                .build()

            WorkManager.getInstance(context)
                .enqueue(workRequest)
        }

        fun cancel(context: Context, taskId: Long) {
            WorkManager.getInstance(context)
                .cancelAllWorkByTag("task_reminder_$taskId")
        }
    }
}