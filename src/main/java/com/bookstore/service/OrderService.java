package com.bookstore.service;

import com.bookstore.dto.request.OrderRequest;
import com.bookstore.dto.response.OrderResponse;
import com.bookstore.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(Long userId, OrderRequest orderRequest);
    OrderResponse getOrderById(Long orderId);
    List<OrderResponse> getOrderHistory(Long userId);
    List<OrderResponse> getAllOrders();
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
    OrderResponse cancelOrder(Long userId, Long orderId);
}
