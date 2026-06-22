package com.mak1m.managermax.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mak1m.managermax.data.local.dao.CategoryDao
import com.mak1m.managermax.data.local.dao.GTDProjectDao
import com.mak1m.managermax.data.local.dao.NotificationScheduleDao
import com.mak1m.managermax.data.local.dao.PomodoroSessionDao
import com.mak1m.managermax.data.local.dao.TaskDao
import com.mak1m.managermax.data.local.dao.TimeSessionDao
import com.mak1m.managermax.data.local.entity.CategoryEntity
import com.mak1m.managermax.data.local.entity.GTDProjectEntity
import com.mak1m.managermax.data.local.entity.NotificationScheduleEntity
import com.mak1m.managermax.data.local.entity.PomodoroSessionEntity
import com.mak1m.managermax.data.local.entity.TaskEntity
import com.mak1m.managermax.data.local.entity.TimeSessionEntity

@Database(
    entities = [
        TaskEntity::class,
        CategoryEntity::class,
        TimeSessionEntity::class,
        PomodoroSessionEntity::class,
        GTDProjectEntity::class,
        NotificationScheduleEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun categoryDao(): CategoryDao
    abstract fun timeSessionDao(): TimeSessionDao
    abstract fun pomodoroSessionDao(): PomodoroSessionDao
    abstract fun gtdProjectDao(): GTDProjectDao
    abstract fun notificationScheduleDao(): NotificationScheduleDao
}
