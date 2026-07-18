# QR Attendance — Android App

Native Android client for the QR-Based Attendance System. It mirrors the web app:

| Role | Features |
|------|----------|
| **Student** | Roll-number login, QR scan, GPS attendance, history, profile |
| **Admin** | QR generation, search student, filter by %, view by date, college location settings |

## Requirements

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Running Spring Boot backend (`backend-spring` on port **8080**)
- Phone/emulator on the same network as the backend (physical device)

## Open & run

1. Start the backend:
   ```bash
   cd backend-spring
   mvn spring-boot:run
   ```
2. Open **`android-app`** in Android Studio.
3. Let Gradle sync, then **Run** on an emulator or device.

## Backend URL

| Device | API base URL |
|--------|----------------|
| Android Emulator | `http://10.0.2.2:8080` (default) |
| Physical phone | `http://<YOUR_PC_LAN_IP>:8080` |

Change this in the app: **home screen → gear icon → Server Settings → Save & Test Connection**.

Windows: find your IP with `ipconfig` (use the IPv4 address of Wi‑Fi).

## Permissions

The app requests **camera** (QR scan) and **location** (geofence attendance), same as the web scanner.

## Admin login

Password: `Hello@123` (same as the web admin dashboard).

## Project structure

```
app/src/main/java/com/attendance/qr/
  data/          Retrofit API + preferences
  ui/screens/    Student & admin Compose screens
  ui/scanner/    CameraX + ML Kit QR scanning
  util/          Session ID parser, GPS helper
```
