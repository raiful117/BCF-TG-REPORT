package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE name = :name LIMIT 1")
    suspend fun findByName(name: String): SessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(session: SessionEntity): Long

    @Query("UPDATE sessions SET isAuthorized = :authorized WHERE id = :id")
    suspend fun updateAuthorization(id: Long, authorized: Boolean)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ReportRunDao {
    @Query("SELECT * FROM report_runs ORDER BY timestamp DESC LIMIT 25")
    fun observeRecent(): Flow<List<ReportRunEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(run: ReportRunEntity)

    @Query("DELETE FROM report_runs")
    suspend fun clearAll()
}
