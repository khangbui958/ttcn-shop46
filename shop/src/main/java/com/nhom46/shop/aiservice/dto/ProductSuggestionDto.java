package com.nhom46.shop.aiservice.dto;

import java.math.BigDecimal;

public class ProductSuggestionDto {

    private Long id;
    private String productName;
    private BigDecimal price;
    private String imageUrl;
    private String categoryName;
    private String dominantColor;
    private double colorMatchScore;
    private int stockQuantity;
    private String status;

    public ProductSuggestionDto() {
    }

    public ProductSuggestionDto(Long id, String productName, BigDecimal price, String imageUrl,
                                String categoryName, String dominantColor, int stockQuantity, String status) {
        this.id = id;
        this.productName = productName;
        this.price = price;
        this.imageUrl = imageUrl;
        this.categoryName = categoryName;
        this.dominantColor = dominantColor;
        this.stockQuantity = stockQuantity;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDominantColor() {
        return dominantColor;
    }

    public void setDominantColor(String dominantColor) {
        this.dominantColor = dominantColor;
    }

    public double getColorMatchScore() {
        return colorMatchScore;
    }

    public void setColorMatchScore(double colorMatchScore) {
        this.colorMatchScore = colorMatchScore;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
