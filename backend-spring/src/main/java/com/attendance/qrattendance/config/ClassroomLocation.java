package com.attendance.qrattendance.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * College / classroom anchor point for geofence attendance checks.
 * Configure in application.properties (see location.class.* keys).
 */
@Component
public class ClassroomLocation {

    private double latitude;
    private double longitude;
    private double maxDistanceMeters;

    public ClassroomLocation(
            @Value("${location.class.latitude}") double latitude,
            @Value("${location.class.longitude}") double longitude,
            @Value("${location.max.distance.meters}") double maxDistanceMeters) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxDistanceMeters = maxDistanceMeters;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getMaxDistanceMeters() {
        return maxDistanceMeters;
    }

    public synchronized void update(double latitude, double longitude, double maxDistanceMeters) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxDistanceMeters = maxDistanceMeters;
    }
}
