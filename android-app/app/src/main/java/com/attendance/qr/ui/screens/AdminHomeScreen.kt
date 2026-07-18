package com.attendance.qr.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.attendance.qr.data.*
import com.attendance.qr.ui.components.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class AdminTab(val title: String, val icon: ImageVector) {
    Qr("Generate QR", Icons.Default.QrCode),
    Range("Filter by Range", Icons.Default.Percent),
    Search("Search Student", Icons.Default.Search),
    AddStudent("Add Student", Icons.Default.PersonAdd),
    Face("Face Management", Icons.Default.Face),
    ByDate("Attendance by Date", Icons.Default.CalendarMonth),
    Location("College Location", Icons.Default.LocationOn),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    container: AppContainer,
    apiBaseUrl: String,
    onLogout: () -> Unit,
) {
    val repository = remember { AttendanceRepository(container) }
    var tab by remember { mutableStateOf(AdminTab.Qr) }
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Admin Menu",
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Divider(modifier = Modifier.padding(bottom = 8.dp))
                
                AdminTab.entries.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.title) },
                        selected = tab == item,
                        onClick = {
                            tab = item
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(item.icon, contentDescription = null) },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
                
                Spacer(Modifier.weight(1f))
                Divider()
                NavigationDrawerItem(
                    label = { Text("Logout") },
                    selected = false,
                    onClick = {
                        scope.launch {
                            container.preferences.clearAdminToken()
                            onLogout()
                        }
                    },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(tab.title) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    }
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 12.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                ) {
                    when (tab) {
                        AdminTab.Qr -> AdminQrTab(repository, apiBaseUrl)
                        AdminTab.Range -> AdminRangeTab(repository)
                        AdminTab.Search -> AdminSearchTab(repository, apiBaseUrl)
                        AdminTab.AddStudent -> AdminAddStudentTab(repository)
                        AdminTab.Face -> AdminFaceTab(repository, apiBaseUrl)
                        AdminTab.ByDate -> AdminByDateTab(repository)
                        AdminTab.Location -> AdminLocationTab(repository)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminQrTab(repository: AttendanceRepository, apiBaseUrl: String) {
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var qr by remember { mutableStateOf<QrGenerateResponse?>(null) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Generate QR", "Display this QR in the classroom.")
            error?.let { ErrorBanner(it) }
            PrimaryButton(
                text = if (loading) "Generating..." else "Generate QR Code",
                enabled = !loading,
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        runCatching { repository.generateQr() }
                            .onSuccess { qr = it }
                            .onFailure { error = repository.apiErrorMessage(it) }
                        loading = false
                    }
                },
            )
            qr?.let { response ->
                val imageUrl = resolveAssetUrl(apiBaseUrl, response.qrImage.orEmpty())
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "QR code",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .padding(top = 12.dp),
                    contentScale = ContentScale.Fit,
                )
                KeyValueRow("Session ID", response.sessionId.orEmpty())
                KeyValueRow("Expires in", "${(response.expiresIn ?: 0) / 1000}s")
            }
        }
    }
}

@Composable
private fun AdminRangeTab(repository: AttendanceRepository) {
    var min by remember { mutableStateOf("0") }
    var max by remember { mutableStateOf("100") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var rows by remember { mutableStateOf<List<StudentRangeRow>>(emptyList()) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Filter by attendance %")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledField("Min", min, Modifier.weight(1f)) { min = it }
                LabeledField("Max", max, Modifier.weight(1f)) { max = it }
            }
            error?.let { ErrorBanner(it) }
            PrimaryButton(
                text = if (loading) "Searching..." else "Search",
                enabled = !loading,
                onClick = {
                    scope.launch {
                        loading = true
                        runCatching {
                            repository.studentsByRange(min.toInt(), max.toInt())
                        }.onSuccess { rows = it }.onFailure { error = repository.apiErrorMessage(it) }
                        loading = false
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            )
            rows.forEach { row ->
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("${row.universityRollNo} — ${row.name}")
                Text("${row.attendancePercentage}% (${row.presentDays}/${row.totalClasses})")
            }
        }
    }
}

@Composable
private fun AdminSearchTab(repository: AttendanceRepository, apiBaseUrl: String) {
    var rollNo by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var summary by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<StudentProfileData?>(null) }
    var rows by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Search student", "Enter roll number to view profile and history.")
            LabeledField("Roll number", rollNo) { rollNo = it }
            error?.let { ErrorBanner(it) }
            PrimaryButton(
                text = if (loading) "Searching..." else "Search",
                enabled = !loading,
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        runCatching {
                            val data = repository.loadStudentAttendance(rollNo)
                            val p = repository.loadProfile(rollNo)
                            data to p
                        }.onSuccess { (data, p) ->
                            summary = "Attendance: ${data.attendancePercentage}% (${data.presentDays}/${data.totalClasses})"
                            rows = data.attendanceRecords.orEmpty()
                            profile = p
                        }.onFailure {
                            error = repository.apiErrorMessage(it)
                            rows = emptyList()
                            profile = null
                        }
                        loading = false
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            )

            profile?.let { p ->
                Divider(modifier = Modifier.padding(vertical = 12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val rawPhoto = p.personalInfo?.profilePicture.orEmpty()
                    val bitmap = remember(rawPhoto) { decodeBase64(rawPhoto) }
                    
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        AsyncImage(
                            model = resolveAssetUrl(apiBaseUrl, rawPhoto),
                            contentDescription = null,
                            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop,
                            error = rememberVectorPainter(Icons.Default.Person)
                        )
                    }

                    Column {
                        Text(p.personalInfo?.fullName ?: "Unknown", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("${p.academicInfo?.department} · Section ${p.academicInfo?.section}", style = MaterialTheme.typography.bodySmall)
                        summary?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp)) }
                    }
                }

                if (rows.isNotEmpty()) {
                    Text("Recent Records:", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                    rows.take(10).forEach { row ->
                        Divider(modifier = Modifier.padding(vertical = 4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${row.date} ${row.time}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = row.status?.uppercase() ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (row.status == "present") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAddStudentTab(repository: AttendanceRepository) {
    var rollNo by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("") }
    var section by remember { mutableStateOf("") }
    var classRoll by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Add student", "Register a new student in the system.")
            
            LabeledField("University Roll Number *", rollNo) { rollNo = it }
            LabeledField("Full Name *", name) { name = it }
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledField("Department", dept, Modifier.weight(1.2f)) { dept = it }
                LabeledField("Section", section, Modifier.weight(0.8f)) { section = it }
            }
            
            LabeledField("Class Roll No", classRoll) { classRoll = it }
            LabeledField("Email", email) { email = it }
            LabeledField("Contact Number", phone) { phone = it }

            error?.let { ErrorBanner(it) }
            success?.let { SuccessBanner(it) }

            PrimaryButton(
                text = if (loading) "Adding..." else "Add Student",
                enabled = !loading && rollNo.isNotBlank() && name.isNotBlank(),
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        success = null
                        runCatching {
                            repository.createStudent(
                                CreateStudentRequest(
                                    rollNo = rollNo,
                                    name = name,
                                    department = dept.ifBlank { null },
                                    section = section.ifBlank { null },
                                    classRollNo = classRoll.ifBlank { null },
                                    email = email.ifBlank { null },
                                    contactNumber = phone.ifBlank { null }
                                )
                            )
                        }.onSuccess {
                            success = it
                            rollNo = ""; name = ""; dept = ""; section = ""; classRoll = ""; email = ""; phone = ""
                        }.onFailure {
                            error = repository.apiErrorMessage(it)
                        }
                        loading = false
                    }
                },
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
private fun AdminFaceTab(repository: AttendanceRepository, apiBaseUrl: String) {
    var rollNo by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var resetting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    var profile by remember { mutableStateOf<StudentProfileData?>(null) }
    var faceStatus by remember { mutableStateOf<StudentFaceStatusData?>(null) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("Face Management", "Look up a student and reset their face registration.")
            LabeledField("Roll number", rollNo) { rollNo = it }
            error?.let { ErrorBanner(it) }
            success?.let { SuccessBanner(it) }
            
            PrimaryButton(
                text = if (loading) "Searching..." else "Look Up Student",
                enabled = !loading,
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        success = null
                        runCatching { 
                            val p = repository.loadProfile(rollNo)
                            val f = repository.loadFaceStatus(rollNo)
                            p to f
                        }.onSuccess { (p, f) ->
                            profile = p
                            faceStatus = f
                        }.onFailure {
                            error = repository.apiErrorMessage(it)
                            profile = null
                            faceStatus = null
                        }
                        loading = false
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            )

            profile?.let { p ->
                Divider(modifier = Modifier.padding(vertical = 12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${p.universityRollNo}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${p.personalInfo?.fullName}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${p.academicInfo?.department} · ${p.academicInfo?.section}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                    
                    if (faceStatus?.faceRegistered == true) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Registered",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Profile Image Card
                    Card(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val rawData = p.personalInfo?.profilePicture.orEmpty()
                        val bitmap = remember(rawData) { decodeBase64(rawData) }

                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Face registration",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            AsyncImage(
                                model = resolveAssetUrl(apiBaseUrl, rawData),
                                contentDescription = "Face registration",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                error = rememberVectorPainter(Icons.Default.Person)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "REGISTRATION STATUS",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            if (faceStatus?.faceRegistered == true) "Enrolled and locked" else "Not enrolled",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            "REGISTERED ON",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            p.personalInfo?.faceRegisteredAt ?: "—",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                if (faceStatus?.faceRegistered == true) {
                    Button(
                        onClick = {
                            scope.launch {
                                resetting = true
                                error = null
                                runCatching { repository.resetFaceRegistration(rollNo) }
                                    .onSuccess { 
                                        success = it
                                        faceStatus = faceStatus?.copy(faceRegistered = false)
                                    }
                                    .onFailure { error = repository.apiErrorMessage(it) }
                                resetting = false
                            }
                        },
                        modifier = Modifier.padding(top = 16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        enabled = !resetting
                    ) {
                        Icon(Icons.Default.LockOpen, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (resetting) "Resetting..." else "Reset Face Registration")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminByDateTab(repository: AttendanceRepository) {
    val initialDate = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
    var date by remember { mutableStateOf(initialDate) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var rows by remember { mutableStateOf<List<AttendanceRecord>>(emptyList()) }
    val scope = rememberCoroutineScope()

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle("View by date")
            LabeledField("Date (YYYY-MM-DD)", date) { date = it }
            error?.let { ErrorBanner(it) }
            PrimaryButton(
                text = if (loading) "Loading..." else "View Attendance",
                enabled = !loading,
                onClick = {
                    scope.launch {
                        loading = true
                        runCatching { repository.attendanceByDate(date) }
                            .onSuccess { rows = it }
                            .onFailure {
                                error = repository.apiErrorMessage(it)
                                rows = emptyList()
                            }
                        loading = false
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            )
            if (rows.isEmpty() && error == null && !loading) {
                Text("No records loaded yet.", modifier = Modifier.padding(top = 8.dp))
            }
            rows.forEach { row ->
                Divider(modifier = Modifier.padding(vertical = 6.dp))
                Text("${row.universityRollNo} — ${row.name} — ${row.status}")
            }
        }
    }
}

@Composable
private fun AdminLocationTab(repository: AttendanceRepository) {
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var maxDistance by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var success by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        runCatching { repository.getLocationSettings() }
            .onSuccess {
                lat = it.latitude.toString()
                lng = it.longitude.toString()
                maxDistance = it.maxDistanceMeters.toString()
            }
            .onFailure { error = repository.apiErrorMessage(it) }
        loading = false
    }

    if (loading) {
        LoadingBlock("Loading location settings...")
        return
    }

    ScreenCard {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionTitle(
                "College location",
                "Students within max distance (meters) are marked present.",
            )
            LabeledField("Latitude", lat) { lat = it }
            LabeledField("Longitude", lng) { lng = it }
            LabeledField("Max distance (meters)", maxDistance) { maxDistance = it }
            error?.let { ErrorBanner(it) }
            success?.let { SuccessBanner(it) }
            PrimaryButton(
                text = if (saving) "Saving..." else "Save settings",
                enabled = !saving,
                onClick = {
                    scope.launch {
                        saving = true
                        runCatching {
                            repository.updateLocationSettings(
                                LocationSettingsRequest(
                                    latitude = lat.toDouble(),
                                    longitude = lng.toDouble(),
                                    maxDistanceMeters = maxDistance.toDouble(),
                                ),
                            )
                        }.onSuccess {
                            lat = it.latitude.toString()
                            lng = it.longitude.toString()
                            maxDistance = it.maxDistanceMeters.toString()
                            success = "Location settings saved."
                        }.onFailure { error = repository.apiErrorMessage(it) }
                        saving = false
                    }
                },
                modifier = Modifier.padding(top = 8.dp),
            )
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
