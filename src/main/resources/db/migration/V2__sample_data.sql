-- Sample records consistent with DataLoader

INSERT INTO products (name, description, sku, price) VALUES
    ('Mechanical Keyboard', 'RGB mechanical keyboard', 'KB-001', 89.99),
    ('Wireless Mouse', 'Ergonomic wireless mouse', 'MS-001', 39.99),
    ('27-inch Monitor', '1440p IPS display', 'MN-001', 299.00);

INSERT INTO warehouses (name, location) VALUES
    ('East Hub', 'New York'),
    ('West Hub', 'San Francisco');

INSERT INTO inventory (product_id, warehouse_id, quantity)
SELECT p.id, w.id, 50
FROM products p
CROSS JOIN warehouses w
WHERE p.sku = 'KB-001' AND w.name = 'East Hub';

INSERT INTO inventory (product_id, warehouse_id, quantity)
SELECT p.id, w.id, 120
FROM products p
CROSS JOIN warehouses w
WHERE p.sku = 'MS-001' AND w.name = 'East Hub';

INSERT INTO inventory (product_id, warehouse_id, quantity)
SELECT p.id, w.id, 25
FROM products p
CROSS JOIN warehouses w
WHERE p.sku = 'MN-001' AND w.name = 'West Hub';
