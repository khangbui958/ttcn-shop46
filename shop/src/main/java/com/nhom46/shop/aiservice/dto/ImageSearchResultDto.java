package com.nhom46.shop.aiservice.dto;

import java.util.Collections;
import java.util.List;

public class ImageSearchResultDto {

    private String status;
    private String message;
    private String categoryName;
    private Double confidence;
    private Integer confidencePercent;
    private String detectedColor;
    private boolean manualFallbackRequired;
    private long responseTimeMs;
    private List<ProductSuggestionDto> products = Collections.emptyList();

    public ImageSearchResultDto() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public Integer getConfidencePercent() {
        return confidencePercent;
    }

    public void setConfidencePercent(Integer confidencePercent) {
        this.confidencePercent = confidencePercent;
    }

    public String getDetectedColor() {
        return detectedColor;
    }

    public void setDetectedColor(String detectedColor) {
        this.detectedColor = detectedColor;
    }

    public boolean isManualFallbackRequired() {
        return manualFallbackRequired;
    }

    public void setManualFallbackRequired(boolean manualFallbackRequired) {
        this.manualFallbackRequired = manualFallbackRequired;
    }

    public long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public List<ProductSuggestionDto> getProducts() {
        return products;
    }

    public void setProducts(List<ProductSuggestionDto> products) {
        this.products = products;
    }
}
