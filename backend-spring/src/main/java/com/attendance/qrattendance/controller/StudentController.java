package com.attendance.qrattendance.controller;

import com.attendance.qrattendance.model.Attendance;
import com.attendance.qrattendance.model.User;
import com.attendance.qrattendance.repository.AttendanceRepository;
import com.attendance.qrattendance.repository.StudentProfileRepository;
import com.attendance.qrattendance.repository.UserRepository;
import com.attendance.qrattendance.util.FaceUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.attendance.qrattendance.model.StudentProfile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class StudentController {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    public StudentController(AttendanceRepository attendanceRepository,
                             UserRepository userRepository,
                             StudentProfileRepository studentProfileRepository) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @GetMapping("/api/students/profile")
    public ResponseEntity<Map<String, Object>> getProfile(@RequestParam(required = false) String rollNo) {
        if (rollNo == null || rollNo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }

        return studentProfileRepository.findByUniversityRollNo(rollNo)
                .<ResponseEntity<Map<String, Object>>>map(student -> ResponseEntity.ok(Map.of("data", student)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found")));
    }

    @PutMapping("/api/students/profile")
    public ResponseEntity<Map<String, Object>> updateProfile(@RequestBody Map<String, Object> body) {
        Object rollNoObj = body.get("rollNo");
        if (rollNoObj == null || rollNoObj.toString().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }

        String rollNo = rollNoObj.toString().trim();
        return studentProfileRepository.findByUniversityRollNo(rollNo)
                .<ResponseEntity<Map<String, Object>>>map(student -> {
                    if (body.containsKey("skills")) {
                        student.setSkills(applySkillsUpdate(student.getSkills(), body.get("skills")));
                    }

                    if (hasPersonalUpdate(body)) {
                        StudentProfile.PersonalInfo personal = student.getPersonalInfo();
                        if (personal == null) {
                            personal = new StudentProfile.PersonalInfo();
                        }

                        applyPersonalField(body, "fullName", personal::setFullName);
                        applyPersonalField(body, "email", personal::setEmail);
                        applyPersonalField(body, "contactNumber", personal::setContactNumber);
                        applyPersonalField(body, "address", personal::setAddress);
                        applyPersonalField(body, "dob", personal::setDob);
                        applyPersonalField(body, "gender", personal::setGender);
                        applyPersonalField(body, "linkedin", personal::setLinkedin);
                        applyPersonalField(body, "github", personal::setGithub);

                        student.setPersonalInfo(personal);
                    }

                    studentProfileRepository.save(student);
                    return ResponseEntity.ok(Map.of("status", "success", "data", student));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found")));
    }

    @PutMapping("/api/students/face")
    public ResponseEntity<Map<String, Object>> registerFace(@RequestBody Map<String, Object> body) {
        Object rollNoObj = body.get("rollNo");
        if (rollNoObj == null || rollNoObj.toString().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }

        List<Double> faceDescriptor = FaceUtils.toDoubleList(body.get("faceDescriptor"));
        if (faceDescriptor == null || faceDescriptor.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Face descriptor is required"));
        }

        String rollNo = rollNoObj.toString().trim();
        return studentProfileRepository.findByUniversityRollNo(rollNo)
                .<ResponseEntity<Map<String, Object>>>map(student -> {
                    StudentProfile.PersonalInfo personal = student.getPersonalInfo();
                    if (personal == null) {
                        personal = new StudentProfile.PersonalInfo();
                    }

                    if (personal.getFaceDescriptor() != null && !personal.getFaceDescriptor().isEmpty()) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of(
                                "status", "error",
                                "message", "Face is already registered and locked. Contact your administrator to reset it."
                        ));
                    }

                    personal.setFaceDescriptor(faceDescriptor);
                    personal.setFaceRegisteredAt(Instant.now().toString());

                    Object profilePicture = body.get("profilePicture");
                    if (profilePicture != null && !profilePicture.toString().isBlank()) {
                        personal.setProfilePicture(profilePicture.toString());
                    }

                    student.setPersonalInfo(personal);
                    studentProfileRepository.save(student);

                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("status", "success");
                    response.put("message", "Face registered successfully");
                    response.put("data", Map.of(
                            "universityRollNo", rollNo,
                            "faceRegistered", true,
                            "faceRegisteredAt", personal.getFaceRegisteredAt()
                    ));
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found")));
    }

    @PutMapping("/api/admin/students/{rollNo}/face-reset")
    public ResponseEntity<Map<String, Object>> resetFaceRegistration(@PathVariable String rollNo) {
        if (rollNo == null || rollNo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }

        return studentProfileRepository.findByUniversityRollNo(rollNo.trim())
                .<ResponseEntity<Map<String, Object>>>map(student -> {
                    StudentProfile.PersonalInfo personal = student.getPersonalInfo();
                    if (personal == null) {
                        personal = new StudentProfile.PersonalInfo();
                    }

                    personal.setFaceDescriptor(null);
                    personal.setFaceRegisteredAt(null);
                    personal.setProfilePicture(null);
                    student.setPersonalInfo(personal);
                    studentProfileRepository.save(student);

                    return ResponseEntity.ok(Map.of(
                            "status", "success",
                            "message", "Face registration reset. Student must register again.",
                            "data", Map.of("universityRollNo", rollNo.trim(), "faceRegistered", false)
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found")));
    }

    @PostMapping("/api/admin/students")
    public ResponseEntity<Map<String, Object>> createStudent(@RequestBody Map<String, Object> body) {
        Object rollNoObj = body.get("rollNo");
        Object nameObj = body.get("name");
        if (rollNoObj == null || rollNoObj.toString().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }
        if (nameObj == null || nameObj.toString().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Student name is required"));
        }

        String rollNo = rollNoObj.toString().trim();
        String name = nameObj.toString().trim();
        if (userRepository.findByUniversityRollNo(rollNo).isPresent() || studentProfileRepository.findByUniversityRollNo(rollNo).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "A student with this roll number already exists"));
        }

        User user = new User();
        user.setName(name);
        user.setUniversityRollNo(rollNo);
        user.setSection(body.getOrDefault("section", "").toString().trim());
        user.setClassRollNo(body.getOrDefault("classRollNo", "").toString().trim());
        userRepository.save(user);

        StudentProfile profile = new StudentProfile();
        profile.setUniversityRollNo(rollNo);

        StudentProfile.PersonalInfo personalInfo = new StudentProfile.PersonalInfo();
        personalInfo.setFullName(name);
        personalInfo.setEmail(body.getOrDefault("email", "").toString().trim());
        personalInfo.setContactNumber(body.getOrDefault("contactNumber", "").toString().trim());
        personalInfo.setAddress(body.getOrDefault("address", "").toString().trim());
        profile.setPersonalInfo(personalInfo);

        StudentProfile.AcademicInfo academicInfo = new StudentProfile.AcademicInfo();
        academicInfo.setUniversityName(body.getOrDefault("universityName", "Demo University").toString().trim());
        academicInfo.setClassRollNo(user.getClassRollNo());
        academicInfo.setDepartment(body.getOrDefault("department", "").toString().trim());
        academicInfo.setSection(user.getSection());
        academicInfo.setAttendancePercentage(0d);
        profile.setAcademicInfo(academicInfo);

        StudentProfile.Skills skills = new StudentProfile.Skills();
        skills.setProficiency(Map.of());
        profile.setSkills(skills);

        StudentProfile.Documents documents = new StudentProfile.Documents();
        documents.setFeeReceipts(List.of());
        documents.setGradeSheets(List.of());
        profile.setDocuments(documents);

        studentProfileRepository.save(profile);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "universityRollNo", user.getUniversityRollNo(),
                "section", user.getSection(),
                "classRollNo", user.getClassRollNo()
        ));
        data.put("profile", Map.of(
                "universityRollNo", profile.getUniversityRollNo(),
                "personalInfo", personalInfo,
                "academicInfo", academicInfo
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "status", "success",
                "message", "Student created successfully.",
                "data", data
        ));
    }

    @GetMapping("/api/students/face-status")
    public ResponseEntity<Map<String, Object>> getFaceStatus(@RequestParam(required = false) String rollNo) {
        if (rollNo == null || rollNo.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required"));
        }

        return studentProfileRepository.findByUniversityRollNo(rollNo)
                .<ResponseEntity<Map<String, Object>>>map(student -> {
                    StudentProfile.PersonalInfo personal = student.getPersonalInfo();
                    boolean registered = personal != null
                            && personal.getFaceDescriptor() != null
                            && !personal.getFaceDescriptor().isEmpty();

                    Map<String, Object> data = new LinkedHashMap<>();
                    data.put("universityRollNo", rollNo);
                    data.put("faceRegistered", registered);
                    data.put("faceRegisteredAt", registered ? personal.getFaceRegisteredAt() : null);

                    return ResponseEntity.ok(Map.of("status", "success", "data", data));
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Student not found")));
    }

    private static boolean hasPersonalUpdate(Map<String, Object> body) {
        return body.containsKey("fullName")
                || body.containsKey("email")
                || body.containsKey("contactNumber")
                || body.containsKey("address")
                || body.containsKey("dob")
                || body.containsKey("gender")
                || body.containsKey("linkedin")
                || body.containsKey("github");
    }

    private static StudentProfile.Skills applySkillsUpdate(StudentProfile.Skills existing, Object skillsPayload) {
        StudentProfile.Skills skills = existing != null ? existing : new StudentProfile.Skills();
        if (!(skillsPayload instanceof Map<?, ?> skillsMap)) {
            return skills;
        }

        if (skillsMap.containsKey("programming")) {
            skills.setProgramming(toStringList(skillsMap.get("programming")));
        }
        if (skillsMap.containsKey("tools")) {
            skills.setTools(toStringList(skillsMap.get("tools")));
        }
        if (skillsMap.containsKey("domains")) {
            skills.setDomains(toStringList(skillsMap.get("domains")));
        }
        if (skillsMap.containsKey("softSkills")) {
            skills.setSoftSkills(toStringList(skillsMap.get("softSkills")));
        }

        return skills;
    }

    private static List<String> toStringList(Object value) {
        if (value == null) {
            return List.of();
        }

        if (value instanceof List<?> list) {
            List<String> normalized = new ArrayList<>();
            for (Object item : list) {
                if (item == null) {
                    continue;
                }
                String trimmed = item.toString().trim();
                if (!trimmed.isEmpty()) {
                    normalized.add(trimmed);
                }
            }
            return normalized;
        }

        String trimmed = value.toString().trim();
        return trimmed.isEmpty() ? List.of() : List.of(trimmed);
    }

    private static void applyPersonalField(Map<String, Object> body, String key, java.util.function.Consumer<String> setter) {
        if (body.containsKey(key)) {
            Object value = body.get(key);
            setter.accept(value == null ? null : value.toString().trim());
        }
    }

    @GetMapping("/api/students")
    public ResponseEntity<Map<String, Object>> getRegisteredStudents() {
        List<Map<String, Object>> students = studentProfileRepository.findAll().stream()
                .map(profile -> {
                    String rollNo = profile.getUniversityRollNo();
                    String name = profile.getPersonalInfo() != null && profile.getPersonalInfo().getFullName() != null
                            ? profile.getPersonalInfo().getFullName()
                            : "";
                    Map<String, Object> student = new LinkedHashMap<>();
                    student.put("universityRollNo", rollNo);
                    student.put("name", name);
                    return student;
                })
                .sorted((left, right) -> left.get("universityRollNo").toString()
                        .compareToIgnoreCase(right.get("universityRollNo").toString()))
                .toList();

        return ResponseEntity.ok(Map.of("status", "success", "data", students));
    }

    @GetMapping("/api/students/by-attendance-range")
    public ResponseEntity<Map<String, Object>> getStudentsByAttendanceRange(@RequestParam(required = false) Integer min,
                                                                             @RequestParam(required = false) Integer max) {
        if (min == null || max == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Both min and max parameters are required", "data", List.of()));
        }

        if (min < 0 || min > 100 || max < 0 || max > 100) {
            return ResponseEntity.badRequest().body(Map.of("error", "Percentages must be between 0 and 100", "data", List.of()));
        }

        if (min > max) {
            return ResponseEntity.badRequest().body(Map.of("error", "min cannot be greater than max", "data", List.of()));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, List<Attendance>> grouped = new LinkedHashMap<>();
        for (Attendance attendance : attendanceRepository.findAll()) {
            grouped.computeIfAbsent(attendance.getUniversityRollNo(), key -> new ArrayList<>()).add(attendance);
        }

        for (Map.Entry<String, List<Attendance>> entry : grouped.entrySet()) {
            List<Attendance> records = entry.getValue();
            long presentDays = records.stream().filter(record -> "present".equalsIgnoreCase(record.getStatus())).count();
            int totalClasses = records.size();
            int attendancePercentage = totalClasses == 0 ? 0 : Math.round((float) presentDays * 100 / totalClasses);

            if (attendancePercentage >= min && attendancePercentage <= max) {
                User user = userRepository.findByUniversityRollNo(entry.getKey()).orElse(null);
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("universityRollNo", entry.getKey());
                row.put("name", user != null ? user.getName() : "Unknown");
                row.put("section", user != null && user.getSection() != null ? user.getSection() : "N/A");
                row.put("attendancePercentage", attendancePercentage);
                row.put("presentDays", presentDays);
                row.put("totalClasses", totalClasses);
                result.add(row);
            }
        }

        return ResponseEntity.ok(Map.of("status", "success", "data", result));
    }

    @GetMapping("/api/students/{rollno}/attendance")
    public ResponseEntity<Map<String, Object>> getStudentAttendance(@PathVariable String rollno) {
        if (rollno == null || rollno.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Roll number is required", "data", null));
        }

        List<Attendance> attendanceRecords = attendanceRepository.findByUniversityRollNoOrderByDateDesc(rollno);

        long presentDays = attendanceRecords.stream().filter(record -> "present".equalsIgnoreCase(record.getStatus())).count();
        int totalClasses = attendanceRecords.size();
        int attendancePercentage = totalClasses == 0 ? 0 : Math.round((float) presentDays * 100 / totalClasses);

        List<Map<String, Object>> formattedRecords = attendanceRecords.stream()
                .map(record -> {
                    Map<String, Object> mapped = new LinkedHashMap<>();
                    mapped.put("date", record.getDate());
                    mapped.put("time", record.getTime());
                    mapped.put("status", record.getStatus());
                    mapped.put("distanceFromClass", record.getDistance());
                    mapped.put("latitude", record.getLatitude());
                    mapped.put("longitude", record.getLongitude());
                    return mapped;
                })
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("universityRollNo", rollno);
        data.put("attendancePercentage", attendancePercentage);
        data.put("presentDays", presentDays);
        data.put("totalClasses", totalClasses);
        data.put("attendanceRecords", formattedRecords);

        return ResponseEntity.ok(Map.of("status", "success", "data", data));
    }
}