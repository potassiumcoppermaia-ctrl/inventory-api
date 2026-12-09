package com.inventory.config;

import com.inventory.entity.Inventory;
import com.inventory.entity.Product;
import com.inventory.entity.Warehouse;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.WarehouseRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;

    public DataLoader(
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository,
            InventoryRepository inventoryRepository) {
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }

        Product keyboard = new Product();
        keyboard.setName("Mechanical Keyboard");
        keyboard.setDescription("RGB mechanical keyboard");
        keyboard.setSku("KB-001");
        keyboard.setPrice(new BigDecimal("89.99"));
        keyboard = productRepository.save(keyboard);

        Product mouse = new Product();
        mouse.setName("Wireless Mouse");
        mouse.setDescription("Ergonomic wireless mouse");
        mouse.setSku("MS-001");
        mouse.setPrice(new BigDecimal("39.99"));
        mouse = productRepository.save(mouse);

        Product monitor = new Product();
        monitor.setName("27-inch Monitor");
        monitor.setDescription("1440p IPS display");
        monitor.setSku("MN-001");
        monitor.setPrice(new BigDecimal("299.00"));
        monitor = productRepository.save(monitor);

        Warehouse east = new Warehouse();
        east.setName("East Hub");
        east.setLocation("New York");
        east = warehouseRepository.save(east);

        Warehouse west = new Warehouse();
        west.setName("West Hub");
        west.setLocation("San Francisco");
        west = warehouseRepository.save(west);

        Inventory stock1 = new Inventory();
        stock1.setProduct(keyboard);
        stock1.setWarehouse(east);
        stock1.setQuantity(50);
        inventoryRepository.save(stock1);

        Inventory stock2 = new Inventory();
        stock2.setProduct(mouse);
        stock2.setWarehouse(east);
        stock2.setQuantity(120);
        inventoryRepository.save(stock2);

        Inventory stock3 = new Inventory();
        stock3.setProduct(monitor);
        stock3.setWarehouse(west);
        stock3.setQuantity(25);
        inventoryRepository.save(stock3);
    }
}
