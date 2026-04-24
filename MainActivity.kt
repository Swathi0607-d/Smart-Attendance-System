package com.attendance.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.attendance.tracker.navigation.AppNavigation
import com.attendance.tracker.ui.theme.SmartAttendanceTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SmartAttendanceTrackerTheme {
                AppNavigation()
            }
        }
    }
}
