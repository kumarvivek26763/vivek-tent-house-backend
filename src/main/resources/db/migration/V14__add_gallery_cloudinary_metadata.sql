-- Additive, backward-compatible extension for Cloudinary-hosted gallery media.
-- Every new column has a default, so all existing Google Drive rows stay readable and
-- unchanged. image_url continues to hold the display URL for both providers.

ALTER TABLE gallery_images
    ADD COLUMN media_type VARCHAR(20) NOT NULL DEFAULT 'IMAGE' AFTER drive_file_id,
    ADD COLUMN storage_provider VARCHAR(20) NOT NULL DEFAULT 'GOOGLE_DRIVE' AFTER media_type,
    ADD COLUMN cloudinary_public_id VARCHAR(255) NULL AFTER storage_provider,
    ADD COLUMN cloudinary_format VARCHAR(20) NULL AFTER cloudinary_public_id,
    ADD COLUMN original_filename VARCHAR(255) NULL AFTER cloudinary_format,
    ADD INDEX idx_gallery_images_storage_provider (storage_provider),
    ADD INDEX idx_gallery_images_public_id (cloudinary_public_id),
    ADD CONSTRAINT chk_gallery_images_media_type CHECK (media_type IN ('IMAGE', 'VIDEO')),
    ADD CONSTRAINT chk_gallery_images_storage_provider CHECK (storage_provider IN ('GOOGLE_DRIVE', 'CLOUDINARY'));
