package com.attendance.qrattendance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.util.UUID;

@Entity
@Table(name = "attendance", uniqueConstraints = {
        @UniqueConstraint(name = "uk_attendance_student_date", columnNames = {"university_roll_no", "date"}),
        @UniqueConstraint(name = "uk_attendance_device_date", columnNames = {"device_fingerprint", "date"})
})
public class Attendance {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(nullable = false)
    private String name;

    @Column(name = "university_roll_no", nullable = false)
    private String universityRollNo;
    @Column(name = "student_section")
    private String section;
    @Column(name = "class_roll_no")
    private String classRollNo;

    @Column(nullable = false)
    private String date;
    @Column(nullable = false)
    private String time;
    private Double latitude;
    private Double longitude;
    private Double distance;
    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "device_fingerprint", nullable = false)
    private String deviceFingerprint;
    @Column(name = "attendance_photo", columnDefinition = "TEXT")
    private String attendancePhoto;
    @Column(name = "face_match_score")
    private Double faceMatchScore;
    @Column(nullable = false)
    private String status;
    @Column(name = "student_id")
    private String studentId;

    public Attendance() {
    }

    @PrePersist
    public void ensureId() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUniversityRollNo() { return universityRollNo; }
    public void setUniversityRollNo(String universityRollNo) { this.universityRollNo = universityRollNo; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public String getClassRollNo() { return classRollNo; }
    public void setClassRollNo(String classRollNo) { this.classRollNo = classRollNo; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }
    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public Double getDistance() { return distance; }
    public void setDistance(Double distance) { this.distance = distance; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getDeviceFingerprint() { return deviceFingerprint; }
    public void setDeviceFingerprint(String deviceFingerprint) { this.deviceFingerprint = deviceFingerprint; }
    public String getAttendancePhoto() { return attendancePhoto; }
    public void setAttendancePhoto(String attendancePhoto) { this.attendancePhoto = attendancePhoto; }
    public Double getFaceMatchScore() { return faceMatchScore; }
    public void setFaceMatchScore(Double faceMatchScore) { this.faceMatchScore = faceMatchScore; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
}