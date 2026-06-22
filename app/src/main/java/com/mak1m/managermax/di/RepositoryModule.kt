package com.mak1m.managermax.di

import com.mak1m.managermax.data.repository.CategoryRepositoryImpl
import com.mak1m.managermax.data.repository.GTDRepositoryImpl
import com.mak1m.managermax.data.repository.NotificationRepositoryImpl
import com.mak1m.managermax.data.repository.PomodoroRepositoryImpl
import com.mak1m.managermax.data.repository.TaskRepositoryImpl
import com.mak1m.managermax.data.repository.TimeTrackingRepositoryImpl
import com.mak1m.managermax.domain.repository.CategoryRepository
import com.mak1m.managermax.domain.repository.GTDRepository
import com.mak1m.managermax.domain.repository.NotificationRepository
import com.mak1m.managermax.domain.repository.PomodoroRepository
import com.mak1m.managermax.domain.repository.TaskRepository
import com.mak1m.managermax.domain.repository.TimeTrackingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTimeTrackingRepository(impl: TimeTrackingRepositoryImpl): TimeTrackingRepository

    @Binds
    @Singleton
    abstract fun bindPomodoroRepository(impl: PomodoroRepositoryImpl): PomodoroRepository

    @Binds
    @Singleton
    abstract fun bindGTDRepository(impl: GTDRepositoryImpl): GTDRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
