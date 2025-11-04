package com.soa.ordermanagement.service;

import com.soa.ordermanagement.dto.ProductDTO;
import com.soa.ordermanagement.exception.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class ProductServiceClient {
    
    private final RestTemplate restTemplate;
    
    @Value("${product.service.url}")
    private String productServiceUrl;
    
    public ProductServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public ProductDTO getProduct(Long productId) {
        try {
            String url = productServiceUrl + "/api/products/" + productId;
            log.info("Gọi Product Service: {}", url);
            
            ProductDTO product = restTemplate.getForObject(url, ProductDTO.class);
            
            if (product == null) {
                throw new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + productId);
            }
            
            return product;
        } catch (Exception e) {
            log.error("Lỗi khi gọi Product Service: {}", e.getMessage());
            throw new ResourceNotFoundException("Không thể lấy thông tin sản phẩm: " + e.getMessage());
        }
    }
    
    public boolean checkStock(Long productId, Integer quantity) {
        try {
            ProductDTO product = getProduct(productId);
            return product.getStockQuantity() >= quantity;
        } catch (Exception e) {
            log.error("Lỗi khi kiểm tra tồn kho: {}", e.getMessage());
            return false;
        }
    }
}
