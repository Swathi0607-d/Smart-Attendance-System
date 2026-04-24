package com.attendance.tracker.data.local.entity

import androidx.room.*

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val password: String,
    val role: String,
    val usn: String = ""
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val code: String,
    val facultyId: Int,
    val totalClasses: Int = 0
)

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectId: Int,
    val subjectName: String,
    val subjectCode: String,
    val date: String,
    val time: String,
    val qrToken: String,
    val expiryMs: Long,
    val facultyId: Int
)

@Entity(
    tableName = "attendance",
    indices = [Index(value = ["sessionId","studentId"], unique = true)]
)
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val studentId: Int,
    val studentName: String,
    val studentUsn: String,
    val markedAt: Long = System.currentTimeMillis()
)
