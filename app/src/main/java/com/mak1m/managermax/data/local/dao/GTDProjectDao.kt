package com.mak1m.managermax.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.mak1m.managermax.data.local.entity.GTDProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GTDProjectDao {
    @Insert
    suspend fun insertProject(project: GTDProjectEntity): Long

    @Update
    suspend fun updateProject(project: GTDProjectEntity)

    @Delete
    suspend fun deleteProject(project: GTDProjectEntity)

    @Query("DELETE FROM gtd_projects WHERE id = :projectId")
    suspend fun deleteProjectById(projectId: Long)

    @Query("SELECT * FROM gtd_projects WHERE id = :projectId")
    suspend fun getProjectById(projectId: Long): GTDProjectEntity?

    @Query("SELECT * FROM gtd_projects WHERE id = :projectId")
    fun observeProjectById(projectId: Long): Flow<GTDProjectEntity?>

    @Query("SELECT * FROM gtd_projects WHERE status = 'ACTIVE' ORDER BY name ASC")
    fun observeActiveProjects(): Flow<List<GTDProjectEntity>>

    @Query("SELECT * FROM gtd_projects WHERE status = 'ACTIVE' ORDER BY name ASC")
    suspend fun getActiveProjects(): List<GTDProjectEntity>

    @Query("SELECT * FROM gtd_projects ORDER BY createdAt DESC")
    fun observeAllProjects(): Flow<List<GTDProjectEntity>>

    @Query("SELECT * FROM gtd_projects WHERE status = 'COMPLETED' ORDER BY completedAt DESC")
    fun observeCompletedProjects(): Flow<List<GTDProjectEntity>>

    @Query("UPDATE gtd_projects SET status = 'COMPLETED', completedAt = :completedAt WHERE id = :projectId")
    suspend fun completeProject(projectId: Long, completedAt: Long = System.currentTimeMillis())

    @Query("UPDATE gtd_projects SET status = :status WHERE id = :projectId")
    suspend fun updateProjectStatus(projectId: Long, status: String)

    @Query("SELECT COUNT(*) FROM gtd_projects WHERE status = 'ACTIVE'")
    suspend fun getActiveProjectCount(): Int
}