package com.nhom46.shop.aiservice.dto;

public class AiPredictResponse {

    private String status;
    private String message;
    private String categoryName;
    private Double confidence;

    public AiPredictResponse() {
    }

    public AiPredictResponse(String status, String message, String categoryName, Double confidence) {
        this.status = status;
        this.message = message;
        this.categoryName = categoryName;
        this.confidence = confidence;
    }

    public Integer getConfidencePercent() {
        if (confidence == null) {
            return null;
        }
        return (int) Math.round(confidence * 100);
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
}
