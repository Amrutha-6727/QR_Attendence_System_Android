package com.attendance.qrattendance.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class QrCodeService {

    private final Map<String, SessionInfo> sessions = new ConcurrentHashMap<>();

    @Value("${app.qr-code-directory:./generated/qrcodes}")
    private String qrCodeDirectory;

    @Value("${app.qr-code-validity-ms:90000}")
    private long qrCodeValidityMs;

    public QrCodeResponse generate(String baseUrl) throws IOException, WriterException {
        Path directory = Paths.get(qrCodeDirectory).toAbsolutePath().normalize();
        Files.createDirectories(directory);

        String sessionId = UUID.randomUUID().toString().replace("-", "");
        long timestamp = System.currentTimeMillis();
        String qrPayload = String.format("%s/verify-attendance?data=%s", baseUrl,
                URLEncoder.encode("{\"sessionId\":\"" + sessionId + "\",\"timestamp\":" + timestamp + "}", StandardCharsets.UTF_8));

        String fileName = "qr_" + timestamp + ".png";
        Path filePath = directory.resolve(fileName);

        BitMatrix matrix = new MultiFormatWriter().encode(qrPayload, BarcodeFormat.QR_CODE, 400, 400);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(matrix);
        ImageIO.write(image, "png", filePath.toFile());

        sessions.put(sessionId, new SessionInfo(timestamp + qrCodeValidityMs));

        return new QrCodeResponse("/qrcodes/" + fileName, sessionId, qrCodeValidityMs);
    }

    public boolean validateSession(String sessionId) {
        SessionInfo session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }

        if (System.currentTimeMillis() > session.expiresAt()) {
            sessions.remove(sessionId);
            return false;
        }

        return true;
    }

    public record SessionInfo(long expiresAt) {
    }

    public record QrCodeResponse(String qrImage, String sessionId, long expiresIn) {
    }
}