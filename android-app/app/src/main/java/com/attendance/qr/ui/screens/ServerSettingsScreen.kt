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
import com.attendance.qr.ui.components.SuccessBanner
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerSettingsScreen(
    container: AppContainer,
    initialUrl: String,
    onBack: () -> Unit,
) {
    var apiUrl by remember(initialUrl) { mutableStateOf(initialUrl) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    var testing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Server Settings") },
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
                        title = "Backend URL",
                        subtitle = "Emulator: http://10.0.2.2:8080. Physical device: http://YOUR_PC_IP:8080",
                    )
                    LabeledField(
                        label = "API base URL",
                        value = apiUrl,
                        onValueChange = { apiUrl = it },
                    )
                    error?.let { ErrorBanner(it) }
                    success?.let { SuccessBanner(it) }
                    PrimaryButton(
                        text = if (testing) "Testing..." else "Save & Test Connection",
                        enabled = !testing,
                        onClick = {
                            scope.launch {
                                testing = true
                                error = null
                                success = null
                                runCatching {
                                    container.preferences.setApiBaseUrl(apiUrl)
                                    container.testConnection().getOrThrow()
                                }.onSuccess {
                                    success = "Connected to backend successfully."
                                }.onFailure {
                                    error = it.message ?: "Connection failed."
                                }
                                testing = false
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
