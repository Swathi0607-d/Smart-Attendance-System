package com.attendance.tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.attendance.tracker.data.local.AppDatabase
import com.attendance.tracker.data.local.entity.*
import com.attendance.tracker.data.repository.AttendanceRepository
import com.attendance.tracker.data.repository.MarkResult
import com.attendance.tracker.utils.QRUtils
import com.attendance.tracker.utils.UserPrefs
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val db   = AppDatabase.get(app)
    private val repo = AttendanceRepository(db)
    private val prefs = UserPrefs(app)

    val userId   = prefs.userId.stateIn(viewModelScope, SharingStarted.Eagerly, -1)
    val userRole = prefs.userRole.stateIn(viewModelScope, SharingStarted.Eagerly, "")
    val userName = prefs.userName.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow("")
    val authError = _authError.asStateFlow()

    private val _scanResult = MutableStateFlow<String?>(null)
    val scanResult = _scanResult.asStateFlow()

    private val _reportList = MutableStateFlow<List<AttendanceEntity>>(emptyList())
    val reportList = _reportList.asStateFlow()

    val subjects: StateFlow<List<SubjectEntity>> = userId.flatMapLatest { id ->
        if (id > 0) repo.subjectsByFaculty(id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allSubjects = repo.allSubjects()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val recentSessions = repo.recentSessions()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val sessionCount: StateFlow<Int> = userId.flatMapLatest { id ->
        if (id > 0) repo.sessionCount(id) else flowOf(0)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // Auth
    fun login(email: String, password: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            val user = repo.login(email, password)
            if (user != null) {
                prefs.save(user.id, user.role, user.name)
                _currentUser.value = user
                onSuccess(user.role)
            } else _authError.value = "Invalid email or password"
        }
    }

    fun register(name: String, email: String, password: String, role: String, usn: String, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            if (repo.emailExists(email)) { _authError.value = "Email already registered"; return@launch }
            val id = repo.register(UserEntity(name=name.trim(), email=email.trim(), password=password, role=role, usn=usn.trim()))
            prefs.save(id.toInt(), role, name.trim())
            onSuccess(role)
        }
    }

    fun logout(onDone: () -> Unit) { viewModelScope.launch { prefs.clear(); onDone() } }
    fun clearError() { _authError.value = "" }

    fun loadUser() { viewModelScope.launch { if (userId.value > 0) _currentUser.value = repo.getUserById(userId.value) } }

    // Sessions
    fun createSession(subjectId: Int, name: String, code: String, onCreated: (SessionEntity) -> Unit) {
        viewModelScope.launch {
            val s = repo.createSession(subjectId, name, code, userId.value)
            onCreated(s)
        }
    }

    fun addSubject(name: String, code: String) {
        viewModelScope.launch { repo.addSubject(SubjectEntity(name=name, code=code, facultyId=userId.value)) }
    }

    // Attendance
    fun loadReport(sessionId: Int) {
        viewModelScope.launch {
            repo.attendanceBySession(sessionId).collect { _reportList.value = it }
        }
    }

    fun processQrScan(token: String) {
        viewModelScope.launch {
            val session = repo.sessionByToken(token)
            if (session == null) { _scanResult.value = "Invalid QR Code"; return@launch }
            if (QRUtils.isExpired(session.expiryMs)) { _scanResult.value = "QR Code has expired"; return@launch }
            val user = _currentUser.value ?: repo.getUserById(userId.value) ?: run { _scanResult.value = "User error"; return@launch }
            _scanResult.value = when (repo.markAttendance(session.id, user)) {
                is MarkResult.Success      -> "✅ Attendance marked for ${session.subjectName}!"
                is MarkResult.AlreadyMarked -> "Already marked for this session"
                else -> "Error marking attendance"
            }
        }
    }

    fun clearScan() { _scanResult.value = null }

    fun attendancePct(subjectId: Int, total: Int): Flow<Int> =
        repo.attendancePct(userId.value, subjectId, total)
}
