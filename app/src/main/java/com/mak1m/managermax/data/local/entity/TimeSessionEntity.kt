package com.mak1m.managermax.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "time_sessions",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["taskId"]),
        Index(value = ["startTime"])
    ]
)
data class TimeSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "taskId")
    val taskId: Long,

    @ColumnInfo(name = "startTime")
    val startTime: Long,

    @ColumnInfo(name = "endTime")
    val endTime: Long? = null,

    @ColumnInfo(name = "durationMs")
    val durationMs: Long = 0,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "isPomodoro")
    val isPomodoro: Boolean = false,

    @ColumnInfo(name = "pomodoroType")
    val pomodoroType: String? = null // WORK, SHORT_BREAK, LONG_BREAK
)
