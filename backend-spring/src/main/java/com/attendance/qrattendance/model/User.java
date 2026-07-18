package com.attendance.qrattendance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.util.UUID;

import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(length = 36, nullable = false, updatable = false)
    private String id;
    @Column(nullable = false)
    private String name;

    @Column(name = "university_roll_no", unique = true, nullable = false)
    private String universityRollNo;
    @Column(name = "student_section")
    private String section;
    @Column(name = "class_roll_no")
    private String classRollNo;
    @Column(name = "registered_at", nullable = false, updatable = false)
    private Instant registeredAt = Instant.now();

    public User() {
    }

    @PrePersist
    public void ensureId() {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }

        if (registeredAt == null) {
            registeredAt = Instant.now();
        }
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUniversityRollNo() {
        return universityRollNo;
    }

    public void setUniversityRollNo(String universityRollNo) {
        this.universityRollNo = universityRollNo;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getClassRollNo() {
        return classRollNo;
    }

    public void setClassRollNo(String classRollNo) {
        this.classRollNo = classRollNo;
    }

    public Instant getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Instant registeredAt) {
        this.registeredAt = registeredAt;
    }
}