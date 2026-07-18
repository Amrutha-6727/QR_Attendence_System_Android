package com.attendance.qrattendance.repository;

import com.attendance.qrattendance.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUniversityRollNo(String universityRollNo);
}