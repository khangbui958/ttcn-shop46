package com.nhom46.shop.aiservice.controller;

import com.nhom46.shop.aiservice.client.AiServiceClient;
import com.nhom46.shop.aiservice.dto.ImageSearchResultDto;
import com.nhom46.shop.aiservice.exception.AiServiceException;
import com.nhom46.shop.aiservice.service.ImageSearchService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ImageSearchController {

    private final ImageSearchService imageSearchService;
    private final AiServiceClient aiServiceClient;

    public ImageSearchController(ImageSearchService imageSearchService, AiServiceClient aiServiceClient) {
        this.imageSearchService = imageSearchService;
        this.aiServiceClient = aiServiceClient;
    }

    @PostMapping("/search-by-image")
    public ResponseEntity<ImageSearchResultDto> searchByImage(
            @RequestParam(value = "file", required = false) MultipartFile file) {
        ImageSearchResultDto result = imageSearchService.searchByImage(file);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/search-by-image/category/{categoryName}")
    public ResponseEntity<ImageSearchResultDto> searchByManualCategory(
            @PathVariable String categoryName,
            @RequestParam(value = "color", required = false) String color) {
        ImageSearchResultDto result = imageSearchService.searchByManualCategory(categoryName, color);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ai-service/health")
    public ResponseEntity<Map<String, Object>> checkAiServiceHealth() {
        boolean healthy = aiServiceClient.isHealthy();
        return ResponseEntity.ok(Map.of(
                "status", healthy ? "ok" : "unavailable",
                "aiServiceConnected", healthy
        ));
    }

    @ExceptionHandler(AiServiceException.class)
    public ResponseEntity<ImageSearchResultDto> handleAiServiceException(AiServiceException ex) {
        ImageSearchResultDto errorResult = new ImageSearchResultDto();
        errorResult.setStatus("error");
        errorResult.setMessage(ex.getMessage());
        errorResult.setManualFallbackRequired(true);
        return ResponseEntity.status(ex.getHttpStatus()).body(errorResult);
    }
}
