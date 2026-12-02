package com.starkgroup.vms.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.starkgroup.vms.exception.FileSizeExceededException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class CloudinaryService {

    private static final Logger log = LoggerFactory.getLogger(CloudinaryService.class);
    public static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;
    private static final Set<String> IMAGE_EXTENSIONS = Set.of(
            ".png", ".jpg", ".jpeg", ".webp", ".gif", ".bmp"
    );

    private final Cloudinary cloudinary;
    private final boolean isConfigured;
    private final String cloudName;

    public CloudinaryService(
            @Value("${cloudinary.cloud-name:}") String cloudName,
            @Value("${cloudinary.api-key:}") String apiKey,
            @Value("${cloudinary.api-secret:}") String apiSecret) {
        this.cloudName = cloudName != null ? cloudName.trim() : "";
        if (!this.cloudName.isBlank() &&
                apiKey != null && !apiKey.isBlank() &&
                apiSecret != null && !apiSecret.isBlank()) {
            this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                    "cloud_name", this.cloudName,
                    "api_key", apiKey.trim(),
                    "api_secret", apiSecret.trim(),
                    "secure", true
            ));
            this.isConfigured = true;
            log.info("CloudinaryService initialized for cloud: {}", this.cloudName);
        } else {
            this.cloudinary = null;
            this.isConfigured = false;
            log.warn("Cloudinary credentials not provided or incomplete.");
        }
    }

    public Map<String, String> uploadFile(MultipartFile file, String folder) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IOException("Uploaded file is empty.");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new FileSizeExceededException("File size exceeds the maximum allowed limit of 10MB.");
        }
        if (!isConfigured || cloudinary == null) {
            throw new IOException("Cloudinary credentials are not configured on the server.");
        }

        byte[] fileBytes = file.getBytes();
        if (fileBytes.length > MAX_FILE_SIZE_BYTES) {
            throw new FileSizeExceededException("File size exceeds the maximum allowed limit of 10MB.");
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "document";
        String cleanName = originalName.replaceAll("[^a-zA-Z0-9.-]", "_");
        boolean isImage = isImageFile(cleanName, file.getContentType());

        String resourceType = isImage ? "image" : "raw";
        String baseName = isImage ? stripExtension(cleanName) : cleanName;
        String cleanFolder = folder != null ? folder.trim().replaceAll("^/+|/+$", "") : "";
        String publicId = (!cleanFolder.isBlank() ? cleanFolder + "/" : "") + UUID.randomUUID() + "_" + baseName;

        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(fileBytes, ObjectUtils.asMap(
                    "public_id", publicId,
                    "resource_type", resourceType,
                    "overwrite", true
            ));
            String secureUrl = (String) uploadResult.get("secure_url");
            if (secureUrl == null || secureUrl.isBlank()) {
                secureUrl = (String) uploadResult.get("url");
            }
            if (secureUrl == null || secureUrl.isBlank()) {
                throw new IOException("Cloudinary did not return a valid file URL.");
            }
            String returnedPublicId = (String) uploadResult.get("public_id");
            log.info("Uploaded {} file to Cloudinary ({}): {}", resourceType, this.cloudName, secureUrl);
            return Map.of("url", secureUrl, "publicId", returnedPublicId != null ? returnedPublicId : publicId);
        } catch (IOException e) {
            throw e;
        } catch (Exception e) {
            log.error("Cloudinary upload failed for file {}: {}", cleanName, e.getMessage(), e);
            throw new IOException("Cloudinary upload failed: " + e.getMessage(), e);
        }
    }

    private boolean isImageFile(String filename, String contentType) {
        if (contentType != null && contentType.toLowerCase(Locale.ENGLISH).startsWith("image/")) {
            return true;
        }
        String lower = filename.toLowerCase(Locale.ENGLISH);
        return IMAGE_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }

    private String stripExtension(String filename) {
        int dotIdx = filename.lastIndexOf('.');
        return (dotIdx > 0) ? filename.substring(0, dotIdx) : filename;
    }

    /**
     * Checks whether the given URL belongs to this backend's configured Cloudinary account.
     */
    public boolean isOwnCloudinaryUrl(String url) {
        if (!isConfigured || cloudName.isBlank() || url == null || url.isBlank()) {
            return false;
        }
        return url.toLowerCase(Locale.ENGLISH)
                .contains("res.cloudinary.com/" + cloudName.toLowerCase(Locale.ENGLISH) + "/");
    }

    /**
     * Deletes a Cloudinary asset ONLY if it was stored in this application's own Cloudinary cloud
     * and has a valid publicId. External links or other Cloudinary cloud URLs are skipped cleanly.
     */
    public void deleteFileIfOwned(String publicId, String url) {
        if (!isConfigured || cloudinary == null || publicId == null || publicId.isBlank()) {
            return;
        }
        if (url != null && !url.isBlank() && !isOwnCloudinaryUrl(url)) {
            log.info("Skipping Cloudinary deletion for non-owned URL: {}", url);
            return;
        }
        destroyWithDetectedResourceType(publicId, url);
    }

    public void deleteFile(String publicId) {
        if (isConfigured && cloudinary != null && publicId != null && !publicId.isBlank()) {
            destroyWithDetectedResourceType(publicId, null);
        }
    }

    private void destroyWithDetectedResourceType(String publicId, String url) {
        String resourceType = "image";
        if (url != null && url.contains("/raw/upload/")) {
            resourceType = "raw";
        } else if (url != null && url.contains("/video/upload/")) {
            resourceType = "video";
        }
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", resourceType));
            if ("image".equals(resourceType) && !"ok".equals(result.get("result"))) {
                cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "raw"));
            }
            log.info("Deleted file from Cloudinary with publicId: {}", publicId);
        } catch (Exception e) {
            log.warn("Failed to delete Cloudinary asset {}: {}", publicId, e.getMessage());
        }
    }
}
