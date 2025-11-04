package com.soa.ordermanagement.controller;

import com.soa.ordermanagement.dto.CreateOrderItemRequest;
import com.soa.ordermanagement.dto.OrderItemDTO;
import com.soa.ordermanagement.service.OrderItemService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order-items")
@Slf4j
public class OrderItemController {
    
    private final OrderItemService orderItemService;
    
    public OrderItemController(OrderItemService orderItemService) {
        this.orderItemService = orderItemService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrderItems() {
        log.info("API: GET /api/order-items - Lấy danh sách order items");
        List<OrderItemDTO> items = orderItemService.getAllOrderItems();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Lấy danh sách order items thành công");
        response.put("data", items);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderItemById(@PathVariable Long id) {
        log.info("API: GET /api/order-items/{} - Lấy chi tiết order item", id);
        OrderItemDTO item = orderItemService.getOrderItemById(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Lấy thông tin order item thành công");
        response.put("data", item);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrderItem(@Valid @RequestBody CreateOrderItemRequest request) {
        log.info("API: POST /api/order-items - Tạo order item mới");
        OrderItemDTO item = orderItemService.createOrderItem(
            request.getOrderId(), 
            request.getProductId(), 
            request.getQuantity()
        );
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Tạo order item thành công");
        response.put("data", item);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOrderItem(
            @PathVariable Long id,
            @RequestParam Integer quantity) {
        log.info("API: PUT /api/order-items/{} - Cập nhật order item", id);
        OrderItemDTO item = orderItemService.updateOrderItem(id, quantity);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cập nhật order item thành công");
        response.put("data", item);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrderItem(@PathVariable Long id) {
        log.info("API: DELETE /api/order-items/{} - Xóa order item", id);
        orderItemService.deleteOrderItem(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Xóa order item thành công");
        
        return ResponseEntity.ok(response);
    }
}
