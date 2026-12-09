package com.nhom46.shop.aiservice.service;

import com.nhom46.shop.aiservice.config.AiServiceProperties;
import com.nhom46.shop.aiservice.exception.AiServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Locale;

@Service
public class ImageValidationService {

    private final AiServiceProperties properties;

    public ImageValidationService(AiServiceProperties properties) {
        this.properties = properties;
    }

    public BufferedImage validateAndReadImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AiServiceException(HttpStatus.BAD_REQUEST, "Thiếu file ảnh");
        }

        if (file.getSize() > properties.getMaxFileSizeBytes()) {
            throw new AiServiceException(HttpStatus.PAYLOAD_TOO_LARGE, "Ảnh vượt quá 5MB");
        }

        String filename = file.getOriginalFilename();
        String extension = extractExtension(filename);
        if (!properties.getAllowedExtensions().contains(extension)) {
            throw new AiServiceException(
                    HttpStatus.BAD_REQUEST,
                    "Chỉ nhận ảnh jpg, jpeg, png hoặc webp"
            );
        }

        try {
            byte[] bytes = file.getBytes();
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            if (image == null) {
                throw new AiServiceException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh");
            }
            return image;
        } catch (IOException ex) {
            throw new AiServiceException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh", ex);
        }
    }

    private String extractExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT).trim();
    }
}
