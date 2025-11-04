package com.soa.ordermanagement.controller;

import com.soa.ordermanagement.dto.CreateOrderRequest;
import com.soa.ordermanagement.dto.OrderDTO;
import com.soa.ordermanagement.dto.UpdateOrderStatusRequest;
import com.soa.ordermanagement.service.OrderService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllOrders() {
        log.info("API: GET /api/orders - Lấy danh sách đơn hàng");
        List<OrderDTO> orders = orderService.getAllOrders();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Lấy danh sách đơn hàng thành công");
        response.put("data", orders);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getOrderById(@PathVariable Long id) {
        log.info("API: GET /api/orders/{} - Lấy chi tiết đơn hàng", id);
        OrderDTO order = orderService.getOrderById(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Lấy thông tin đơn hàng thành công");
        response.put("data", order);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        log.info("API: POST /api/orders - Tạo đơn hàng mới");
        OrderDTO order = orderService.createOrder(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Tạo đơn hàng thành công");
        response.put("data", order);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("API: PUT /api/orders/{} - Cập nhật trạng thái đơn hàng", id);
        OrderDTO order = orderService.updateOrderStatus(id, request.getStatus());
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Cập nhật trạng thái đơn hàng thành công");
        response.put("data", order);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteOrder(@PathVariable Long id) {
        log.info("API: DELETE /api/orders/{} - Xóa đơn hàng", id);
        orderService.deleteOrder(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Xóa đơn hàng thành công");
        
        return ResponseEntity.ok(response);
    }
}
