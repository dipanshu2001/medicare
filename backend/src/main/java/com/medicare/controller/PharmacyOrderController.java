
package com.medicare.controller;

import com.medicare.dto.request.PlaceOrderRequest;
import com.medicare.dto.response.PharmacyOrderResponse;
import com.medicare.entity.User;
import com.medicare.enums.OrderStatus;
import com.medicare.repository.UserRepository;
import com.medicare.service.PharmacyOrderService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pharmacy/orders")
public class PharmacyOrderController {

    private final PharmacyOrderService pharmacyOrderService;
    private final UserRepository userRepository;

    public PharmacyOrderController(
            PharmacyOrderService pharmacyOrderService,
            UserRepository userRepository) {
        this.pharmacyOrderService = pharmacyOrderService;
        this.userRepository = userRepository;
    }

    // Places a pharmacy order for the authenticated patient.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('PATIENT')")
    public PharmacyOrderResponse placeOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody PlaceOrderRequest request) {

        Long userId = getAuthenticatedUserId(userDetails);

        return pharmacyOrderService.placeOrder(userId, request);
    }

    // Returns the authenticated patient's order history.
    @GetMapping("/my-orders")
    @PreAuthorize("hasRole('PATIENT')")
    public List<PharmacyOrderResponse> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails) {

        Long userId = getAuthenticatedUserId(userDetails);

        return pharmacyOrderService.getPatientOrders(userId);
    }

    // Returns all pending orders for pharmacist review.
    @GetMapping("/pending")
    @PreAuthorize("hasRole('PHARMACIST')")
    public List<PharmacyOrderResponse> getPendingOrders() {
        return pharmacyOrderService.getPendingOrders();
    }

    // Updates the status of an order after pharmacist processing.
    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasRole('PHARMACIST')")
    public PharmacyOrderResponse updateOrderStatus(
            @PathVariable Long orderId,
            @RequestParam OrderStatus status) {

        return pharmacyOrderService.updateOrderStatus(orderId, status);
    }

    // Cancels a patient's pending order and restores medicine stock.
    @PatchMapping("/{orderId}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('PATIENT')")
    public void cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        Long userId = getAuthenticatedUserId(userDetails);

        pharmacyOrderService.cancelOrder(userId, orderId);
    }

    // Resolves the database user ID from the authenticated user's email.
    private Long getAuthenticatedUserId(UserDetails userDetails) {

        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() ->
                        new EntityNotFoundException("Authenticated user not found"));

        return user.getId();
    }
}
