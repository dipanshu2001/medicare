
package com.medicare.service.impl;

import com.medicare.dto.request.OrderItemRequest;
import com.medicare.dto.request.PlaceOrderRequest;
import com.medicare.dto.response.PharmacyOrderResponse;
import com.medicare.entity.Medicine;
import com.medicare.entity.Patient;
import com.medicare.entity.PharmacyOrder;
import com.medicare.entity.PharmacyOrderItem;
import com.medicare.enums.OrderStatus;
import com.medicare.repository.MedicineRepository;
import com.medicare.repository.PatientRepository;
import com.medicare.repository.PharmacyOrderRepository;
import com.medicare.service.PharmacyOrderService;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class PharmacyOrderServiceImpl implements PharmacyOrderService {

    private final PatientRepository patientRepository;
    private final MedicineRepository medicineRepository;
    private final PharmacyOrderRepository pharmacyOrderRepository;

    public PharmacyOrderServiceImpl(
            PatientRepository patientRepository,
            MedicineRepository medicineRepository,
            PharmacyOrderRepository pharmacyOrderRepository
    ) {
        this.patientRepository = patientRepository;
        this.medicineRepository = medicineRepository;
        this.pharmacyOrderRepository = pharmacyOrderRepository;
    }

    // Places an order and reduces medicine stock in one transaction.
    @Override
    @Transactional
    public PharmacyOrderResponse placeOrder(
            Long userId,
            PlaceOrderRequest request
    ) {

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient profile not found for user ID: " + userId
                ));

        // Combine duplicate medicine IDs and sort them to reduce deadlock risk.
        Map<Long, Integer> requestedMedicines = new TreeMap<>();

        try {
            for (OrderItemRequest item : request.items()) {
                requestedMedicines.merge(
                        item.medicineId(),
                        item.quantity(),
                        Math::addExact
                );
            }
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Total requested quantity is too large"
            );
        }

        PharmacyOrder order = PharmacyOrder.builder()
                .patient(patient)
                .status(OrderStatus.PENDING)
                .totalAmount(BigDecimal.ZERO)
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : requestedMedicines.entrySet()) {

            Long medicineId = entry.getKey();
            Integer quantity = entry.getValue();

            // Lock the medicine row to prevent concurrent stock overselling.
            Medicine medicine = medicineRepository
                    .findWithLockingByIdAndActiveTrue(medicineId)
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Active medicine not found with ID: " + medicineId
                    ));

            // Reject medicines whose expiry date has passed.
            if (medicine.getExpiryDate() != null
                    && medicine.getExpiryDate().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "Medicine has expired: " + medicine.getName()
                );
            }

            // Ensure sufficient stock is available.
            if (medicine.getStockQuantity() < quantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for medicine: " + medicine.getName()
                );
            }

            BigDecimal unitPrice = medicine.getUnitPrice();
            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(quantity)
            );

            PharmacyOrderItem orderItem = PharmacyOrderItem.builder()
                    .pharmacyOrder(order)
                    .medicine(medicine)
                    .quantity(quantity)
                    .unitPrice(unitPrice)
                    .build();

            order.getItems().add(orderItem);

            totalAmount = totalAmount.add(subtotal);

            // Reduce stock within the same database transaction.
            medicine.setStockQuantity(
                    medicine.getStockQuantity() - quantity
            );
        }

        order.setTotalAmount(totalAmount);

        PharmacyOrder savedOrder = pharmacyOrderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    // Returns all orders belonging to the patient, newest first.
    @Override
    @Transactional(readOnly = true)
    public List<PharmacyOrderResponse> getPatientOrders(Long userId) {

        Patient patient = patientRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Patient profile not found for user ID: " + userId
                ));

        return pharmacyOrderRepository
                .findByPatientIdOrderByOrderedAtDesc(patient.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Returns all pending orders for pharmacist review.
    @Override
    @Transactional(readOnly = true)
    public List<PharmacyOrderResponse> getPendingOrders() {

        return pharmacyOrderRepository
                .findByStatusOrderByOrderedAtAsc(OrderStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Updates an order only when the requested status transition is valid.
    @Override
    @Transactional
    public PharmacyOrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus
    ) {

        PharmacyOrder order = pharmacyOrderRepository
                .findWithLockingById(orderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Pharmacy order not found with ID: " + orderId
                ));

        OrderStatus currentStatus = order.getStatus();

        boolean validTransition =
                (currentStatus == OrderStatus.PENDING
                        && newStatus == OrderStatus.PROCESSING)
                ||
                (currentStatus == OrderStatus.PROCESSING
                        && newStatus == OrderStatus.COMPLETED);

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid order status transition: "
                            + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        PharmacyOrder updatedOrder = pharmacyOrderRepository.save(order);

        return mapToResponse(updatedOrder);
    }

    // Cancels a pending order and restores its medicine stock.
    @Override
    @Transactional
    public void cancelOrder(Long userId, Long orderId) {

        // Lock the order to prevent simultaneous status changes.
        PharmacyOrder order = pharmacyOrderRepository
                .findWithLockingById(orderId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Pharmacy order not found with ID: " + orderId
                ));

        // Ensure that the order belongs to the requesting patient.
        if (!order.getPatient().getUser().getId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You are not authorized to cancel this order"
            );
        }

        // Only pending orders can be cancelled.
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending orders can be cancelled"
            );
        }

        // Sort medicine IDs to maintain a consistent lock acquisition order.
        Map<Long, Integer> quantitiesToRestore = new TreeMap<>();

        try {
            for (PharmacyOrderItem item : order.getItems()) {
                quantitiesToRestore.merge(
                        item.getMedicine().getId(),
                        item.getQuantity(),
                        Math::addExact
                );
            }
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Stock restoration quantity is too large"
            );
        }

        // Lock each medicine and restore its stock.
        for (Map.Entry<Long, Integer> entry : quantitiesToRestore.entrySet()) {

            Medicine medicine = medicineRepository
        .findWithLockingById(entry.getKey())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Medicine not found with ID: " + entry.getKey()
                    ));

            medicine.setStockQuantity(
                    Math.addExact(
                            medicine.getStockQuantity(),
                            entry.getValue()
                    )
            );
        }

        // Mark the order as cancelled after restoring all stock.
        order.setStatus(OrderStatus.CANCELLED);

        pharmacyOrderRepository.save(order);
    }

    // Converts an order entity into its API response DTO.
    private PharmacyOrderResponse mapToResponse(PharmacyOrder order) {

        List<PharmacyOrderResponse.OrderItemResponse> items =
                new ArrayList<>();

        for (PharmacyOrderItem item : order.getItems()) {

            BigDecimal subtotal = item.getUnitPrice().multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            items.add(new PharmacyOrderResponse.OrderItemResponse(
                    item.getMedicine().getId(),
                    item.getMedicine().getName(),
                    item.getMedicine().getStrength(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    subtotal
            ));
        }

        return new PharmacyOrderResponse(
                order.getId(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getOrderedAt(),
                items
        );
    }
}
