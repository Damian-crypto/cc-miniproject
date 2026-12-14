package com.miniproject.inventoryservice.controller;

import com.miniproject.inventoryservice.dto.AdjustStockRequest;
import com.miniproject.inventoryservice.dto.CreateInventoryItemRequest;
import com.miniproject.inventoryservice.dto.InventoryItemResponse;
import com.miniproject.inventoryservice.dto.StockAvailabilityResponse;
import com.miniproject.inventoryservice.dto.UpdateInventoryItemRequest;
import com.miniproject.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryItemResponse> createItem(@Valid @RequestBody CreateInventoryItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.createItem(request));
    }

    @GetMapping
    public ResponseEntity<List<InventoryItemResponse>> getAllItems() {
        return ResponseEntity.ok(inventoryService.getAllItems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> getItemById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getItemById(id));
    }

    @GetMapping("/sku/{sku}")
    public ResponseEntity<InventoryItemResponse> getItemBySku(@PathVariable String sku) {
        return ResponseEntity.ok(inventoryService.getItemBySku(sku));
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryItemResponse> updateItem(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInventoryItemRequest request
    ) {
        return ResponseEntity.ok(inventoryService.updateItem(id, request));
    }

    @PostMapping("/sku/{sku}/adjust")
    public ResponseEntity<InventoryItemResponse> adjustStock(
            @PathVariable String sku,
            @Valid @RequestBody AdjustStockRequest request
    ) {
        return ResponseEntity.ok(inventoryService.adjustStock(sku, request));
    }

    @GetMapping("/sku/{sku}/availability")
    public ResponseEntity<StockAvailabilityResponse> checkAvailability(
            @PathVariable String sku,
            @RequestParam(defaultValue = "1") @Min(value = 1, message = "Required quantity must be at least 1") int quantity
    ) {
        return ResponseEntity.ok(inventoryService.checkAvailability(sku, quantity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long id) {
        inventoryService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }
}
