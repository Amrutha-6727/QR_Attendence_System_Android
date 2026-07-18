package com.attendance.qrattendance.repository;

import com.attendance.qrattendance.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, String> {
    List<Attendance> findByUniversityRollNoOrderByDateDescTimeDesc(String universityRollNo);

    Optional<Attendance> findByUniversityRollNoAndDate(String universityRollNo, String date);

    Optional<Attendance> findByDeviceFingerprintAndDate(String deviceFingerprint, String date);

    List<Attendance> findByDateOrderByUniversityRollNoAsc(String date);

    List<Attendance> findByUniversityRollNoOrderByDateDesc(String universityRollNo);
}