package com.mak1m.managermax.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pomodoro_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["taskId"])
    ]
)
data class PomodoroSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "taskId")
    val taskId: Long?,

    @ColumnInfo(name = "startTime")
    val startTime: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "endTime")
    val endTime: Long? = null,

    @ColumnInfo(name = "duration")
    val duration: Long = 25 * 60 * 1000L,

    @ColumnInfo(name = "workDurationMs")
    val workDurationMs: Long = 25 * 60 * 1000L,

    @ColumnInfo(name = "shortBreakDurationMs")
    val shortBreakDurationMs: Long = 5 * 60 * 1000L,

    @ColumnInfo(name = "longBreakDurationMs")
    val longBreakDurationMs: Long = 15 * 60 * 1000L,

    @ColumnInfo(name = "completedCycles")
    val completedCycles: Int = 0,

    @ColumnInfo(name = "completedPomodoros")
    val completedPomodoros: Int = 0,

    @ColumnInfo(name = "totalCycles")
    val totalCycles: Int = 4,

    @ColumnInfo(name = "state")
    val state: String = "IDLE", // IDLE, WORKING, RUNNING, SHORT_BREAK, LONG_BREAK, PAUSED, COMPLETED, INTERRUPTED

    @ColumnInfo(name = "currentPhaseRemainingMs")
    val currentPhaseRemainingMs: Long = 0,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis()
)