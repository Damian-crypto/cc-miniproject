package com.miniproject.inventoryservice.dto;

public record StockAvailabilityResponse(
        String sku,
        Integer availableQuantity,
        boolean inStock
) {
}
