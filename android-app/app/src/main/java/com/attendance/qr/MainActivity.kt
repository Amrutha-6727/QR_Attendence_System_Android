package com.attendance.qr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.attendance.qr.ui.screens.*
import com.attendance.qr.ui.theme.QRAttendanceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as AttendanceApp).container

        setContent {
            QRAttendanceTheme {
                val navController = rememberNavController()
                val apiBaseUrl by container.preferences.apiBaseUrl.collectAsState(
                    initial = BuildConfig.DEFAULT_API_BASE,
                )
                val studentRollNo by container.preferences.studentRollNo.collectAsState(initial = "")
                val adminToken by container.preferences.adminToken.collectAsState(initial = "")
                var startDestination by remember {
                    mutableStateOf(
                        when {
                            studentRollNo.isNotBlank() -> "student_home"
                            adminToken.isNotBlank() -> "admin_home"
                            else -> "role"
                        },
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination,
                ) {
                    composable("role") {
                        RoleSelectionScreen(
                            onStudent = { navController.navigate("student_login") },
                            onAdmin = { navController.navigate("admin_login") },
                            onServerSettings = { navController.navigate("server_settings") },
                        )
                    }
                    composable("server_settings") {
                        ServerSettingsScreen(
                            container = container,
                            initialUrl = apiBaseUrl,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable("student_login") {
                        StudentLoginScreen(
                            container = container,
                            initialRollNo = studentRollNo,
                            onBack = { navController.popBackStack() },
                            onContinue = {
                                startDestination = "student_home"
                                navController.navigate("student_home") {
                                    popUpTo("role") { inclusive = false }
                                }
                            },
                        )
                    }
                    composable("student_home") {
                        if (studentRollNo.isBlank()) {
                            LaunchedEffect(Unit) {
                                navController.navigate("student_login") {
                                    popUpTo("student_home") { inclusive = true }
                                }
                            }
                        } else {
                            StudentHomeScreen(
                                rollNo = studentRollNo,
                                container = container,
                                apiBaseUrl = apiBaseUrl,
                                onLogout = {
                                    startDestination = "role"
                                    navController.navigate("role") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                            )
                        }
                    }
                    composable("admin_login") {
                        AdminLoginScreen(
                            container = container,
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                startDestination = "admin_home"
                                navController.navigate("admin_home") {
                                    popUpTo("role") { inclusive = false }
                                }
                            },
                        )
                    }
                    composable("admin_home") {
                        if (adminToken.isBlank()) {
                            LaunchedEffect(Unit) {
                                navController.navigate("admin_login") {
                                    popUpTo("admin_home") { inclusive = true }
                                }
                            }
                        } else {
                            AdminHomeScreen(
                                container = container,
                                apiBaseUrl = apiBaseUrl,
                                onLogout = {
                                    startDestination = "role"
                                    navController.navigate("role") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
