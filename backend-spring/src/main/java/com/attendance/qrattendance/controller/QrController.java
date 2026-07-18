package com.attendance.qrattendance.controller;

import com.attendance.qrattendance.service.QrCodeService;
import com.google.zxing.WriterException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class QrController {

    private final QrCodeService qrCodeService;

    public QrController(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/api/generate-qr")
    public ResponseEntity<Map<String, Object>> generateQr(HttpServletRequest request) {
        try {
            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            QrCodeService.QrCodeResponse qrCodeResponse = qrCodeService.generate(baseUrl);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "success");
            response.put("qrImage", qrCodeResponse.qrImage());
            response.put("sessionId", qrCodeResponse.sessionId());
            response.put("expiresIn", qrCodeResponse.expiresIn());
            return ResponseEntity.ok(response);
        } catch (IOException | WriterException exception) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "error");
            response.put("message", "Failed to generate QR code");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/api/validate-session")
    public Map<String, Object> validateSession(@RequestBody Map<String, Object> body) {
        Object sessionIdValue = body.get("sessionId");
        if (sessionIdValue == null) {
            return Map.of("valid", false, "message", "Session ID required");
        }

        boolean valid = qrCodeService.validateSession(sessionIdValue.toString());
        return Map.of(
                "valid", valid,
                "message", valid ? "Valid session" : "Invalid or expired session ID"
        );
    }
}