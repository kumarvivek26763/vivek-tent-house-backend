CREATE TABLE gallery_images (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    category VARCHAR(50) NOT NULL,
    image_url VARCHAR(1000) NOT NULL,
    drive_file_id VARCHAR(255),
    featured BOOLEAN NOT NULL DEFAULT FALSE,
    published BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_gallery_images_title (title),
    INDEX idx_gallery_images_category (category),
    INDEX idx_gallery_images_published (published),
    INDEX idx_gallery_images_featured (featured),
    INDEX idx_gallery_images_display_order (display_order),
    INDEX idx_gallery_images_drive_file_id (drive_file_id),
    INDEX idx_gallery_images_published_order (published, display_order, created_at),
    INDEX idx_gallery_images_featured_published_order (featured, published, display_order),
    INDEX idx_gallery_images_category_published_order (category, published, display_order),
    CONSTRAINT chk_gallery_images_display_order CHECK (display_order >= 0)
);
