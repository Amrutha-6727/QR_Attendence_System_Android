package com.attendance.qrattendance.util;

import java.util.List;

public final class FaceUtils {

    // A stricter threshold helps avoid false accepts for similar-looking but different people.
    public static final double MATCH_THRESHOLD = 0.45;
    public static final int EXPECTED_DESCRIPTOR_LENGTH = 128;

    private FaceUtils() {
    }

    public static double euclideanDistance(List<Double> stored, List<Double> live) {
        if (stored == null || live == null || stored.isEmpty() || live.isEmpty()) {
            throw new IllegalArgumentException("Face descriptors are required");
        }

        if (stored.size() != live.size()) {
            throw new IllegalArgumentException("Face descriptors must have the same length");
        }

        if (stored.size() != EXPECTED_DESCRIPTOR_LENGTH) {
            throw new IllegalArgumentException("Face descriptors must be " + EXPECTED_DESCRIPTOR_LENGTH + " values long");
        }

        double sum = 0;
        for (int i = 0; i < stored.size(); i++) {
            double diff = stored.get(i) - live.get(i);
            sum += diff * diff;
        }

        return Math.sqrt(sum);
    }

    public static boolean isMatch(List<Double> stored, List<Double> live) {
        return euclideanDistance(stored, live) <= MATCH_THRESHOLD;
    }

    @SuppressWarnings("unchecked")
    public static List<Double> toDoubleList(Object value) {
        if (!(value instanceof List<?> list)) {
            return null;
        }

        return list.stream()
                .map(item -> item instanceof Number number ? number.doubleValue() : Double.parseDouble(item.toString()))
                .toList();
    }
}
