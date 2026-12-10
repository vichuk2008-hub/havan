USE home_inventory;

-- Register an account in the application first, then set this to that account's email.
SET @sample_email = 'your-account@example.com';
SET @sample_user_id = (SELECT id FROM users WHERE email = @sample_email);

INSERT IGNORE INTO categories (user_id, name)
SELECT @sample_user_id, names.name
FROM (
    SELECT 'Electronics' AS name UNION ALL SELECT 'Furniture' UNION ALL
    SELECT 'Kitchen Appliances' UNION ALL SELECT 'Groceries' UNION ALL
    SELECT 'Clothing' UNION ALL SELECT 'Medicines' UNION ALL
    SELECT 'Cleaning Supplies' UNION ALL SELECT 'Other'
) AS names
WHERE @sample_user_id IS NOT NULL;

INSERT INTO inventory_items
    (user_id, category_id, name, quantity, purchase_price, purchase_date, expiry_date, warranty_expiry, brand, location, description)
SELECT @sample_user_id, c.id, 'Air purifier', 1, 189.99, '2025-03-12', NULL, '2027-03-12', 'Blueair', 'Living room', 'HEPA air purifier'
FROM categories c WHERE c.user_id = @sample_user_id AND c.name = 'Electronics'
AND NOT EXISTS (SELECT 1 FROM inventory_items i WHERE i.user_id = @sample_user_id AND i.name = 'Air purifier');

INSERT INTO inventory_items
    (user_id, category_id, name, quantity, purchase_price, purchase_date, expiry_date, brand, location, description)
SELECT @sample_user_id, c.id, 'Olive oil', 2, 12.50, '2026-10-10', '2027-06-10', 'Terra', 'Kitchen pantry', 'Extra virgin olive oil'
FROM categories c WHERE c.user_id = @sample_user_id AND c.name = 'Groceries'
AND NOT EXISTS (SELECT 1 FROM inventory_items i WHERE i.user_id = @sample_user_id AND i.name = 'Olive oil');

INSERT INTO inventory_items
    (user_id, category_id, name, quantity, purchase_price, purchase_date, expiry_date, brand, location, description)
SELECT @sample_user_id, c.id, 'Dish soap', 1, 4.25, '2026-12-01', NULL, 'Seventh Generation', 'Kitchen', 'Free and clear'
FROM categories c WHERE c.user_id = @sample_user_id AND c.name = 'Cleaning Supplies'
AND NOT EXISTS (SELECT 1 FROM inventory_items i WHERE i.user_id = @sample_user_id AND i.name = 'Dish soap');
