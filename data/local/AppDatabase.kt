package com.attendance.tracker.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.attendance.tracker.data.local.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

// ── DAOs ──────────────────────────────────────────────────────────────────

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: UserEntity): Long
    @Query("SELECT * FROM users WHERE email=:e AND password=:p LIMIT 1")
    suspend fun login(e: String, p: String): UserEntity?
    @Query("SELECT * FROM users WHERE id=:id")
    suspend fun getById(id: Int): UserEntity?
    @Query("SELECT COUNT(*) FROM users WHERE email=:email")
    suspend fun emailExists(email: String): Int
}

@Dao
interface SubjectDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(s: SubjectEntity): Long
    @Query("SELECT * FROM subjects WHERE facultyId=:fid")
    fun getByFaculty(fid: Int): Flow<List<SubjectEntity>>
    @Query("SELECT * FROM subjects")
    fun getAll(): Flow<List<SubjectEntity>>
    @Query("UPDATE subjects SET totalClasses=totalClasses+1 WHERE id=:id")
    suspend fun incrementTotal(id: Int)
}

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(s: SessionEntity): Long
    @Query("SELECT * FROM sessions WHERE facultyId=:fid ORDER BY id DESC")
    fun getByFaculty(fid: Int): Flow<List<SessionEntity>>
    @Query("SELECT * FROM sessions ORDER BY id DESC LIMIT 10")
    fun getRecent(): Flow<List<SessionEntity>>
    @Query("SELECT * FROM sessions WHERE qrToken=:token LIMIT 1")
    suspend fun getByToken(token: String): SessionEntity?
    @Query("SELECT COUNT(*) FROM sessions WHERE facultyId=:fid")
    fun countByFaculty(fid: Int): Flow<Int>
}

@Dao
interface AttendanceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(a: AttendanceEntity): Long
    @Query("SELECT * FROM attendance WHERE sessionId=:sid")
    fun getBySession(sid: Int): Flow<List<AttendanceEntity>>
    @Query("SELECT COUNT(*) FROM attendance WHERE sessionId=:sid AND studentId=:stid")
    suspend fun alreadyMarked(sid: Int, stid: Int): Int
    @Query("SELECT COUNT(*) FROM attendance WHERE studentId=:stid AND sessionId IN (SELECT id FROM sessions WHERE subjectId=:subId)")
    fun getPresentCount(stid: Int, subId: Int): Flow<Int>
}

// ── Database ──────────────────────────────────────────────────────────────

@Database(
    entities = [UserEntity::class, SubjectEntity::class, SessionEntity::class, AttendanceEntity::class],
    version = 1, exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun subjectDao(): SubjectDao
    abstract fun sessionDao(): SessionDao
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(ctx: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            Room.databaseBuilder(ctx, AppDatabase::class.java, "attendance.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch { seed(get(ctx)) }
                    }
                }).build().also { INSTANCE = it }
        }

        private suspend fun seed(db: AppDatabase) {
            db.userDao().insert(UserEntity(name="Dr. Ramesh Kumar", email="faculty@college.edu", password="faculty123", role="FACULTY"))
            db.userDao().insert(UserEntity(name="V Swathi", email="student@college.edu", password="student123", role="STUDENT", usn="1AH22CY056"))
            db.subjectDao().insert(SubjectEntity(name="Database Management Systems", code="CS301", facultyId=1, totalClasses=20))
            db.subjectDao().insert(SubjectEntity(name="Operating Systems", code="CS302", facultyId=1, totalClasses=18))
            db.subjectDao().insert(SubjectEntity(name="Computer Networks", code="CS401", facultyId=1, totalClasses=22))
            db.subjectDao().insert(SubjectEntity(name="Artificial Intelligence", code="CS402", facultyId=1, totalClasses=16))
        }
    }
}
