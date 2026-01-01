package com.example.book.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PricingService {
    
    private final RestTemplate restTemplate;
    
    @Value("${pricing.service.url:http://localhost:8082}")
    private String pricingServiceUrl;

    public PricingService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Double getPrice(Long bookId) {
        try {
            String url = pricingServiceUrl + "/api/pricing/book/" + bookId;
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Object priceObj = response.getBody().get("price");
                if (priceObj instanceof Number) {
                    return ((Number) priceObj).doubleValue();
                }
            }
        } catch (Exception e) {
            // Log error but don't throw - fallback will handle
            System.err.println("Error calling pricing service: " + e.getMessage());
            throw new RuntimeException(e);
        }
        return null;
    }

    public Double getPriceFallback(Long bookId, Exception ex) {
        // Fallback: prix à 0.0 quand pricing-service est down
        System.out.println("Fallback activated for bookId=" + bookId + ", error=" + ex.getMessage());
        return 0.0;
    }
}
