package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "report_runs")
data class ReportRunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sessionName: String,
    val targetDisplay: String,
    val targetType: String,
    val dispatchPath: String,
    val reasonName: String,
    val totalRequested: Int,
    val sentCount: Int,
    val failedCount: Int,
    val lastError: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
