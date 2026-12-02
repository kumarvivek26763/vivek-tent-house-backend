package com.vivektenthouse.vivektenthousebackend.gallery.repository;

import com.vivektenthouse.vivektenthousebackend.gallery.entity.GalleryImage;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GalleryRepository extends JpaRepository<GalleryImage, Long> {

    Optional<GalleryImage> findByIdAndPublishedTrue(Long id);

    Page<GalleryImage> findByPublishedTrue(Pageable pageable);

    Page<GalleryImage> findByPublishedTrueAndFeaturedTrue(Pageable pageable);

    Page<GalleryImage> findByPublishedTrueAndCategory(GalleryCategory category, Pageable pageable);

    Page<GalleryImage> findByPublishedTrueAndTitleContainingIgnoreCase(String title, Pageable pageable);

    Page<GalleryImage> findByCategory(GalleryCategory category, Pageable pageable);

    Page<GalleryImage> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
