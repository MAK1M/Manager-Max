package com.mak1m.managermax.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mak1m.managermax.data.local.database.AppDatabase
import com.mak1m.managermax.data.local.dao.CategoryDao
import com.mak1m.managermax.data.local.dao.GTDProjectDao
import com.mak1m.managermax.data.local.dao.NotificationScheduleDao
import com.mak1m.managermax.data.local.dao.PomodoroSessionDao
import com.mak1m.managermax.data.local.dao.TaskDao
import com.mak1m.managermax.data.local.dao.TimeSessionDao
import com.mak1m.managermax.data.local.entity.CategoryEntity
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Provider
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        @ApplicationScope applicationScope: CoroutineScope,
        categoryDaoProvider: Provider<CategoryDao>
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "managermax_tasks.db"
        )
            .fallbackToDestructiveMigration()
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    applicationScope.launch {
                        populateDefaultCategories(categoryDaoProvider.get())
                    }
                }
            })
            .build()
    }

    private suspend fun populateDefaultCategories(categoryDao: CategoryDao) {
        val defaultCategories = listOf(
            CategoryEntity(
                id = 1,
                name = "Работа",
                colorHex = "#4CAF50",
                isCustom = false,
                sortOrder = 0,
                createdAt = System.currentTimeMillis()
            ),
            CategoryEntity(
                id = 2,
                name = "Учёба",
                colorHex = "#2196F3",
                isCustom = false,
                sortOrder = 1,
                createdAt = System.currentTimeMillis()
            ),
            CategoryEntity(
                id = 3,
                name = "Личное",
                colorHex = "#FF9800",
                isCustom = false,
                sortOrder = 2,
                createdAt = System.currentTimeMillis()
            )
        )
        defaultCategories.forEach { category ->
            categoryDao.insertCategory(category)
        }
    }

    @Provides
    @Singleton
    fun provideTaskDao(database: AppDatabase): TaskDao = database.taskDao()

    @Provides
    @Singleton
    fun provideCategoryDao(database: AppDatabase): CategoryDao = database.categoryDao()

    @Provides
    @Singleton
    fun provideTimeSessionDao(database: AppDatabase): TimeSessionDao = database.timeSessionDao()

    @Provides
    @Singleton
    fun providePomodoroSessionDao(database: AppDatabase): PomodoroSessionDao = database.pomodoroSessionDao()

    @Provides
    @Singleton
    fun provideGTDProjectDao(database: AppDatabase): GTDProjectDao = database.gtdProjectDao()

    @Provides
    @Singleton
    fun provideNotificationScheduleDao(database: AppDatabase): NotificationScheduleDao = database.notificationScheduleDao()
}
