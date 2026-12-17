package com.vivektenthouse.vivektenthousebackend.gallery.enums;

/**
 * Identifies which external service owns the binary asset referenced by a gallery record.
 *
 * <p>This value, never a parsed URL, decides whether a delete/replace operation is allowed
 * to call Cloudinary. Legacy Google Drive rows keep their original URLs and are never
 * passed to the Cloudinary SDK.</p>
 */
public enum GalleryStorageProvider {
    GOOGLE_DRIVE,
    CLOUDINARY
}
