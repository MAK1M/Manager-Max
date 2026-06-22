package com.mak1m.managermax.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notification_schedules",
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
        Index(value = ["scheduledTime"]),
        Index(value = ["isDelivered"])
    ]
)
data class NotificationScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "taskId")
    val taskId: Long,

    @ColumnInfo(name = "scheduledTime")
    val scheduledTime: Long,

    @ColumnInfo(name = "type")
    val type: String,

    @ColumnInfo(name = "isDelivered")
    val isDelivered: Boolean = false,

    @ColumnInfo(name = "isSnoozed")
    val isSnoozed: Boolean = false,

    @ColumnInfo(name = "snoozeUntil")
    val snoozeUntil: Long? = null,

    @ColumnInfo(name = "createdAt")
    val createdAt: Long = System.currentTimeMillis()
)