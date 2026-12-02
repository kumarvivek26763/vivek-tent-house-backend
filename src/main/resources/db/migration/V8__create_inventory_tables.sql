CREATE TABLE inventory_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(100) NOT NULL,
    description TEXT,
    total_quantity INT NOT NULL,
    available_quantity INT NOT NULL,
    allocated_quantity INT NOT NULL,
    damaged_quantity INT NOT NULL,
    lost_quantity INT NOT NULL,
    unit VARCHAR(30),
    low_stock_threshold INT NOT NULL DEFAULT 0,
    condition_status VARCHAR(30) NOT NULL DEFAULT 'GOOD',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_inventory_items_name (name),
    INDEX idx_inventory_items_category (category),
    INDEX idx_inventory_items_available_quantity (available_quantity),
    CONSTRAINT chk_inventory_items_quantities CHECK (
        total_quantity >= 0
        AND available_quantity >= 0
        AND allocated_quantity >= 0
        AND damaged_quantity >= 0
        AND lost_quantity >= 0
        AND low_stock_threshold >= 0
    ),
    CONSTRAINT chk_inventory_items_accounting CHECK (
        total_quantity = available_quantity + allocated_quantity + damaged_quantity + lost_quantity
    )
);

CREATE TABLE inventory_allocations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    inventory_item_id BIGINT NOT NULL,
    allocated_quantity INT NOT NULL,
    returned_quantity INT NOT NULL DEFAULT 0,
    damaged_quantity INT NOT NULL DEFAULT 0,
    lost_quantity INT NOT NULL DEFAULT 0,
    allocation_status VARCHAR(30) NOT NULL DEFAULT 'ALLOCATED',
    allocated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    returned_at DATETIME,
    notes TEXT,

    PRIMARY KEY (id),
    INDEX idx_inventory_allocations_booking_id (booking_id),
    INDEX idx_inventory_allocations_inventory_item_id (inventory_item_id),
    INDEX idx_inventory_allocations_status (allocation_status),
    INDEX idx_inventory_allocations_allocated_at (allocated_at),
    CONSTRAINT fk_inventory_allocations_booking
        FOREIGN KEY (booking_id) REFERENCES bookings (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_inventory_allocations_inventory_item
        FOREIGN KEY (inventory_item_id) REFERENCES inventory_items (id)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_inventory_allocations_quantities CHECK (
        allocated_quantity > 0
        AND returned_quantity >= 0
        AND damaged_quantity >= 0
        AND lost_quantity >= 0
        AND (returned_quantity + damaged_quantity + lost_quantity) <= allocated_quantity
    )
);
