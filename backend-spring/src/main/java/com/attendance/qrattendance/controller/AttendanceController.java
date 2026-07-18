package com.attendance.qrattendance.controller;

import com.attendance.qrattendance.config.ClassroomLocation;
import com.attendance.qrattendance.model.Attendance;
import com.attendance.qrattendance.model.StudentProfile;
import com.attendance.qrattendance.model.User;
import com.attendance.qrattendance.repository.AttendanceRepository;
import com.attendance.qrattendance.repository.StudentProfileRepository;
import com.attendance.qrattendance.repository.UserRepository;
import com.attendance.qrattendance.util.FaceUtils;
import com.attendance.qrattendance.util.GeoUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class AttendanceController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClassroomLocation classroomLocation;

    public AttendanceController(
            AttendanceRepository attendanceRepository,
            UserRepository userRepository,
            StudentProfileRepository studentProfileRepository,
            ClassroomLocation classroomLocation) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.classroomLocation = classroomLocation;
    }

    @GetMapping("/api/attendance")
    public ResponseEntity<Map<String, Object>> getAttendanceByRollNo(@RequestParam(required = false) String rollNo) {
        if (rollNo == null || rollNo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Roll number is required"));
        }

        User student = userRepository.findByUniversityRollNo(rollNo).orElse(null);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Student not found"));
        }

        List<Attendance> attendance = attendanceRepository.findByUniversityRollNoOrderByDateDescTimeDesc(rollNo);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "success");
        response.put("name", student.getName());
        response.put("universityRollNo", student.getUniversityRollNo());
        response.put("attendance", attendance);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/attendance")
    public ResponseEntity<Map<String, Object>> markAttendance(@RequestBody Map<String, Object> body) {
        Object rollNoValue = body.get("universityRollNo");
        Object sessionIdValue = body.get("sessionId");
        Object latitudeValue = body.get("latitude");
        Object longitudeValue = body.get("longitude");

        if (rollNoValue == null || sessionIdValue == null || latitudeValue == null || longitudeValue == null) {
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "Missing required fields"));
        }

        String rollNo = rollNoValue.toString().trim();
        String sessionId = sessionIdValue.toString().trim();
        double latitude = Double.parseDouble(latitudeValue.toString());
        double longitude = Double.parseDouble(longitudeValue.toString());
        String deviceFingerprint = body.getOrDefault("deviceFingerprint", "unknown-device").toString();
        String attendancePhoto = body.getOrDefault("attendancePhoto", null) == null ? null : body.get("attendancePhoto").toString();
        List<Double> liveFaceDescriptor = FaceUtils.toDoubleList(body.get("faceDescriptor"));

        if (liveFaceDescriptor == null || liveFaceDescriptor.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Face verification is required. Please complete face verification."
            ));
        }

        User student = userRepository.findByUniversityRollNo(rollNo).orElse(null);
        if (student == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("status", "error", "message", "Student not found"));
        }

        StudentProfile profile = studentProfileRepository.findByUniversityRollNo(rollNo).orElse(null);
        StudentProfile.PersonalInfo personalInfo = profile != null ? profile.getPersonalInfo() : null;
        List<Double> storedFaceDescriptor = personalInfo != null ? personalInfo.getFaceDescriptor() : null;

        if (storedFaceDescriptor == null || storedFaceDescriptor.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Face not registered. Please register your face in your profile before marking attendance."
            ));
        }

        if (liveFaceDescriptor == null || liveFaceDescriptor.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Face verification is required. Please complete face verification."
            ));
        }

        double faceMatchScore;
        try {
            faceMatchScore = FaceUtils.euclideanDistance(storedFaceDescriptor, liveFaceDescriptor);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Invalid face verification data.",
                    "faceMatchScore", null
            ));
        }

        if (!FaceUtils.isMatch(storedFaceDescriptor, liveFaceDescriptor)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Face verification failed. The captured face does not match the registered student.",
                    "faceMatchScore", Math.round(faceMatchScore * 1000.0) / 1000.0
            ));
        }

        double distance = GeoUtils.calculateDistance(
                latitude,
                longitude,
                classroomLocation.getLatitude(),
                classroomLocation.getLongitude());
        boolean withinRange = distance <= classroomLocation.getMaxDistanceMeters();
        String status = withinRange ? "present" : "absent";

        String today = LocalDate.now().toString();
        String currentTime = LocalTime.now().withNano(0).format(TIME_FORMAT);

        if (attendanceRepository.findByUniversityRollNoAndDate(rollNo, today).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", "Attendance already marked for today."
            ));
        }

        Optional<Attendance> existingForDevice = attendanceRepository
                .findByDeviceFingerprintAndDate(deviceFingerprint, today);
        if (existingForDevice.isPresent()) {
            Attendance existing = existingForDevice.get();
            String message = rollNo.equalsIgnoreCase(existing.getUniversityRollNo())
                    ? "Attendance already marked for today on this device."
                    : "This phone has already been used to mark attendance today (roll no: "
                            + existing.getUniversityRollNo() + ").";
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", message));
        }

        Attendance savedAttendance = new Attendance();
        savedAttendance.setName(student.getName());
        savedAttendance.setUniversityRollNo(rollNo);
        savedAttendance.setSection(student.getSection() == null ? "N/A" : student.getSection());
        savedAttendance.setClassRollNo(student.getClassRollNo() == null ? "N/A" : student.getClassRollNo());
        savedAttendance.setDate(today);
        savedAttendance.setTime(currentTime);
        savedAttendance.setLatitude(latitude);
        savedAttendance.setLongitude(longitude);
        savedAttendance.setDistance(distance);
        savedAttendance.setSessionId(sessionId);
        savedAttendance.setDeviceFingerprint(deviceFingerprint);
        savedAttendance.setAttendancePhoto(attendancePhoto);
        savedAttendance.setFaceMatchScore(faceMatchScore);
        savedAttendance.setStatus(status);
        savedAttendance.setStudentId(student.getId());

        attendanceRepository.save(savedAttendance);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("universityRollNo", rollNo);
        data.put("name", student.getName());
        data.put("status", status);
        data.put("distance", Math.round(distance));
        data.put("distanceMeters", String.format("%.2f", distance));
        data.put("faceMatchScore", Math.round(faceMatchScore * 1000.0) / 1000.0);
        data.put("faceVerified", true);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "success");
        response.put("message", withinRange
                ? "Attendance marked successfully! ✓"
                : "You are too far from the classroom ✗");
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/attendance/by-date")
    public ResponseEntity<Map<String, Object>> getAttendanceByDate(@RequestParam(required = false) String date) {
        if (date == null || date.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Date parameter is required"));
        }

        String normalizedDate = date.contains("GMT") || date.contains("T")
                ? LocalDate.parse(date.substring(0, 10)).toString()
                : LocalDate.parse(date).toString();

        List<Attendance> attendance = attendanceRepository.findByDateOrderByUniversityRollNoAsc(normalizedDate);
        return ResponseEntity.ok(Map.of("status", "success", "data", attendance));
    }

    @GetMapping("/api/attendance/dates")
    public Map<String, Object> getAttendanceDates() {
        List<String> dates = attendanceRepository.findAll().stream()
                .map(Attendance::getDate)
                .distinct()
                .sorted()
                .toList();
        return Map.of("status", "success", "data", dates);
    }

    @GetMapping("/api/attendance/check-today/{rollNo}")
    public ResponseEntity<Map<String, Object>> checkToday(@PathVariable String rollNo) {
        String today = LocalDate.now().toString();
        return attendanceRepository.findByUniversityRollNoAndDate(rollNo, today)
                .map(attendance -> {
                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("marked", true);
                    response.put("status", attendance.getStatus());
                    response.put("distance", attendance.getDistance());
                    response.put("date", attendance.getDate());
                    response.put("time", attendance.getTime());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.ok(Map.of(
                        "marked", false,
                        "message", "No attendance marked today"
                )));
    }
}