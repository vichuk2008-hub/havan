CREATE DATABASE IF NOT EXISTS home_inventory
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE home_inventory;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    name VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_categories_user_name UNIQUE (user_id, name),
    CONSTRAINT uq_categories_user_id UNIQUE (user_id, id),
    INDEX idx_categories_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventory_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    purchase_price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    purchase_date DATE NULL,
    expiry_date DATE NULL,
    warranty_expiry DATE NULL,
    brand VARCHAR(100) NULL,
    location VARCHAR(100) NULL,
    description TEXT NULL,
    image_url VARCHAR(1000) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_items_category_user FOREIGN KEY (user_id, category_id) REFERENCES categories(user_id, id) ON DELETE RESTRICT,
    CONSTRAINT chk_items_quantity CHECK (quantity >= 0),
    CONSTRAINT chk_items_price CHECK (purchase_price >= 0),
    CONSTRAINT uq_items_user_id UNIQUE (user_id, id),
    INDEX idx_items_user_name (user_id, name),
    INDEX idx_items_user_category (user_id, category_id),
    INDEX idx_items_user_expiry (user_id, expiry_date),
    INDEX idx_items_user_created (user_id, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS stock_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    previous_quantity INT NOT NULL,
    new_quantity INT NOT NULL,
    change_reason VARCHAR(80) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_stock_item_user FOREIGN KEY (user_id, item_id) REFERENCES inventory_items(user_id, id) ON DELETE CASCADE,
    INDEX idx_stock_item_created (item_id, created_at)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    item_id BIGINT NULL,
    type ENUM('LOW_STOCK','EXPIRY','WARRANTY','DUPLICATE','INFO') NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notifications_item_user FOREIGN KEY (user_id, item_id) REFERENCES inventory_items(user_id, id) ON DELETE CASCADE,
    INDEX idx_notifications_user_read (user_id, is_read, created_at)
) ENGINE=InnoDB;
