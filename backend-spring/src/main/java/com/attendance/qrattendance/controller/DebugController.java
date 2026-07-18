package com.attendance.qrattendance.controller;

import com.attendance.qrattendance.config.ClassroomLocation;
import com.attendance.qrattendance.util.GeoUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class DebugController {

    private final ClassroomLocation classroomLocation;

    public DebugController(ClassroomLocation classroomLocation) {
        this.classroomLocation = classroomLocation;
    }

    @PostMapping("/api/debug-distance")
    public Map<String, Object> debugDistance(@RequestBody Map<String, Object> body) {
        Object latValue = body.get("lat");
        Object lngValue = body.get("lng");

        if (latValue == null || lngValue == null) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("error", "lat and lng are required");
            return error;
        }

        double latitude = Double.parseDouble(latValue.toString());
        double longitude = Double.parseDouble(lngValue.toString());
        double classLat = classroomLocation.getLatitude();
        double classLng = classroomLocation.getLongitude();
        double maxMeters = classroomLocation.getMaxDistanceMeters();
        double distance = GeoUtils.calculateDistance(latitude, longitude, classLat, classLng);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("your_location", Map.of("lat", latitude, "lng", longitude));
        response.put("classroom_location", Map.of("lat", classLat, "lng", classLng));
        response.put("distance_meters", distance);
        response.put("distance_meters_fixed", String.format("%.2f", distance));
        response.put("within_range", distance <= maxMeters);
        response.put("max_allowed_meters", maxMeters);
        response.put("will_be_marked", distance <= maxMeters ? "PRESENT" : "ABSENT");
        return response;
    }
}