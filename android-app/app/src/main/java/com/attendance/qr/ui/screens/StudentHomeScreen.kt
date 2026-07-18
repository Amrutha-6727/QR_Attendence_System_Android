package com.attendance.qr.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.attendance.qr.data.AppContainer
import com.attendance.qr.data.AttendanceRepository
import kotlinx.coroutines.launch

private enum class StudentTab { Scan, History, Profile }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    rollNo: String,
    container: AppContainer,
    apiBaseUrl: String,
    onLogout: () -> Unit,
) {
    val repository = remember { AttendanceRepository(container) }
    var tab by remember { mutableStateOf(StudentTab.Scan) }
    var historyRefreshKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Dashboard") },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            container.preferences.clearStudentRollNo()
                            onLogout()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                },
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == StudentTab.Scan,
                    onClick = { tab = StudentTab.Scan },
                    icon = { Icon(Icons.Default.QrCodeScanner, null) },
                    label = { Text("Scan") },
                )
                NavigationBarItem(
                    selected = tab == StudentTab.History,
                    onClick = { tab = StudentTab.History },
                    icon = { Icon(Icons.Default.History, null) },
                    label = { Text("History") },
                )
                NavigationBarItem(
                    selected = tab == StudentTab.Profile,
                    onClick = { tab = StudentTab.Profile },
                    icon = { Icon(Icons.Default.Person, null) },
                    label = { Text("Profile") },
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Text("Logged in as $rollNo", modifier = Modifier.padding(bottom = 12.dp))
            when (tab) {
                StudentTab.Scan -> StudentScanScreen(
                    rollNo = rollNo,
                    repository = repository,
                    apiBaseUrl = apiBaseUrl,
                    onHistoryRefresh = { historyRefreshKey++ },
                )
                StudentTab.History -> StudentHistoryScreen(
                    rollNo = rollNo,
                    repository = repository,
                    refreshKey = historyRefreshKey,
                )
                StudentTab.Profile -> StudentProfileScreen(
                    rollNo = rollNo,
                    repository = repository,
                    apiBaseUrl = apiBaseUrl,
                )
            }
        }
    }
}
