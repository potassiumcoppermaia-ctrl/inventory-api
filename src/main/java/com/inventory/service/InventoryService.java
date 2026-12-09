package com.inventory.service;

import com.inventory.entity.Inventory;
import com.inventory.entity.Product;
import com.inventory.entity.Warehouse;
import com.inventory.repository.InventoryRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductService productService;
    private final WarehouseService warehouseService;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductService productService,
            WarehouseService warehouseService) {
        this.inventoryRepository = inventoryRepository;
        this.productService = productService;
        this.warehouseService = warehouseService;
    }

    @Transactional(readOnly = true)
    public List<Inventory> findAll() {
        return inventoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Inventory findById(Long id) {
        return inventoryRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found: " + id));
    }

    public Inventory create(Inventory inventory) {
        inventory.setId(null);
        inventory.setProduct(resolveProduct(inventory));
        inventory.setWarehouse(resolveWarehouse(inventory));
        return inventoryRepository.save(inventory);
    }

    public Inventory update(Long id, Inventory updates) {
        Inventory existing = findById(id);
        existing.setProduct(resolveProduct(updates));
        existing.setWarehouse(resolveWarehouse(updates));
        existing.setQuantity(updates.getQuantity());
        return inventoryRepository.save(existing);
    }

    public void delete(Long id) {
        if (!inventoryRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Inventory not found: " + id);
        }
        inventoryRepository.deleteById(id);
    }

    private Product resolveProduct(Inventory inventory) {
        if (inventory.getProduct() == null || inventory.getProduct().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "product.id is required");
        }
        return productService.findById(inventory.getProduct().getId());
    }

    private Warehouse resolveWarehouse(Inventory inventory) {
        if (inventory.getWarehouse() == null || inventory.getWarehouse().getId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "warehouse.id is required");
        }
        return warehouseService.findById(inventory.getWarehouse().getId());
    }
}
