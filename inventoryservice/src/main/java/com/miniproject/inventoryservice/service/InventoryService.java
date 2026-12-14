package com.miniproject.inventoryservice.service;

import com.miniproject.inventoryservice.dto.AdjustStockRequest;
import com.miniproject.inventoryservice.dto.CreateInventoryItemRequest;
import com.miniproject.inventoryservice.dto.InventoryItemResponse;
import com.miniproject.inventoryservice.dto.StockAvailabilityResponse;
import com.miniproject.inventoryservice.dto.UpdateInventoryItemRequest;
import com.miniproject.inventoryservice.exception.InsufficientStockException;
import com.miniproject.inventoryservice.exception.ResourceAlreadyExistsException;
import com.miniproject.inventoryservice.exception.ResourceNotFoundException;
import com.miniproject.inventoryservice.model.InventoryItem;
import com.miniproject.inventoryservice.repository.InventoryItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;

    @Transactional
    public InventoryItemResponse createItem(CreateInventoryItemRequest request) {
        if (inventoryItemRepository.existsBySku(request.sku())) {
            throw new ResourceAlreadyExistsException("Inventory item with SKU already exists: " + request.sku());
        }

        InventoryItem item = InventoryItem.builder()
                .sku(request.sku())
                .name(request.name())
                .description(request.description())
                .quantity(request.quantity())
                .unitPrice(request.unitPrice())
                .build();

        return InventoryItemResponse.from(inventoryItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public List<InventoryItemResponse> getAllItems() {
        return inventoryItemRepository.findAll().stream()
                .map(InventoryItemResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public InventoryItemResponse getItemById(Long id) {
        return InventoryItemResponse.from(findItemById(id));
    }

    @Transactional(readOnly = true)
    public InventoryItemResponse getItemBySku(String sku) {
        return InventoryItemResponse.from(findItemBySku(sku));
    }

    @Transactional
    public InventoryItemResponse updateItem(Long id, UpdateInventoryItemRequest request) {
        InventoryItem item = findItemById(id);
        item.setName(request.name());
        item.setDescription(request.description());
        item.setQuantity(request.quantity());
        item.setUnitPrice(request.unitPrice());
        return InventoryItemResponse.from(inventoryItemRepository.save(item));
    }

    @Transactional
    public InventoryItemResponse adjustStock(String sku, AdjustStockRequest request) {
        InventoryItem item = findItemBySku(sku);
        int updatedQuantity = item.getQuantity() + request.quantityDelta();
        if (updatedQuantity < 0) {
            throw new InsufficientStockException(
                    "Insufficient stock for SKU " + sku + ". Available: " + item.getQuantity()
            );
        }
        item.setQuantity(updatedQuantity);
        return InventoryItemResponse.from(inventoryItemRepository.save(item));
    }

    @Transactional(readOnly = true)
    public StockAvailabilityResponse checkAvailability(String sku, int requiredQuantity) {
        InventoryItem item = findItemBySku(sku);
        boolean inStock = item.getQuantity() >= requiredQuantity;
        return new StockAvailabilityResponse(item.getSku(), item.getQuantity(), inStock);
    }

    @Transactional
    public void deleteItem(Long id) {
        InventoryItem item = findItemById(id);
        inventoryItemRepository.delete(item);
    }

    private InventoryItem findItemById(Long id) {
        return inventoryItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with id: " + id));
    }

    private InventoryItem findItemBySku(String sku) {
        return inventoryItemRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory item not found with SKU: " + sku));
    }
}
