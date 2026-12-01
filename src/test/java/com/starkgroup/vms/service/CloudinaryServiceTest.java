package com.starkgroup.vms.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CloudinaryServiceTest {

    @Test
    @DisplayName("isOwnCloudinaryUrl matches only URLs belonging to configured cloudName")
    void isOwnCloudinaryUrl_MatchesOnlyOwnCloud() {
        CloudinaryService service = new CloudinaryService("my-company-cloud", "key123", "secret123");

        assertThat(service.isOwnCloudinaryUrl("https://res.cloudinary.com/my-company-cloud/image/upload/v123/doc.png")).isTrue();
        assertThat(service.isOwnCloudinaryUrl("https://res.cloudinary.com/MY-COMPANY-CLOUD/raw/upload/v123/file.pdf")).isTrue();
        assertThat(service.isOwnCloudinaryUrl("https://res.cloudinary.com/other-cloud/image/upload/v123/doc.png")).isFalse();
        assertThat(service.isOwnCloudinaryUrl("https://drive.google.com/file/d/abc/view")).isFalse();
        assertThat(service.isOwnCloudinaryUrl("")).isFalse();
        assertThat(service.isOwnCloudinaryUrl(null)).isFalse();
    }

    @Test
    @DisplayName("isOwnCloudinaryUrl returns false when Cloudinary credentials are not configured")
    void isOwnCloudinaryUrl_UnconfiguredReturnsFalse() {
        CloudinaryService service = new CloudinaryService("", "", "");
        assertThat(service.isOwnCloudinaryUrl("https://res.cloudinary.com/stark-vms/image/upload/v123/doc.png")).isFalse();
    }

    @Test
    @DisplayName("uploadFile throws IOException instead of returning fake fallback URL when unconfigured")
    void uploadFile_UnconfiguredThrowsException() {
        CloudinaryService service = new CloudinaryService("", "", "");
        MockMultipartFile file = new MockMultipartFile("file", "license.pdf", "application/pdf", "PDF".getBytes());

        assertThatThrownBy(() -> service.uploadFile(file, "vms/documents"))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("not configured");
    }

    @Test
    @DisplayName("uploadFile throws IOException when file is empty")
    void uploadFile_EmptyThrowsException() {
        CloudinaryService service = new CloudinaryService("my-cloud", "key", "secret");
        MockMultipartFile empty = new MockMultipartFile("file", "empty.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> service.uploadFile(empty, "vms/documents"))
                .isInstanceOf(IOException.class)
                .hasMessageContaining("empty");
    }
}
