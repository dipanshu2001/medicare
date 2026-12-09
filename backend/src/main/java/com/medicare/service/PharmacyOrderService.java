package com.medicare.service;

import java.util.List;

import com.medicare.dto.request.PlaceOrderRequest;
import com.medicare.dto.response.PharmacyOrderResponse;
import com.medicare.enums.OrderStatus;

public interface PharmacyOrderService {

    PharmacyOrderResponse placeOrder(Long userId, PlaceOrderRequest request);

    List<PharmacyOrderResponse> getPatientOrders(Long userId);

    List<PharmacyOrderResponse> getPendingOrders();

    PharmacyOrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus);

    void cancelOrder(Long userId, Long orderId);
}