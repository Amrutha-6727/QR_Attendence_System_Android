package com.attendance.qr.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.attendance.qr.ui.components.PrimaryButton
import com.attendance.qr.ui.components.ScreenCard
import com.attendance.qr.ui.components.SecondaryButton
import com.attendance.qr.ui.components.SectionTitle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleSelectionScreen(
    onStudent: () -> Unit,
    onAdmin: () -> Unit,
    onServerSettings: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QR Attendance") },
                actions = {
                    IconButton(onClick = onServerSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Server settings")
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
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ScreenCard(modifier = Modifier.padding(bottom = 16.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    SectionTitle(
                        title = "Welcome",
                        subtitle = "Choose how you want to sign in.",
                    )
                    PrimaryButton(
                        text = "Student",
                        onClick = onStudent,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                    SecondaryButton(text = "Admin", onClick = onAdmin)
                }
            }

            Text(
                "Students scan classroom QR codes. Admins manage attendance and settings.",
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}
