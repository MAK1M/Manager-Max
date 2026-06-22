package com.mak1m.managermax.data.repository

import com.mak1m.managermax.data.local.dao.GTDProjectDao
import com.mak1m.managermax.data.mapper.GTDProjectMapper
import com.mak1m.managermax.domain.model.GTDProject
import com.mak1m.managermax.domain.model.GTDProjectStatus
import com.mak1m.managermax.domain.repository.GTDRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GTDRepositoryImpl @Inject constructor(
    private val gtdProjectDao: GTDProjectDao,
    private val gtdProjectMapper: GTDProjectMapper
) : GTDRepository {

    override fun observeActiveProjects(): Flow<List<GTDProject>> {
        return gtdProjectDao.observeActiveProjects().map { gtdProjectMapper.toDomainList(it) }
    }

    override fun observeAllProjects(): Flow<List<GTDProject>> {
        return gtdProjectDao.observeAllProjects().map { gtdProjectMapper.toDomainList(it) }
    }

    override fun observeCompletedProjects(): Flow<List<GTDProject>> {
        return gtdProjectDao.observeCompletedProjects().map { gtdProjectMapper.toDomainList(it) }
    }

    override fun observeProjectById(projectId: Long): Flow<GTDProject?> {
        return gtdProjectDao.observeProjectById(projectId).map {
            it?.let { gtdProjectMapper.toDomain(it) }
        }
    }

    override suspend fun getActiveProjects(): List<GTDProject> {
        return gtdProjectMapper.toDomainList(gtdProjectDao.getActiveProjects())
    }

    override suspend fun getProjectById(projectId: Long): GTDProject? {
        return gtdProjectDao.getProjectById(projectId)?.let { gtdProjectMapper.toDomain(it) }
    }

    override suspend fun createProject(project: GTDProject): Long {
        val entity = gtdProjectMapper.toEntity(project)
        return gtdProjectDao.insertProject(entity)
    }

    override suspend fun updateProject(project: GTDProject) {
        val entity = gtdProjectMapper.toEntity(project)
        gtdProjectDao.updateProject(entity)
    }

    override suspend fun deleteProject(projectId: Long) {
        gtdProjectDao.deleteProjectById(projectId)
    }

    override suspend fun completeProject(projectId: Long) {
        gtdProjectDao.completeProject(projectId)
    }

    override suspend fun updateProjectStatus(projectId: Long, status: GTDProjectStatus) {
        gtdProjectDao.updateProjectStatus(projectId, status.name)
    }

    override suspend fun getActiveProjectCount(): Int {
        return gtdProjectDao.getActiveProjectCount()
    }
}
