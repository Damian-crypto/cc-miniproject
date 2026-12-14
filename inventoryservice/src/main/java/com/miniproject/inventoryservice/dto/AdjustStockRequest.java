package com.miniproject.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;

public record AdjustStockRequest(
        @NotNull(message = "Quantity delta is required")
        Integer quantityDelta
) {
}
