package com.attendance.qrattendance.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "location_settings")
public class LocationSettings {

    public static final String DEFAULT_ID = "default";

    @Id
    @Column(length = 32, nullable = false, updatable = false)
    private String id = DEFAULT_ID;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "max_distance_meters", nullable = false)
    private double maxDistanceMeters;

    public LocationSettings() {
    }

    public LocationSettings(String id, double latitude, double longitude, double maxDistanceMeters) {
        this.id = id;
        this.latitude = latitude;
        this.longitude = longitude;
        this.maxDistanceMeters = maxDistanceMeters;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getMaxDistanceMeters() {
        return maxDistanceMeters;
    }

    public void setMaxDistanceMeters(double maxDistanceMeters) {
        this.maxDistanceMeters = maxDistanceMeters;
    }
}
