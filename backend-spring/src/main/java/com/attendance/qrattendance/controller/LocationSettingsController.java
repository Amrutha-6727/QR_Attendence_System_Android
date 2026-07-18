package com.attendance.qrattendance.controller;

import com.attendance.qrattendance.service.LocationSettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/location-settings")
public class LocationSettingsController {

    private final LocationSettingsService locationSettingsService;

    public LocationSettingsController(LocationSettingsService locationSettingsService) {
        this.locationSettingsService = locationSettingsService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getSettings() {
        return ResponseEntity.ok(Map.of(
                "status", "success",
                "data", locationSettingsService.getSettings()));
    }

    @PutMapping
    public ResponseEntity<Map<String, Object>> updateSettings(@RequestBody Map<String, Object> body) {
        try {
            double latitude = requireDouble(body, "latitude");
            double longitude = requireDouble(body, "longitude");
            double maxDistanceMeters = requireDouble(body, "maxDistanceMeters");

            Map<String, Object> data = locationSettingsService.updateSettings(
                    latitude, longitude, maxDistanceMeters);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "success");
            response.put("message", "College location settings saved.");
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", ex.getMessage()));
        }
    }

    private double requireDouble(Map<String, Object> body, String key) {
        Object value = body.get(key);
        if (value == null || value.toString().isBlank()) {
            throw new IllegalArgumentException(key + " is required.");
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(key + " must be a valid number.");
        }
    }
}
