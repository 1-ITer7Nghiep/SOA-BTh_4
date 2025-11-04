package com.soa.ordermanagement.service;

import com.soa.ordermanagement.dto.CreateOrderRequest;
import com.soa.ordermanagement.dto.OrderDTO;
import com.soa.ordermanagement.dto.OrderItemDTO;
import com.soa.ordermanagement.dto.ProductDTO;
import com.soa.ordermanagement.entity.Order;
import com.soa.ordermanagement.entity.OrderItem;
import com.soa.ordermanagement.exception.InsufficientStockException;
import com.soa.ordermanagement.exception.ResourceNotFoundException;
import com.soa.ordermanagement.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    
    public OrderService(OrderRepository orderRepository, 
                       ProductServiceClient productServiceClient) {
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
    }
    
    public List<OrderDTO> getAllOrders() {
        log.info("Lấy danh sách tất cả đơn hàng");
        return orderRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public OrderDTO getOrderById(Long id) {
        log.info("Lấy thông tin đơn hàng ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + id));
        return convertToDTO(order);
    }
    
    @Transactional
    public OrderDTO createOrder(CreateOrderRequest request) {
        log.info("Tạo đơn hàng mới cho khách hàng: {}", request.getCustomerName());
        
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerEmail(request.getCustomerEmail());
        order.setStatus("pending");
        order.setTotalAmount(BigDecimal.ZERO);
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (CreateOrderRequest.OrderItemRequest itemRequest : request.getItems()) {
            ProductDTO product = productServiceClient.getProduct(itemRequest.getProductId());
            
            if (!productServiceClient.checkStock(itemRequest.getProductId(), itemRequest.getQuantity())) {
                throw new InsufficientStockException(
                    "Sản phẩm '" + product.getName() + "' không đủ số lượng trong kho. " +
                    "Tồn kho: " + product.getStockQuantity() + ", Yêu cầu: " + itemRequest.getQuantity()
                );
            }
            
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.calculateTotalPrice();
            
            order.addOrderItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
        }
        
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);
        
        log.info("Đơn hàng đã được tạo thành công với ID: {}", savedOrder.getId());
        return convertToDTO(savedOrder);
    }
    
    @Transactional
    public OrderDTO updateOrderStatus(Long id, String status) {
        log.info("Cập nhật trạng thái đơn hàng ID: {} sang {}", id, status);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + id));
        
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        log.info("Trạng thái đơn hàng đã được cập nhật");
        return convertToDTO(updatedOrder);
    }
    
    @Transactional
    public void deleteOrder(Long id) {
        log.info("Xóa đơn hàng ID: {}", id);
        
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + id));
        
        orderRepository.delete(order);
        log.info("Đơn hàng đã được xóa");
    }
    
    private OrderDTO convertToDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId());
        dto.setCustomerName(order.getCustomerName());
        dto.setCustomerEmail(order.getCustomerEmail());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setStatus(order.getStatus());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());
        
        List<OrderItemDTO> itemDTOs = order.getOrderItems().stream()
                .map(this::convertItemToDTO)
                .collect(Collectors.toList());
        dto.setOrderItems(itemDTOs);
        
        return dto;
    }
    
    private OrderItemDTO convertItemToDTO(OrderItem item) {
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
