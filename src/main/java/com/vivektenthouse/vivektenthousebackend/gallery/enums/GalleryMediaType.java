package com.vivektenthouse.vivektenthousebackend.gallery.enums;

/**
 * The kind of media stored in a gallery record.
 *
 * <p>Legacy Google Drive records are images and are stored as {@code IMAGE} with
 * {@link GalleryStorageProvider#GOOGLE_DRIVE}, so existing rows remain valid without
 * any data rewrite.</p>
 */
public enum GalleryMediaType {
    IMAGE,
    VIDEO
}
