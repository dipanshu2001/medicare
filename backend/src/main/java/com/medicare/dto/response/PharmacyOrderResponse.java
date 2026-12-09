package com.medicare.dto.response;

import com.medicare.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PharmacyOrderResponse(
        Long orderId,
        OrderStatus status,
        BigDecimal totalAmount,
        LocalDateTime orderedAt,
        List<OrderItemResponse> items
) {

    public record OrderItemResponse(
            Long medicineId,
            String medicineName,
            String strength,
            Integer quantity,
            BigDecimal unitPrice,
            BigDecimal subtotal
    ) {
    }
}