package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ResumeDao {
    @Query("SELECT * FROM resumes ORDER BY lastModified DESC")
    fun getAllResumes(): Flow<List<ResumeEntity>>

    @Query("SELECT * FROM resumes WHERE userId = :userId ORDER BY lastModified DESC")
    fun getResumesForUser(userId: Long): Flow<List<ResumeEntity>>

    @Query("SELECT * FROM resumes WHERE id = :id LIMIT 1")
    suspend fun getResumeById(id: Long): ResumeEntity?

    @Query("SELECT * FROM resumes WHERE id = :id LIMIT 1")
    fun getResumeByIdFlow(id: Long): Flow<ResumeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResume(resume: ResumeEntity): Long

    @Query("DELETE FROM resumes WHERE id = :id")
    suspend fun deleteResumeById(id: Long)

    // User accounts management
    @Query("SELECT * FROM user_accounts ORDER BY id ASC")
    fun getAllUserAccounts(): Flow<List<UserAccount>>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun getUserAccountById(id: Long): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun getUserAccountByIdFlow(id: Long): Flow<UserAccount?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(account: UserAccount): Long

    @Query("DELETE FROM user_accounts WHERE id = :id")
    suspend fun deleteUserAccountById(id: Long)
}
