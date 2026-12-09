package com.inventory.service;

import com.inventory.entity.Warehouse;
import com.inventory.repository.WarehouseRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public WarehouseService(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional(readOnly = true)
    public List<Warehouse> findAll() {
        return warehouseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Warehouse findById(Long id) {
        return warehouseRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Warehouse not found: " + id));
    }

    public Warehouse create(Warehouse warehouse) {
        warehouse.setId(null);
        return warehouseRepository.save(warehouse);
    }

    public Warehouse update(Long id, Warehouse updates) {
        Warehouse existing = findById(id);
        existing.setName(updates.getName());
        existing.setLocation(updates.getLocation());
        return warehouseRepository.save(existing);
    }

    public void delete(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Warehouse not found: " + id);
        }
        warehouseRepository.deleteById(id);
    }
}
