package com.attendance.qr.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.attendance.qr.data.AttendanceRepository
import com.attendance.qr.data.StudentProfileData
import com.attendance.qr.data.UpdateProfileRequest
import com.attendance.qr.ui.components.*
import kotlinx.coroutines.launch

@Composable
fun StudentProfileScreen(
    rollNo: String,
    repository: AttendanceRepository,
    apiBaseUrl: String,
) {
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var registering by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<StudentProfileData?>(null) }
    var profileImageUrl by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf(false) }
    var capturingFace by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    fun bindForm(data: StudentProfileData?) {
        fullName = data?.personalInfo?.fullName.orEmpty()
        email = data?.personalInfo?.email.orEmpty()
        contactNumber = data?.personalInfo?.contactNumber.orEmpty()
        address = data?.personalInfo?.address.orEmpty()
    }

    suspend fun reload() {
        loading = true
        runCatching { repository.loadProfile(rollNo) }
            .onSuccess {
                profile = it
                profileImageUrl = it.personalInfo?.profilePicture?.takeIf { it.isNotBlank() }
                bindForm(it)
                android.util.Log.d("StudentProfile", "Profile loaded. Photo present: ${it.personalInfo?.profilePicture?.isNotBlank() == true}")
            }
            .onFailure { error = repository.apiErrorMessage(it) }
        loading = false
    }

    LaunchedEffect(rollNo) {
        if (rollNo.isBlank()) {
            error = "Roll number is not set."
            loading = false
            return@LaunchedEffect
        }
        reload()
    }

    if (capturingFace) {
        AlertDialog(
            onDismissRequest = { capturingFace = false },
            title = { Text("Face Registration") },
            text = {
                Box(modifier = Modifier.fillMaxWidth().height(400.dp)) {
                    FaceVerificationWebViewScreen(
                        rollNo = rollNo,
                        apiBaseUrl = apiBaseUrl,
                        mode = "capture",
                        onFaceCaptured = { descriptor, photo ->
                             capturingFace = false
                             profileImageUrl = photo
                             profile = profile?.copy(
                                 personalInfo = profile?.personalInfo?.copy(profilePicture = photo)
                                     ?: com.attendance.qr.data.PersonalInfo(profilePicture = photo)
                             )
                             scope.launch {
                                 registering = true
                                 error = null
                                 runCatching { repository.registerFace(rollNo, descriptor, photo) }
                                     .onSuccess { 
                                         success = it
                                         reload()
                                     }
                                     .onFailure { error = repository.apiErrorMessage(it) }
                                 registering = false
                             }
                        }
                    )
                }
            },
            confirmButton = {}
        )
    }

    if (loading) {
        LoadingBlock("Loading profile...")
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            ScreenCard(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionTitle(title = "My Profile", subtitle = rollNo)
                    error?.let { ErrorBanner(it) }
                    success?.let { SuccessBanner(it) }

                    if (!editing) {
                        profile?.academicInfo?.department?.let { KeyValueRow("Department", it) }
                        profile?.academicInfo?.section?.let { KeyValueRow("Section", it) }
                        KeyValueRow("Name", profile?.personalInfo?.fullName.orEmpty().ifBlank { "—" })
                        KeyValueRow("Email", profile?.personalInfo?.email.orEmpty().ifBlank { "—" })
                        KeyValueRow("Phone", profile?.personalInfo?.contactNumber.orEmpty().ifBlank { "—" })
                        PrimaryButton(
                            text = "Edit Profile",
                            onClick = {
                                bindForm(profile)
                                editing = true
                                success = null
                            },
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    } else {
                        LabeledField("Full name", fullName) { fullName = it }
                        LabeledField("Email", email) { email = it }
                        LabeledField("Contact number", contactNumber) { contactNumber = it }
                        LabeledField("Address", address, singleLine = false) { address = it }
                        PrimaryButton(
                            text = if (saving) "Saving..." else "Save",
                            enabled = !saving,
                            onClick = {
                                scope.launch {
                                    saving = true
                                    error = null
                                    runCatching {
                                        repository.updateProfile(
                                            UpdateProfileRequest(
                                                rollNo = rollNo,
                                                fullName = fullName.ifBlank { null },
                                                email = email.ifBlank { null },
                                                contactNumber = contactNumber.ifBlank { null },
                                                address = address.ifBlank { null },
                                            ),
                                        )
                                    }.onSuccess {
                                        profile = it
                                        bindForm(it)
                                        editing = false
                                        success = "Profile updated."
                                    }.onFailure {
                                        error = repository.apiErrorMessage(it)
                                    }
                                    saving = false
                                }
                            },
                            modifier = Modifier.padding(top = 12.dp),
                        )
                        SecondaryButton(text = "Cancel", onClick = { editing = false })
                    }
                }
            }

            // Face Recognition Section
            ScreenCard(modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Face, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Face recognition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        
                        if (profile?.personalInfo?.faceRegisteredAt != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Registered & Locked", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (profile?.personalInfo?.faceRegisteredAt != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            val rawData = (profile?.personalInfo?.profilePicture ?: profileImageUrl).orEmpty()
                            val bitmap = remember(rawData) { decodeBase64(rawData) }

                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Registered Face",
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                val context = LocalContext.current
                                val imgUrl = resolveAssetUrl(apiBaseUrl, rawData)
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(imgUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Registered Face",
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentScale = ContentScale.Crop,
                                    error = rememberVectorPainter(Icons.Default.Person),
                                    placeholder = rememberVectorPainter(Icons.Default.Face)
                                )
                                
                                if (rawData.isNotEmpty()) {
                                    Text(
                                        text = "Photo format error",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                            
                            Spacer(Modifier.height(16.dp))
                            Text(
                                "Your face is enrolled and locked. You cannot change it yourself — this prevents proxy attendance by swapping faces.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Text(
                                "Registered on ${profile?.personalInfo?.faceRegisteredAt}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            
                            Card(
                                modifier = Modifier.padding(top = 16.dp).fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Need to update your photo? Ask your administrator to reset your face registration.", 
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            "You haven't registered your face yet. Face verification is required for marking attendance.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        PrimaryButton(
                            text = if (registering) "Registering..." else "Register Face",
                            enabled = !registering,
                            onClick = { capturingFace = true },
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun decodeBase64(rawData: String): Bitmap? {
    if (rawData.isBlank()) return null
    return try {
        val pureBase64 = if (rawData.contains(",")) {
            rawData.split(",")[1]
        } else {
            rawData
        }
        val decodedBytes = Base64.decode(pureBase64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        null
    }
}

private fun resolveAssetUrl(baseUrl: String, path: String): String {
    val trimmedPath = path.trim()
    if (trimmedPath.isBlank()) return ""
    
    // Handle Data URLs or full URLs
    if (trimmedPath.startsWith("http", ignoreCase = true) || 
        trimmedPath.startsWith("data:", ignoreCase = true)) {
        return trimmedPath
    }
    
    // Handle raw base64 that might be missing the data: prefix
    if (trimmedPath.length > 100 && !trimmedPath.contains("/") && !trimmedPath.contains(":")) {
        return "data:image/jpeg;base64,$trimmedPath"
    }
    
    val base = baseUrl.trimEnd('/')
    val normalized = if (trimmedPath.startsWith("/")) trimmedPath else "/$trimmedPath"
    return "$base$normalized"
}
