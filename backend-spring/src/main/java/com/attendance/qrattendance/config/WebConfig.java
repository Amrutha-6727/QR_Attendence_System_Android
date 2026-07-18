package com.attendance.qrattendance.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.qr-code-directory:./generated/qrcodes}")
    private String qrCodeDirectory;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path qrPath = Paths.get(qrCodeDirectory).toAbsolutePath().normalize();
        registry.addResourceHandler("/qrcodes/**")
                .addResourceLocations(qrPath.toUri().toString());
    }
}