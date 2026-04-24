package com.attendance.tracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.*
import androidx.navigation.compose.*
import com.attendance.tracker.ui.screens.*
import com.attendance.tracker.utils.UserPrefs

object R {
    const val LOGIN         = "login"
    const val REGISTER      = "register"
    const val FACULTY_DASH  = "faculty_dash"
    const val CREATE_SESSION= "create_session"
    const val QR_DISPLAY    = "qr_display/{sessionId}/{qrToken}/{expiryMs}"
    const val SESSION_REPORT= "session_report/{sessionId}"
    const val STUDENT_DASH  = "student_dash"
    const val QR_SCANNER    = "qr_scanner"

    fun qrDisplay(sessionId: Int, qrToken: String, expiryMs: Long) =
        "qr_display/$sessionId/$qrToken/$expiryMs"
    fun sessionReport(sessionId: Int) = "session_report/$sessionId"
}

@Composable
fun AppNavigation() {
    val ctx   = LocalContext.current
    val prefs = UserPrefs(ctx)
    val uid   by prefs.userId.collectAsState(-1)
    val role  by prefs.userRole.collectAsState("")

    val start = when {
        uid > 0 && role == "FACULTY" -> R.FACULTY_DASH
        uid > 0 && role == "STUDENT" -> R.STUDENT_DASH
        else -> R.LOGIN
    }

    val nav = rememberNavController()

    NavHost(nav, startDestination = start) {
        composable(R.LOGIN)          { LoginScreen(nav) }
        composable(R.REGISTER)       { RegisterScreen(nav) }
        composable(R.FACULTY_DASH)   { FacultyDashboardScreen(nav) }
        composable(R.CREATE_SESSION) { CreateSessionScreen(nav) }
        composable(R.QR_DISPLAY,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.IntType },
                navArgument("qrToken")   { type = NavType.StringType },
                navArgument("expiryMs")  { type = NavType.LongType }
            )
        ) {
            QrDisplayScreen(nav,
                it.arguments!!.getInt("sessionId"),
                it.arguments!!.getString("qrToken")!!,
                it.arguments!!.getLong("expiryMs"))
        }
        composable(R.SESSION_REPORT,
            arguments = listOf(navArgument("sessionId") { type = NavType.IntType })
        ) { SessionReportScreen(nav, it.arguments!!.getInt("sessionId")) }
        composable(R.STUDENT_DASH)   { StudentDashboardScreen(nav) }
        composable(R.QR_SCANNER)     { QrScannerScreen(nav) }
    }
}
