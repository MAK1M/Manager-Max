package com.mak1m.managermax.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = GTDProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["gtdProjectId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["status"]),
        Index(value = ["dueDate"]),
        Index(value = ["type"]),
        Index(value = ["gtdNextAction"]),
        Index(value = ["gtdProjectId"]),
        Index(value = ["triggerDateTime"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String? = null,

    @ColumnInfo(name = "categoryId")
    val categoryId: Long? = null,

    @ColumnInfo(name = "priority")
    val priority: Int = 0, // 0=None, 1=Low, 2=Medium, 3=High

    @ColumnInfo(name = "dueDate")
    val dueDate: Long? = null,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updatedAt")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "completedAt")
    val completedAt: Long? = null,

    @ColumnInfo(name = "type")
    val type: String = "STANDARD", // STANDARD, QUICK_REMINDER, PERFORMED, COMBINED, POMODORO, GTD_*

    @ColumnInfo(name = "status")
    val status: String = "TODO", // TODO, PENDING, IN_PROGRESS, PAUSED, COMPLETED

    // For Quick Reminder and Combined tasks
    @ColumnInfo(name = "triggerDateTime")
    val triggerDateTime: Long? = null,

    // For Performed and Combined tasks (time tracking)
    @ColumnInfo(name = "timeSpentMs")
    val timeSpentMs: Long = 0,

    @ColumnInfo(name = "isPaused")
    val isPaused: Boolean = false,

    @ColumnInfo(name = "lastResumedAt")
    val lastResumedAt: Long? = null,

    // Pomodoro fields
    @ColumnInfo(name = "estimatedPomodoros")
    val estimatedPomodoros: Int? = null,

    @ColumnInfo(name = "completedPomodoros")
    val completedPomodoros: Int = 0,

    // Recurring fields
    @ColumnInfo(name = "isRecurring")
    val isRecurring: Boolean = false,

    @ColumnInfo(name = "recurringPattern")
    val recurringPattern: String? = null,

    // GTD fields
    @ColumnInfo(name = "gtdContext")
    val gtdContext: String? = null,

    @ColumnInfo(name = "gtdProjectId")
    val gtdProjectId: Long? = null,

    @ColumnInfo(name = "gtdNextAction")
    val gtdNextAction: Boolean = false,

    @ColumnInfo(name = "gtdSomedayMaybe")
    val gtdSomedayMaybe: Boolean = false,

    @ColumnInfo(name = "gtdWaitingFor")
    val gtdWaitingFor: String? = null
)