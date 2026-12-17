package com.vivektenthouse.vivektenthousebackend.gallery.controller;

import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageOrderRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageResponse;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageStatusRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageUpdateRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryUploadRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.service.GalleryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gallery")
public class GalleryController {

    private final GalleryService galleryService;

    public GalleryController(GalleryService galleryService) {
        this.galleryService = galleryService;
    }

    @PostMapping
    public ResponseEntity<GalleryImageResponse> createGalleryImage(
            @Valid @RequestBody GalleryImageRequest request) {
        GalleryImageResponse createdImage = galleryService.createGalleryImage(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdImage);
    }

    /**
     * Authenticated, server-side Cloudinary upload. The JSON create endpoint above remains
     * unchanged and continues to accept legacy Google Drive URLs.
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GalleryImageResponse> uploadMedia(
            @Valid @ModelAttribute GalleryUploadRequest request) {
        GalleryImageResponse uploaded = galleryService.uploadMedia(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(uploaded);
    }

    @PutMapping(value = "/admin/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<GalleryImageResponse> replaceMedia(
            @PathVariable Long id,
            @Valid @ModelAttribute GalleryUploadRequest request) {
        return ResponseEntity.ok(galleryService.replaceMedia(id, request));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<GalleryImageResponse>> getAllImages(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(galleryService.getAllImages(page, size));
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<GalleryImageResponse> getImageById(@PathVariable Long id) {
        return ResponseEntity.ok(galleryService.getImageById(id));
    }

    @PutMapping("/admin/{id}")
    public ResponseEntity<GalleryImageResponse> updateImage(
            @PathVariable Long id,
            @Valid @RequestBody GalleryImageUpdateRequest request) {
        return ResponseEntity.ok(galleryService.updateImage(id, request));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long id) {
        galleryService.deleteImage(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/admin/{id}/publish")
    public ResponseEntity<GalleryImageResponse> publishImage(@PathVariable Long id) {
        return ResponseEntity.ok(galleryService.publishImage(id));
    }

    @PatchMapping("/admin/{id}/unpublish")
    public ResponseEntity<GalleryImageResponse> unpublishImage(@PathVariable Long id) {
        return ResponseEntity.ok(galleryService.unpublishImage(id));
    }

    @PatchMapping("/admin/{id}/featured")
    public ResponseEntity<GalleryImageResponse> markAsFeatured(
            @PathVariable Long id,
            @Valid @RequestBody GalleryImageStatusRequest request) {
        return ResponseEntity.ok(galleryService.markAsFeatured(id, request.getFeatured()));
    }

    @PatchMapping("/admin/{id}/order")
    public ResponseEntity<GalleryImageResponse> updateDisplayOrder(
            @PathVariable Long id,
            @Valid @RequestBody GalleryImageOrderRequest request) {
        return ResponseEntity.ok(galleryService.updateDisplayOrder(id, request.getDisplayOrder()));
    }

    @GetMapping
    public ResponseEntity<List<GalleryImageResponse>> getPublishedImages(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(galleryService.getPublishedImages(page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GalleryImageResponse> getPublicImageById(@PathVariable Long id) {
        return ResponseEntity.ok(galleryService.getPublicImageById(id));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<List<GalleryImageResponse>> getImagesByCategory(
            @PathVariable GalleryCategory category,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(galleryService.getImagesByCategory(category, page, size));
    }

    @GetMapping("/featured")
    public ResponseEntity<List<GalleryImageResponse>> getFeaturedImages(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(galleryService.getFeaturedImages(page, size));
    }

    @GetMapping("/search")
    public ResponseEntity<List<GalleryImageResponse>> searchImages(
            @RequestParam(name = "title") String title,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(galleryService.searchImages(title, page, size));
    }
}
