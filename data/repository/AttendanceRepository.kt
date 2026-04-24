package com.attendance.tracker.data.repository

import com.attendance.tracker.data.local.*
import com.attendance.tracker.data.local.entity.*
import com.attendance.tracker.utils.QRUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.*

sealed class MarkResult {
    object Success : MarkResult()
    object AlreadyMarked : MarkResult()
    object Expired : MarkResult()
    object NotFound : MarkResult()
}

class AttendanceRepository(private val db: AppDatabase) {

    // Auth
    suspend fun login(email: String, pass: String) = db.userDao().login(email.trim(), pass.trim())
    suspend fun register(u: UserEntity) = db.userDao().insert(u)
    suspend fun emailExists(e: String) = db.userDao().emailExists(e) > 0
    suspend fun getUserById(id: Int) = db.userDao().getById(id)

    // Subjects
    fun subjectsByFaculty(fid: Int) = db.subjectDao().getByFaculty(fid)
    fun allSubjects() = db.subjectDao().getAll()
    suspend fun addSubject(s: SubjectEntity) = db.subjectDao().insert(s)

    // Sessions
    suspend fun createSession(subjectId: Int, subjectName: String, subjectCode: String, facultyId: Int): SessionEntity {
        val token = QRUtils.generateToken(subjectCode)
        val expiry = System.currentTimeMillis() + 10 * 60 * 1000L
        val session = SessionEntity(
            subjectId = subjectId, subjectName = subjectName, subjectCode = subjectCode,
            date = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date()),
            time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()),
            qrToken = token, expiryMs = expiry, facultyId = facultyId
        )
        val id = db.sessionDao().insert(session)
        db.subjectDao().incrementTotal(subjectId)
        return session.copy(id = id.toInt())
    }

    fun sessionsByFaculty(fid: Int) = db.sessionDao().getByFaculty(fid)
    fun recentSessions() = db.sessionDao().getRecent()
    fun sessionCount(fid: Int) = db.sessionDao().countByFaculty(fid)
    suspend fun sessionByToken(token: String) = db.sessionDao().getByToken(token)

    // Attendance
    suspend fun markAttendance(sessionId: Int, student: UserEntity): MarkResult {
        if (db.attendanceDao().alreadyMarked(sessionId, student.id) > 0) return MarkResult.AlreadyMarked
        val result = db.attendanceDao().insert(
            AttendanceEntity(sessionId = sessionId, studentId = student.id,
                studentName = student.name, studentUsn = student.usn)
        )
        return if (result != -1L) MarkResult.Success else MarkResult.AlreadyMarked
    }

    fun attendanceBySession(sid: Int) = db.attendanceDao().getBySession(sid)
    fun presentCount(stid: Int, subId: Int): Flow<Int> = db.attendanceDao().getPresentCount(stid, subId)
    fun attendancePct(stid: Int, subId: Int, total: Int): Flow<Int> =
        presentCount(stid, subId).map { p -> if (total == 0) 0 else ((p * 100) / total).coerceAtMost(100) }
}
