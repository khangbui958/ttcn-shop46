package com.nhom46.shop.controller;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** ADMIN tai anh san pham len thu muc ./uploads (phuc vu tai /uploads/**). Chi nhan JPG, PNG, WEBP toi da 5MB. */
@RestController
@RequestMapping("/api/admin/uploads")
public class AdminUploadController {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONS =
            Map.of("image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp");

    public static final Path UPLOAD_DIR = Paths.get("uploads").toAbsolutePath().normalize();

    @PostMapping
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chưa chọn file ảnh");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dung lượng ảnh tối đa là 5MB");
        }
        String ext = EXTENSIONS.get(file.getContentType());
        if (ext == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ ảnh JPG, PNG hoặc WEBP");
        }
        byte[] head = new byte[12];
        try (InputStream in = file.getInputStream()) {
            if (in.readNBytes(head, 0, 12) < 12 || !matchesMagic(ext, head)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung file không phải ảnh hợp lệ");
            }
        }
        Files.createDirectories(UPLOAD_DIR);
        String name = UUID.randomUUID() + ext;
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, UPLOAD_DIR.resolve(name));
        }
        return Map.of("url", "/uploads/" + name);
    }

    private static boolean matchesMagic(String ext, byte[] b) {
        switch (ext) {
            case ".jpg":
                return (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8;
            case ".png":
                return (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            case ".webp":
                return b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                        && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            default:
                return false;
        }
    }
}
