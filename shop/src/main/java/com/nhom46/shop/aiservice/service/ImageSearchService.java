package com.nhom46.shop.aiservice.service;

import com.nhom46.shop.aiservice.client.AiServiceClient;
import com.nhom46.shop.aiservice.dto.AiPredictResponse;
import com.nhom46.shop.aiservice.dto.ImageSearchResultDto;
import com.nhom46.shop.aiservice.dto.ProductSuggestionDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.awt.image.BufferedImage;
import java.util.Comparator;
import java.util.List;

@Service
public class ImageSearchService {

    private final ImageValidationService validationService;
    private final AiServiceClient aiServiceClient;
    private final DominantColorService dominantColorService;
    private final ProductDataProvider productDataProvider;

    public ImageSearchService(ImageValidationService validationService,
                              AiServiceClient aiServiceClient,
                              DominantColorService dominantColorService,
                              ProductDataProvider productDataProvider) {
        this.validationService = validationService;
        this.aiServiceClient = aiServiceClient;
        this.dominantColorService = dominantColorService;
        this.productDataProvider = productDataProvider;
    }

    public ImageSearchResultDto searchByImage(MultipartFile file) {
        long startTime = System.currentTimeMillis();

        BufferedImage image = validationService.validateAndReadImage(file);
        int[] queryRgb = dominantColorService.extractDominantRgb(image);
        String detectedColor = dominantColorService.toVietnameseColorName(queryRgb);

        AiPredictResponse aiResponse = aiServiceClient.predict(file);

        ImageSearchResultDto result = new ImageSearchResultDto();
        result.setStatus(aiResponse.getStatus());
        result.setMessage(aiResponse.getMessage());
        result.setCategoryName(aiResponse.getCategoryName());
        result.setConfidence(aiResponse.getConfidence());
        result.setConfidencePercent(aiResponse.getConfidencePercent());
        result.setDetectedColor(detectedColor);

        if ("no_detection".equalsIgnoreCase(aiResponse.getStatus())) {
            result.setManualFallbackRequired(true);
            result.setProducts(List.of());
            result.setResponseTimeMs(System.currentTimeMillis() - startTime);
            return result;
        }

        if (!"success".equalsIgnoreCase(aiResponse.getStatus())
                || aiResponse.getCategoryName() == null
                || aiResponse.getCategoryName().isBlank()) {
            result.setManualFallbackRequired(true);
            result.setProducts(List.of());
            result.setResponseTimeMs(System.currentTimeMillis() - startTime);
            return result;
        }

        List<ProductSuggestionDto> rankedProducts = filterAndRankByColor(
                aiResponse.getCategoryName(),
                queryRgb
        );

        result.setManualFallbackRequired(false);
        result.setProducts(rankedProducts);
        if (rankedProducts.isEmpty()) {
            result.setMessage("Đã nhận diện loại " + aiResponse.getCategoryName()
                    + ", nhưng hiện chưa có sản phẩm phù hợp trong cửa hàng");
        }
        result.setResponseTimeMs(System.currentTimeMillis() - startTime);
        return result;
    }

    public ImageSearchResultDto searchByManualCategory(String categoryName, String colorName) {
        long startTime = System.currentTimeMillis();
        int[] queryRgb = dominantColorService.parseColorToRgb(colorName);

        List<ProductSuggestionDto> rankedProducts = filterAndRankByColor(categoryName, queryRgb);

        ImageSearchResultDto result = new ImageSearchResultDto();
        result.setStatus("success");
        result.setCategoryName(categoryName);
        result.setDetectedColor(colorName);
        result.setManualFallbackRequired(false);
        result.setProducts(rankedProducts);
        result.setMessage(rankedProducts.isEmpty()
                ? "Chưa có sản phẩm nào thuộc loại " + categoryName
                : "Tìm thấy " + rankedProducts.size() + " sản phẩm gợi ý theo loại và màu");
        result.setResponseTimeMs(System.currentTimeMillis() - startTime);
        return result;
    }

    private List<ProductSuggestionDto> filterAndRankByColor(String categoryName, int[] queryRgb) {
        List<ProductSuggestionDto> candidates = productDataProvider.findActiveProductsByCategory(categoryName);
        if (candidates.isEmpty()) {
            return List.of();
        }

        return candidates.stream()
                .peek(product -> {
                    double score = (queryRgb != null)
                            ? dominantColorService.calculateColorMatchScore(queryRgb, product.getDominantColor())
                            : 0.0;
                    product.setColorMatchScore(score);
                })
                .sorted(Comparator
                        .comparing((ProductSuggestionDto p) -> p.getStockQuantity() > 0).reversed()
                        .thenComparing(ProductSuggestionDto::getColorMatchScore, Comparator.reverseOrder())
                        .thenComparing(ProductSuggestionDto::getId))
                .toList();
    }
}
