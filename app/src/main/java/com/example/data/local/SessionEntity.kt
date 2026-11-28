package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessions",
    indices = [Index(value = ["name"], unique = true)]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val apiId: Int,
    val apiHash: String,
    val phone: String,
    val username: String?,
    val telegramUserId: Long,
    val isAuthorized: Boolean = true,
    val hasTwoFactor: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
