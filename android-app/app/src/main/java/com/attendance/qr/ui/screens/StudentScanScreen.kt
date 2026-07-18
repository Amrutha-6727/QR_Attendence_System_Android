package com.attendance.qr.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.attendance.qr.data.AttendanceRepository
import com.attendance.qr.ui.components.*
import com.attendance.qr.ui.scanner.QrScannerView
import com.attendance.qr.util.LocationHelper
import com.attendance.qr.util.QrSessionParser
import kotlinx.coroutines.launch

private enum class AttendanceStep { Initial, Face, Qr, Result }

@Composable
fun StudentScanScreen(
    rollNo: String,
    repository: AttendanceRepository,
    apiBaseUrl: String,
    onHistoryRefresh: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by remember { mutableStateOf(AttendanceStep.Initial) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    
    var faceDescriptor by remember { mutableStateOf<List<Double>?>(null) }
    var attendancePhoto by remember { mutableStateOf<String?>(null) }
    
    var resultMessage by remember { mutableStateOf<String?>(null) }
    var resultStatus by remember { mutableStateOf<String?>(null) }
    var resultDistance by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        if (grants.values.all { it }) {
            step = AttendanceStep.Face
            error = null
        } else {
            error = "Camera and location permissions are required."
        }
    }

    fun startFlow() {
        if (rollNo.isBlank()) {
            error = "Roll number is missing. Log in again."
            return
        }
        val needsCamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
        val needsLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
        
        if (needsCamera || needsLocation) {
            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION))
        } else {
            step = AttendanceStep.Face
            error = null
            resultMessage = null
        }
    }

    fun handleQr(raw: String) {
        val sessionId = QrSessionParser.extractSessionId(raw)
        if (sessionId == null) {
            error = "Invalid QR code."
            return
        }

        step = AttendanceStep.Result
        loading = true
        error = null

        scope.launch {
            runCatching {
                val location = LocationHelper.getCurrentLocation(context)
                repository.markAttendance(
                    rollNo = rollNo,
                    sessionId = sessionId,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    faceDescriptor = faceDescriptor,
                    attendancePhoto = attendancePhoto
                )
            }.onSuccess { resp ->
                resultStatus = resp.data?.status ?: "present"
                resultMessage = resp.message ?: "Attendance recorded successfully."
                resultDistance = resp.data?.distanceMeters?.let { "$it meters" }
                onHistoryRefresh()
            }.onFailure {
                error = repository.apiErrorMessage(it)
                step = AttendanceStep.Initial
            }
            loading = false
        }
    }

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            val title = when(step) {
                AttendanceStep.Initial -> "Mark Attendance"
                AttendanceStep.Face -> "Verify Face"
                AttendanceStep.Qr -> "Scan Classroom QR"
                AttendanceStep.Result -> "Attendance Status"
            }
            val subtitle = when(step) {
                AttendanceStep.Initial -> "Start the 2-step verification process."
                AttendanceStep.Face -> "Look at the camera to verify your identity."
                AttendanceStep.Qr -> "Point your camera at the QR code on the screen."
                AttendanceStep.Result -> "Verification complete."
            }
            
            SectionTitle(title, subtitle)

            when (step) {
                AttendanceStep.Initial -> {
                    error?.let { ErrorBanner(it) }
                    PrimaryButton(text = "Start Attendance", onClick = ::startFlow)
                }
                
                AttendanceStep.Face -> {
                    FaceVerificationWebViewScreen(
                        rollNo = rollNo,
                        apiBaseUrl = apiBaseUrl,
                        mode = "verify",
                        modifier = Modifier.height(400.dp),
                        onFaceCaptured = { descriptor, photo ->
                            faceDescriptor = descriptor
                            attendancePhoto = photo
                            step = AttendanceStep.Qr
                        }
                    )
                }

                AttendanceStep.Qr -> {
                    error?.let { ErrorBanner(it) }
                    QrScannerView(enabled = true, onQrDetected = ::handleQr)
                    Text("Scanning for QR code...", modifier = Modifier.padding(top = 8.dp), fontWeight = FontWeight.Medium)
                }

                AttendanceStep.Result -> {
                    if (loading) {
                        LoadingBlock("Submitting attendance...")
                    } else {
                        error?.let { 
                            ErrorBanner(it)
                            PrimaryButton(text = "Try Again", onClick = { step = AttendanceStep.Initial })
                        }
                        resultStatus?.let {
                            SuccessBanner(resultMessage ?: "Success")
                            KeyValueRow("Roll No", rollNo)
                            KeyValueRow("Status", it)
                            resultDistance?.let { dist -> KeyValueRow("Distance", dist) }
                            PrimaryButton(
                                text = "Done",
                                onClick = {
                                    step = AttendanceStep.Initial
                                    resultStatus = null
                                },
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
