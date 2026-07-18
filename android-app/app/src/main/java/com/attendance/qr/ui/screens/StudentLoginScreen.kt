package com.attendance.qr.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.attendance.qr.data.AppContainer
import com.attendance.qr.data.AttendanceRepository
import com.attendance.qr.ui.components.ErrorBanner
import com.attendance.qr.ui.components.LabeledField
import com.attendance.qr.ui.components.PrimaryButton
import com.attendance.qr.ui.components.ScreenCard
import com.attendance.qr.ui.components.SecondaryButton
import com.attendance.qr.ui.components.SectionTitle
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentLoginScreen(
    container: AppContainer,
    initialRollNo: String,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    var rollNo by remember(initialRollNo) { mutableStateOf(initialRollNo) }
    val scope = rememberCoroutineScope()
    val repository = remember { AttendanceRepository(container) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var registeredStudents by remember { mutableStateOf<List<com.attendance.qr.data.StudentListRow>>(emptyList()) }
    var suggestionsOpen by remember { mutableStateOf(false) }
    var listError by remember { mutableStateOf<String?>(null) }

    val filteredStudents = registeredStudents.filter { student ->
        val query = rollNo.trim()
        if (query.isBlank()) return@filter false
        val rollMatches = student.universityRollNo?.contains(query, ignoreCase = true) == true
        val nameMatches = student.name?.contains(query, ignoreCase = true) == true
        rollMatches || nameMatches
    }

    LaunchedEffect(Unit) {
        runCatching {
            repository.loadRegisteredStudents()
        }.onSuccess { students ->
            registeredStudents = students
            listError = null
        }.onFailure {
            listError = repository.apiErrorMessage(it)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Login") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
        ) {
            ScreenCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    SectionTitle(
                        title = "Enter roll number",
                        subtitle = "Use your university roll number (e.g. CSE-001).",
                    )
                    LabeledField(
                        label = "University Roll Number",
                        value = rollNo,
                        onValueChange = {
                            rollNo = it
                            suggestionsOpen = it.isNotBlank()
                        },
                    )
                    if (filteredStudents.isNotEmpty() && suggestionsOpen) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .padding(vertical = 8.dp),
                        ) {
                            items(filteredStudents) { student ->
                                Text(
                                    text = "${student.universityRollNo} — ${student.name.orEmpty()}",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable {
                                            rollNo = student.universityRollNo.orEmpty()
                                            suggestionsOpen = false
                                        }
                                        .padding(vertical = 8.dp),
                                )
                            }
                        }
                    }
                    listError?.let { ErrorBanner(it) }
                    error?.let { ErrorBanner(it) }
                    PrimaryButton(
                        text = if (loading) "Checking..." else "Continue",
                        enabled = rollNo.isNotBlank() && !loading,
                        onClick = {
                            scope.launch {
                                loading = true
                                error = null
                                runCatching {
                                    // Validate roll number exists on server
                                    repository.loadProfile(rollNo)
                                }.onSuccess { profile ->
                                    container.preferences.setStudentRollNo(rollNo)
                                    onContinue()
                                }.onFailure {
                                    error = repository.apiErrorMessage(it)
                                }
                                loading = false
                            }
                        },
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    SecondaryButton(
                        text = "Back",
                        onClick = onBack,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
    }
}
