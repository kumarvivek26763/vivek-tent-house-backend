package com.vivektenthouse.vivektenthousebackend.gallery.controller;

import com.vivektenthouse.vivektenthousebackend.auth.security.CustomAccessDeniedHandler;
import com.vivektenthouse.vivektenthousebackend.auth.security.CustomUserDetailsService;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationEntryPoint;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtAuthenticationFilter;
import com.vivektenthouse.vivektenthousebackend.auth.security.JwtService;
import com.vivektenthouse.vivektenthousebackend.config.SecurityConfig;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryImageResponse;
import com.vivektenthouse.vivektenthousebackend.gallery.dto.GalleryUploadRequest;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryCategory;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryMediaType;
import com.vivektenthouse.vivektenthousebackend.gallery.enums.GalleryStorageProvider;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryAuthenticationException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryDeleteException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUnavailableException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.CloudinaryUploadException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.FileTooLargeException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidGalleryRequestException;
import com.vivektenthouse.vivektenthousebackend.gallery.exception.InvalidMediaFileException;
import com.vivektenthouse.vivektenthousebackend.gallery.service.GalleryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GalleryController.class)
@Import({
        SecurityConfig.class,
        JwtAuthenticationFilter.class,
        JwtAuthenticationEntryPoint.class,
        CustomAccessDeniedHandler.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "app.jwt.expiration-ms=3600000",
        "app.cors.allowed-origins=http://localhost:3000"
})
class GalleryControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GalleryService galleryService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousCannotUploadMedia() throws Exception {
        mockMvc.perform(uploadRequest())
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "STAFF")
    void staffCannotUploadMedia() throws Exception {
        mockMvc.perform(uploadRequest())
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanUploadMediaAndReceivesCloudinaryMetadata() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class))).thenReturn(sampleResponse());

        mockMvc.perform(uploadRequest())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.mediaType").value("IMAGE"))
                .andExpect(jsonPath("$.storageProvider").value("CLOUDINARY"))
                .andExpect(jsonPath("$.cloudinaryPublicId").value("vivek-tent-house/gallery/images/id-1"))
                .andExpect(jsonPath("$.imageUrl").value("https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg"))
                .andExpect(jsonPath("$.apiSecret").doesNotExist());
    }

    @Test
    void publicGalleryGetEndpointsRemainAccessible() throws Exception {
        when(galleryService.getPublishedImages(anyInt(), anyInt())).thenReturn(List.of());
        when(galleryService.getImageById(any())).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/v1/gallery"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/gallery/42"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousCannotDeleteGalleryRecord() throws Exception {
        mockMvc.perform(delete("/api/v1/gallery/admin/42"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanDeleteGalleryRecord() throws Exception {
        mockMvc.perform(delete("/api/v1/gallery/admin/42"))
                .andExpect(status().isNoContent());

        verify(galleryService).deleteImage(42L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void legacyPutRejectsCloudinaryUrlChangeWithBadRequest() throws Exception {
        String message = "Cannot change imageUrl of a Cloudinary record through this endpoint. "
                + "Use PUT /api/v1/gallery/admin/42/media to replace the media.";
        when(galleryService.updateImage(any(), any())).thenThrow(new InvalidGalleryRequestException(message));

        mockMvc.perform(put("/api/v1/gallery/admin/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated Title",
                                  "category": "WEDDING",
                                  "imageUrl": "https://drive.google.com/file/d/drive-file-999/view"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(message))
                .andExpect(jsonPath("$.path").value("/api/v1/gallery/admin/42"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void invalidMediaReturnsBadRequestEnvelope() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class)))
                .thenThrow(new InvalidMediaFileException("File content is not a supported image or video."));

        mockMvc.perform(uploadRequest())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("File content is not a supported image or video."))
                .andExpect(jsonPath("$.path").value("/api/v1/gallery/upload"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void oversizedFileReturnsPayloadTooLarge() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class)))
                .thenThrow(new FileTooLargeException("Video file exceeds the maximum allowed size of 100 MB."));

        mockMvc.perform(uploadRequest())
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.status").value(413));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cloudinaryUploadFailureReturnsBadGateway() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class)))
                .thenThrow(new CloudinaryUploadException());

        mockMvc.perform(uploadRequest())
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Media upload failed. Please try again later."));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cloudinaryUnavailableReturnsServiceUnavailable() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class)))
                .thenThrow(new CloudinaryUnavailableException());

        mockMvc.perform(uploadRequest())
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cloudinaryAuthenticationFailureReturnsSafeServerError() throws Exception {
        when(galleryService.uploadMedia(any(GalleryUploadRequest.class)))
                .thenThrow(new CloudinaryAuthenticationException());

        mockMvc.perform(uploadRequest())
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Media storage authentication failed. Check the server configuration."));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void cloudinaryDeleteFailureReturnsBadGateway() throws Exception {
        org.mockito.Mockito.doThrow(new CloudinaryDeleteException()).when(galleryService).deleteImage(42L);

        mockMvc.perform(delete("/api/v1/gallery/admin/42"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("Media deletion failed. Please try again later."));
    }

    private static org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder uploadRequest() {
        return multipart("/api/v1/gallery/upload")
                .file(new MockMultipartFile("file", "wedding.jpg", "image/jpeg", new byte[]{1, 2, 3}))
                .param("title", "Wedding Decor")
                .param("category", "WEDDING");
    }

    private static GalleryImageResponse sampleResponse() {
        return new GalleryImageResponse(
                42L, "Wedding Decor", "Decor", GalleryCategory.WEDDING,
                "https://res.cloudinary.com/demo/image/upload/v1/id-1.jpg", null,
                false, false, 0, LocalDateTime.now(), LocalDateTime.now(),
                GalleryMediaType.IMAGE, GalleryStorageProvider.CLOUDINARY,
                "vivek-tent-house/gallery/images/id-1", "jpg", "wedding.jpg");
    }
}
