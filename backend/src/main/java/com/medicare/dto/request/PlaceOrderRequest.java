package com.medicare.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PlaceOrderRequest(

        @NotEmpty(message = "An order must contain at least one medicine")
        List<@NotNull @Valid OrderItemRequest> items

) {
}