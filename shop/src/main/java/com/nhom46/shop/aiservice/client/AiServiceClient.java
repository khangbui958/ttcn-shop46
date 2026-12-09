package com.nhom46.shop.aiservice.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nhom46.shop.aiservice.config.AiServiceProperties;
import com.nhom46.shop.aiservice.dto.AiPredictResponse;
import com.nhom46.shop.aiservice.exception.AiServiceException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.Map;

@Component
public class AiServiceClient {

    private final AiServiceProperties properties;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public AiServiceClient(AiServiceProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restTemplate = buildRestTemplate(properties.getTimeoutMs());
    }

    private RestTemplate buildRestTemplate(int timeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);
        return new RestTemplate(factory);
    }

    public AiPredictResponse predict(MultipartFile file) {
        String url = normalizeBaseUrl(properties.getBaseUrl()) + properties.getPredictPath();

        ByteArrayResource fileResource;
        try {
            byte[] bytes = file.getBytes();
            String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.jpg";
            fileResource = new ByteArrayResource(bytes) {
                @Override
                public String getFilename() {
                    return filename;
                }
            };
        } catch (IOException ex) {
            throw new AiServiceException(HttpStatus.BAD_REQUEST, "Không đọc được ảnh", ex);
        }

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileResource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<AiPredictResponse> response = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    AiPredictResponse.class
            );

            AiPredictResponse result = response.getBody();
            if (result == null || result.getStatus() == null) {
                throw new AiServiceException(
                        HttpStatus.BAD_GATEWAY,
                        "Phản hồi từ AI Service không đúng định dạng"
                );
            }
            return result;
        } catch (HttpStatusCodeException ex) {
            AiPredictResponse errorBody = parseErrorBody(ex.getResponseBodyAsString());
            String message = (errorBody != null && errorBody.getMessage() != null)
                    ? errorBody.getMessage()
                    : "Lỗi từ AI Service, vui lòng thử lại";

            HttpStatus status = HttpStatus.resolve(ex.getStatusCode().value());
            if (status == null) {
                status = HttpStatus.INTERNAL_SERVER_ERROR;
            }
            if (status.is5xxServerError()) {
                message = "Lỗi hệ thống AI, vui lòng thử lại sau";
            }
            throw new AiServiceException(status, message, ex);
        } catch (ResourceAccessException ex) {
            if (ex.getCause() instanceof SocketTimeoutException) {
                throw new AiServiceException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "AI Service phản hồi quá 10 giây, vui lòng thử lại",
                        ex
                );
            }
            throw new AiServiceException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Không kết nối được tới AI Service, vui lòng kiểm tra lại dịch vụ",
                    ex
            );
        } catch (RestClientException ex) {
            throw new AiServiceException(
                    HttpStatus.BAD_GATEWAY,
                    "Phản hồi từ AI Service không hợp lệ, vui lòng thử lại",
                    ex
            );
        }
    }

    public boolean isHealthy() {
        String url = normalizeBaseUrl(properties.getBaseUrl()) + properties.getHealthPath();
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
                return false;
            }
            Object status = response.getBody().get("status");
            return "ok".equalsIgnoreCase(String.valueOf(status));
        } catch (RestClientException ex) {
            return false;
        }
    }

    private AiPredictResponse parseErrorBody(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(responseBody, AiPredictResponse.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null) {
            return "";
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
