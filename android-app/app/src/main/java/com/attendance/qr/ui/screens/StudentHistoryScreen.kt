package com.attendance.qr.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.attendance.qr.data.AttendanceRecord
import com.attendance.qr.data.AttendanceRepository
import com.attendance.qr.ui.components.ErrorBanner
import com.attendance.qr.ui.components.LoadingBlock
import com.attendance.qr.ui.components.ScreenCard
import com.attendance.qr.ui.components.SectionTitle

@Composable
fun StudentHistoryScreen(
    rollNo: String,
    repository: AttendanceRepository,
    refreshKey: Int,
) {
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var summary by remember { mutableStateOf<String?>(null) }
    var rows by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }

    LaunchedEffect(rollNo, refreshKey) {
        if (rollNo.isBlank()) {
            error = "Roll number is not set."
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        runCatching {
            repository.loadStudentAttendance(rollNo)
        }.onSuccess { data ->
            summary = "Attendance: ${data.attendancePercentage ?: 0}% (${data.presentDays ?: 0}/${data.totalClasses ?: 0})"
            rows = data.attendanceRecords.orEmpty()
        }.onFailure {
            error = repository.apiErrorMessage(it)
            rows = emptyList()
        }
        loading = false
    }

    when {
        loading -> LoadingBlock("Loading attendance history...")
        else -> {
            ScreenCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle(title = "My Attendance History", subtitle = summary)
                    error?.let { ErrorBanner(it) }
                    if (rows.isEmpty() && error == null) {
                        Text("No attendance records yet.")
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(rows) { row ->
                                HistoryRow(row)
                                Divider(modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(row: AttendanceRecord) {
    val distance = row.distanceFromClass ?: row.distance
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("${row.date.orEmpty()}  ${row.time.orEmpty()}", fontWeight = FontWeight.SemiBold)
        Text("Status: ${row.status.orEmpty()}")
        distance?.let { Text("Distance: ${it.toInt()} m") }
    }
}
