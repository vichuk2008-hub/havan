USE home_inventory;

-- Apply only to databases created with the earlier schema.sql.
-- These checks will fail rather than silently retain cross-account references.
ALTER TABLE categories
    ADD CONSTRAINT uq_categories_user_id UNIQUE (user_id, id);

ALTER TABLE inventory_items
    ADD CONSTRAINT uq_items_user_id UNIQUE (user_id, id);

ALTER TABLE inventory_items
    DROP FOREIGN KEY fk_items_category,
    ADD CONSTRAINT fk_items_category_user
        FOREIGN KEY (user_id, category_id) REFERENCES categories (user_id, id) ON DELETE RESTRICT;

ALTER TABLE stock_history
    DROP FOREIGN KEY fk_stock_item,
    ADD CONSTRAINT fk_stock_item_user
        FOREIGN KEY (user_id, item_id) REFERENCES inventory_items (user_id, id) ON DELETE CASCADE;

ALTER TABLE notifications
    DROP FOREIGN KEY fk_notifications_item,
    ADD CONSTRAINT fk_notifications_item_user
        FOREIGN KEY (user_id, item_id) REFERENCES inventory_items (user_id, id) ON DELETE CASCADE;
