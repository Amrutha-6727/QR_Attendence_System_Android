package com.attendance.qr.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.attendance.qr.data.AppContainer
import com.attendance.qr.ui.components.ErrorBanner
import com.attendance.qr.ui.components.LabeledField
import com.attendance.qr.ui.components.PrimaryButton
import com.attendance.qr.ui.components.ScreenCard
import com.attendance.qr.ui.components.SecondaryButton
import com.attendance.qr.ui.components.SectionTitle
import kotlinx.coroutines.launch

private const val ADMIN_TOKEN = "Hello@123"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onSuccess: () -> Unit,
) {
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Login") },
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
                        title = "Admin access",
                        subtitle = "Enter the admin password to open the dashboard.",
                    )
                    LabeledField(
                        label = "Password",
                        value = password,
                        onValueChange = { password = it },
                    )
                    error?.let { ErrorBanner(it) }
                    PrimaryButton(
                        text = "Login",
                        onClick = {
                            if (password == ADMIN_TOKEN) {
                                scope.launch {
                                    container.preferences.setAdminToken(ADMIN_TOKEN)
                                    onSuccess()
                                }
                            } else {
                                error = "Invalid admin password."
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
