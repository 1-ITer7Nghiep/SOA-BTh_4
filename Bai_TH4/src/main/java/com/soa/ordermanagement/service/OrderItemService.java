package com.soa.ordermanagement.service;

import com.soa.ordermanagement.dto.OrderItemDTO;
import com.soa.ordermanagement.dto.ProductDTO;
import com.soa.ordermanagement.entity.Order;
import com.soa.ordermanagement.entity.OrderItem;
import com.soa.ordermanagement.exception.InsufficientStockException;
import com.soa.ordermanagement.exception.ResourceNotFoundException;
import com.soa.ordermanagement.repository.OrderItemRepository;
import com.soa.ordermanagement.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderItemService {
    
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    
    public OrderItemService(OrderItemRepository orderItemRepository,
                           OrderRepository orderRepository,
                           ProductServiceClient productServiceClient) {
        this.orderItemRepository = orderItemRepository;
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
    }
    
    public List<OrderItemDTO> getAllOrderItems() {
        log.info("Lấy danh sách tất cả order items");
        return orderItemRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public OrderItemDTO getOrderItemById(Long id) {
        log.info("Lấy thông tin order item ID: {}", id);
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order item với ID: " + id));
        return convertToDTO(orderItem);
    }
    
    @Transactional
    public OrderItemDTO createOrderItem(Long orderId, Long productId, Integer quantity) {
        log.info("Tạo order item mới cho đơn hàng ID: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + orderId));
        
        ProductDTO product = productServiceClient.getProduct(productId);
        if (!productServiceClient.checkStock(productId, quantity)) {
            throw new InsufficientStockException(
                "Sản phẩm '" + product.getName() + "' không đủ số lượng trong kho"
            );
        }
        
        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProductId(product.getId());
        orderItem.setProductName(product.getName());
        orderItem.setQuantity(quantity);
        orderItem.setUnitPrice(product.getPrice());
        orderItem.calculateTotalPrice();
        
        OrderItem savedItem = orderItemRepository.save(orderItem);
        updateOrderTotalAmount(order);
        
        log.info("Order item đã được tạo thành công");
        return convertToDTO(savedItem);
    }
    
    @Transactional
    public OrderItemDTO updateOrderItem(Long id, Integer quantity) {
        log.info("Cập nhật order item ID: {}", id);
        
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order item với ID: " + id));
        
        if (!productServiceClient.checkStock(orderItem.getProductId(), quantity)) {
            throw new InsufficientStockException("Sản phẩm không đủ số lượng trong kho");
        }
        
        orderItem.setQuantity(quantity);
        orderItem.calculateTotalPrice();
        
        OrderItem updatedItem = orderItemRepository.save(orderItem);
        updateOrderTotalAmount(orderItem.getOrder());
        
        log.info("Order item đã được cập nhật");
        return convertToDTO(updatedItem);
    }
    
    @Transactional
    public void deleteOrderItem(Long id) {
        log.info("Xóa order item ID: {}", id);
        
        OrderItem orderItem = orderItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy order item với ID: " + id));
        
        Order order = orderItem.getOrder();
        orderItemRepository.delete(orderItem);
        updateOrderTotalAmount(order);
        
        log.info("Order item đã được xóa");
    }
    
    private void updateOrderTotalAmount(Order order) {
        BigDecimal totalAmount = order.getOrderItems().stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        order.setTotalAmount(totalAmount);
        orderRepository.save(order);
    }
    
    private OrderItemDTO convertToDTO(OrderItem item) {
        OrderItemDTO dto = new OrderItemDTO();
        dto.setId(item.getId());
        dto.setOrderId(item.getOrder().getId());
        dto.setProductId(item.getProductId());
        dto.setProductName(item.getProductName());
        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());
        dto.setTotalPrice(item.getTotalPrice());
        return dto;
    }
}
