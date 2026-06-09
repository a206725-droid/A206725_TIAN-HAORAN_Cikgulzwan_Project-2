package com.studytrack.myapplication.data.dao

import androidx.room.*
import com.studytrack.myapplication.data.entity.StudySession
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySession)

    @Query("SELECT * FROM study_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<StudySession>>

    @Query("SELECT * FROM study_sessions WHERE id = :id")
    suspend fun getSessionById(id: Int): StudySession?

    @Update
    suspend fun update(session: StudySession)

    @Delete
    suspend fun delete(session: StudySession)
}
