package com.example.data

import kotlinx.coroutines.flow.Flow

class ResumeRepository(private val resumeDao: ResumeDao) {
    val allResumes: Flow<List<ResumeEntity>> = resumeDao.getAllResumes()

    fun getResumesForUser(userId: Long): Flow<List<ResumeEntity>> {
        return resumeDao.getResumesForUser(userId)
    }

    suspend fun getResumeById(id: Long): ResumeEntity? {
        return resumeDao.getResumeById(id)
    }

    fun getResumeByIdFlow(id: Long): Flow<ResumeEntity?> {
        return resumeDao.getResumeByIdFlow(id)
    }

    suspend fun saveResume(resume: ResumeEntity): Long {
        return resumeDao.insertResume(resume)
    }

    suspend fun deleteResume(id: Long) {
        resumeDao.deleteResumeById(id)
    }

    // User accounts
    val allUserAccounts: Flow<List<UserAccount>> = resumeDao.getAllUserAccounts()

    suspend fun getUserAccountById(id: Long): UserAccount? {
        return resumeDao.getUserAccountById(id)
    }

    fun getUserAccountByIdFlow(id: Long): Flow<UserAccount?> {
        return resumeDao.getUserAccountByIdFlow(id)
    }

    suspend fun saveUserAccount(account: UserAccount): Long {
        return resumeDao.insertUserAccount(account)
    }

    suspend fun deleteUserAccount(id: Long) {
        resumeDao.deleteUserAccountById(id)
    }
}
