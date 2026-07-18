package com.attendance.qrattendance.service;

import com.attendance.qrattendance.config.ClassroomLocation;
import com.attendance.qrattendance.model.LocationSettings;
import com.attendance.qrattendance.repository.LocationSettingsRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LocationSettingsService {

    private final ClassroomLocation classroomLocation;
    private final LocationSettingsRepository locationSettingsRepository;

    public LocationSettingsService(ClassroomLocation classroomLocation,
                                   LocationSettingsRepository locationSettingsRepository) {
        this.classroomLocation = classroomLocation;
        this.locationSettingsRepository = locationSettingsRepository;
    }

    @PostConstruct
    @Transactional
    public void loadPersistedSettings() {
        locationSettingsRepository.findById(LocationSettings.DEFAULT_ID)
                .ifPresentOrElse(
                        settings -> classroomLocation.update(
                                settings.getLatitude(),
                                settings.getLongitude(),
                                settings.getMaxDistanceMeters()),
                        () -> locationSettingsRepository.save(new LocationSettings(
                                LocationSettings.DEFAULT_ID,
                                classroomLocation.getLatitude(),
                                classroomLocation.getLongitude(),
                                classroomLocation.getMaxDistanceMeters())));
    }

    public Map<String, Object> getSettings() {
        return toPayload(classroomLocation.getLatitude(),
                classroomLocation.getLongitude(),
                classroomLocation.getMaxDistanceMeters());
    }

    @Transactional
    public Map<String, Object> updateSettings(double latitude, double longitude, double maxDistanceMeters) {
        validate(latitude, longitude, maxDistanceMeters);
        classroomLocation.update(latitude, longitude, maxDistanceMeters);

        LocationSettings settings = locationSettingsRepository
                .findById(LocationSettings.DEFAULT_ID)
                .orElseGet(() -> new LocationSettings(LocationSettings.DEFAULT_ID, latitude, longitude, maxDistanceMeters));

        settings.setLatitude(latitude);
        settings.setLongitude(longitude);
        settings.setMaxDistanceMeters(maxDistanceMeters);
        locationSettingsRepository.save(settings);

        return toPayload(latitude, longitude, maxDistanceMeters);
    }

    private void validate(double latitude, double longitude, double maxDistanceMeters) {
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90.");
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180.");
        }
        if (maxDistanceMeters <= 0 || maxDistanceMeters > 50_000) {
            throw new IllegalArgumentException("Maximum distance must be between 1 and 50000 meters.");
        }
    }

    private Map<String, Object> toPayload(double latitude, double longitude, double maxDistanceMeters) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("latitude", latitude);
        data.put("longitude", longitude);
        data.put("maxDistanceMeters", maxDistanceMeters);
        return data;
    }
}
