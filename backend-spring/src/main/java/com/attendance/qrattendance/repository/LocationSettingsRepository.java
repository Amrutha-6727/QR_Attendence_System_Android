package com.attendance.qrattendance.repository;

import com.attendance.qrattendance.model.LocationSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LocationSettingsRepository extends JpaRepository<LocationSettings, String> {
}
