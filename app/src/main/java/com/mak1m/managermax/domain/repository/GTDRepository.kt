package com.mak1m.managermax.domain.repository

import com.mak1m.managermax.domain.model.GTDProject
import com.mak1m.managermax.domain.model.GTDProjectStatus
import kotlinx.coroutines.flow.Flow

interface GTDRepository {

    fun observeActiveProjects(): Flow<List<GTDProject>>

    fun observeAllProjects(): Flow<List<GTDProject>>

    fun observeCompletedProjects(): Flow<List<GTDProject>>

    fun observeProjectById(projectId: Long): Flow<GTDProject?>

    suspend fun getActiveProjects(): List<GTDProject>

    suspend fun getProjectById(projectId: Long): GTDProject?

    suspend fun createProject(project: GTDProject): Long

    suspend fun updateProject(project: GTDProject)

    suspend fun deleteProject(projectId: Long)

    suspend fun completeProject(projectId: Long)

    suspend fun updateProjectStatus(projectId: Long, status: GTDProjectStatus)

    suspend fun getActiveProjectCount(): Int
}
