package com.starkgroup.vms.service;

import com.starkgroup.vms.domain.Vehicle;
import com.starkgroup.vms.domain.VehicleDocument;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.exception.InvalidDocumentException;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.service.impl.VehicleDocumentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehicleDocumentServiceTest {

    @Mock
    private VehicleDocumentRepository documentRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private CloudinaryService cloudinaryService;

    @InjectMocks
    private VehicleDocumentServiceImpl documentService;

    private Vehicle sampleVehicle;

    @BeforeEach
    void setUp() {
        sampleVehicle = new Vehicle(1L, "STK-8421", "Stark Logistics", "Truck", "Volvo", "FH16", "Active");
    }

    @Test
    @DisplayName("Tax Token, Insurance, and Fitness documents require expiryDate on create")
    void createDocument_ExpiryRequiredTypesWithoutExpiryDate_ThrowsInvalidDocumentException() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));

        for (String type : new String[]{"TAX_TOKEN", "INSURANCE", "FITNESS_CERTIFICATE"}) {
            VehicleDocumentRequest req = new VehicleDocumentRequest(
                    type, "REF-1", "https://example.com/doc.pdf", null, LocalDate.now(), null, "Notes"
            );

            assertThatThrownBy(() -> documentService.createDocument(1L, req))
                    .isInstanceOf(InvalidDocumentException.class)
                    .hasMessageContaining(type);
        }

        verify(documentRepository, never()).save(any(VehicleDocument.class));
    }

    @Test
    @DisplayName("Tax Token, Insurance, and Fitness documents require expiryDate on update")
    void updateDocument_ExpiryRequiredTypesWithoutExpiryDate_ThrowsInvalidDocumentException() {
        VehicleDocument existing = new VehicleDocument(
                sampleVehicle, "TAX_TOKEN", "TAX-1", "https://example.com/tax.pdf",
                null, LocalDate.now().minusMonths(1), LocalDate.now().plusMonths(11), "Tax"
        );
        existing.setId(5L);

        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));
        when(documentRepository.findById(5L)).thenReturn(Optional.of(existing));

        VehicleDocumentRequest req = new VehicleDocumentRequest(
                "TAX_TOKEN", "TAX-1", "https://example.com/tax.pdf", null, LocalDate.now(), null, "Tax"
        );

        assertThatThrownBy(() -> documentService.updateDocument(1L, 5L, null, req))
                .isInstanceOf(InvalidDocumentException.class)
                .hasMessageContaining("TAX_TOKEN");

        verify(documentRepository, never()).save(any(VehicleDocument.class));
    }

    @Test
    @DisplayName("Registration document succeeds without expiryDate")
    void createDocument_RegistrationWithoutExpiryDate_Succeeds() {
        when(vehicleRepository.findById(1L)).thenReturn(Optional.of(sampleVehicle));
        when(documentRepository.save(any(VehicleDocument.class))).thenAnswer(inv -> {
            VehicleDocument saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        VehicleDocumentRequest req = new VehicleDocumentRequest(
                "REGISTRATION", "REG-10", "https://example.com/reg.pdf", null, LocalDate.now(), null, "Permanent"
        );

        VehicleDocumentResponse response = documentService.createDocument(1L, req);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getDocumentType()).isEqualTo("REGISTRATION");
        assertThat(response.getExpiryDate()).isNull();
        verify(documentRepository).save(any(VehicleDocument.class));
    }
}
