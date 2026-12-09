package com.medicare.controller;

import com.medicare.dto.request.PlaceOrderRequest;
import com.medicare.dto.response.PharmacyOrderResponse;
import com.medicare.enums.OrderStatus;
import com.medicare.service.PharmacyOrderService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pharmacy/orders")
public class PharmacyOrderController {

    private final PharmacyOrderService pharmacyOrderService;

    public PharmacyOrderController(
            PharmacyOrderService pharmacyOrderService) {
        this.pharmacyOrderService = pharmacyOrderService;
    }

    // Places a pharmacy order for the authenticated patient.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PharmacyOrderResponse placeOrder(
            @RequestParam Long userId,
            @Valid @RequestBody PlaceOrderRequest request) {
        return pharmacyOrderService.placeOrder(userId, request);
    }

    // Returns the authenticated patient's order history.
    @GetMapping("/my-orders")
    public List<PharmacyOrderResponse> getMyOrders(
            @RequestParam Long userId) {
        return pharmacyOrderService.getPatientOrders(userId);
    }

    // Returns all pending orders for pharmacist review.
    @GetMapping("/pending")
    public List<PharmacyOrderResponse> getPendingOrders() {
        return pharmacyOrderService.getPendingOrders();
    }

    // Updates the status of an order after pharmacist processing.
    @PatchMapping("/{orderId}/status")
    public PharmacyOrderResponse updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {
        return pharmacyOrderService.updateOrderStatus(orderId, status);
    }

    // Cancels a patient's pending order and restores medicine stock.
    @PatchMapping("/{orderId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelOrder(
            @PathVariable Long orderId,
            @RequestParam Long userId) {
        pharmacyOrderService.cancelOrder(userId, orderId);
    }
}