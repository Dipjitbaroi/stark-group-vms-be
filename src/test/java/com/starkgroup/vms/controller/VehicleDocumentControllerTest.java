package com.starkgroup.vms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.starkgroup.vms.dto.DocumentSummaryResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.dto.VehicleDocumentRequest;
import com.starkgroup.vms.dto.VehicleDocumentResponse;
import com.starkgroup.vms.exception.DocumentNotFoundException;
import com.starkgroup.vms.exception.FileSizeExceededException;
import com.starkgroup.vms.exception.GlobalExceptionHandler;
import com.starkgroup.vms.exception.InvalidDocumentException;
import com.starkgroup.vms.service.VehicleDocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class VehicleDocumentControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private VehicleDocumentService documentService;

    @InjectMocks
    private VehicleDocumentController documentController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(documentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("GET /api/vehicles/{vehicleId}/documents returns list of documents")
    void getDocumentsByVehicle_Returns200() throws Exception {
        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                1L, 10L, "STK-8421", "REGISTRATION", "REG-8421", "https://res.cloudinary.com/test.pdf",
                "public-1", LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6),
                "DMV Registration", "VALID", 180L, LocalDateTime.now(), LocalDateTime.now()
        );

        when(documentService.getDocumentsByVehicle(10L)).thenReturn(List.of(doc));

        mockMvc.perform(get("/api/vehicles/10/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentType", is("REGISTRATION")))
                .andExpect(jsonPath("$[0].expiryStatus", is("VALID")));
    }

    @Test
    @DisplayName("GET /api/documents returns all fleet documents")
    void getAllDocuments_Returns200() throws Exception {
        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                1L, 10L, "STK-8421", "REGISTRATION", "REG-8421", "https://res.cloudinary.com/test.pdf",
                "public-1", LocalDate.now().minusMonths(6), LocalDate.now().plusMonths(6),
                "DMV Registration", "VALID", 180L, LocalDateTime.now(), LocalDateTime.now()
        );

        when(documentService.getAllDocuments()).thenReturn(List.of(doc));

        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].documentType", is("REGISTRATION")));
    }

    @Test
    @DisplayName("GET /api/documents?page=0&size=8 returns paginated documents PageResponse")
    void getDocumentsPaginated_Returns200AndPageResponse() throws Exception {
        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                1L, 10L, "STK-8421", "TAX_TOKEN", "TAX-8421", "https://res.cloudinary.com/tax.pdf",
                "public-1", LocalDate.now().minusMonths(2), LocalDate.now().plusDays(15),
                "Annual Tax", "EXPIRING_SOON", 15L, LocalDateTime.now(), LocalDateTime.now()
        );
        PageResponse<VehicleDocumentResponse> pageResp = new PageResponse<>(
                List.of(doc), 0, 8, 12L, 2, true, false
        );

        when(documentService.getDocumentsPaginated(any(), any(), any(), any(), any())).thenReturn(pageResp);

        mockMvc.perform(get("/api/documents")
                        .param("page", "0")
                        .param("size", "8")
                        .param("expiryStatus", "EXPIRING_SOON"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements", is(12)))
                .andExpect(jsonPath("$.totalPages", is(2)));
    }

    @Test
    @DisplayName("GET /api/documents/summary returns dedicated document analytics summary")
    void getDocumentSummary_Returns200() throws Exception {
        DocumentSummaryResponse summary = new DocumentSummaryResponse(20L, 2L, 3L, 10L, 5L);
        when(documentService.getDocumentSummary()).thenReturn(summary);

        mockMvc.perform(get("/api/documents/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDocuments", is(20)))
                .andExpect(jsonPath("$.expiredDocuments", is(2)))
                .andExpect(jsonPath("$.expiringSoonDocuments", is(3)))
                .andExpect(jsonPath("$.validDocuments", is(10)))
                .andExpect(jsonPath("$.permanentDocuments", is(5)));
    }

    @Test
    @DisplayName("POST /api/vehicles/{vehicleId}/documents with multipart upload returns 201 Created with renewDate")
    void uploadDocument_Multipart_Returns201() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "insurance.pdf", "application/pdf", "Dummy PDF content".getBytes());
        LocalDate renew = LocalDate.now().plusMonths(11);

        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                2L, 10L, "STK-8421", "INSURANCE", "POL-999", "https://res.cloudinary.com/insurance.pdf",
                "public-2", LocalDate.now(), LocalDate.now().plusYears(1), renew,
                "Policy note", "VALID", 365L, LocalDateTime.now(), LocalDateTime.now()
        );

        when(documentService.uploadAndCreateDocument(eq(10L), any(), any(VehicleDocumentRequest.class))).thenReturn(doc);

        mockMvc.perform(multipart("/api/vehicles/10/documents")
                        .file(file)
                        .param("documentType", "INSURANCE")
                        .param("documentNumber", "POL-999")
                        .param("issueDate", LocalDate.now().toString())
                        .param("expiryDate", LocalDate.now().plusYears(1).toString())
                        .param("renewDate", renew.toString())
                        .param("notes", "Policy note"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.documentType", is("INSURANCE")))
                .andExpect(jsonPath("$.renewDate", is(renew.toString())));
    }

    @Test
    @DisplayName("GET /api/documents/expiring returns list of expiring documents")
    void getExpiringDocuments_Returns200() throws Exception {
        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                3L, 10L, "STK-8421", "TAX_TOKEN", "TAX-123", "https://res.cloudinary.com/tax.pdf",
                "public-3", LocalDate.now().minusMonths(11), LocalDate.now().plusDays(5),
                "Tax", "EXPIRING_SOON", 5L, LocalDateTime.now(), LocalDateTime.now()
        );

        when(documentService.getExpiringDocuments(30)).thenReturn(List.of(doc));

        mockMvc.perform(get("/api/documents/expiring?withinDays=30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].expiryStatus", is("EXPIRING_SOON")));
    }

    @Test
    @DisplayName("DELETE /api/vehicles/{vehicleId}/documents/{docId}/file clears attached file and returns 200 OK")
    void removeDocumentFile_Returns200() throws Exception {
        VehicleDocumentResponse doc = new VehicleDocumentResponse(
                1L, 10L, "STK-8421", "TAX_TOKEN", "TAX-123", "",
                null, LocalDate.now(), LocalDate.now().plusYears(1),
                "Cleared", "VALID", 365L, LocalDateTime.now(), LocalDateTime.now()
        );
        when(documentService.removeDocumentFile(10L, 1L)).thenReturn(doc);

        mockMvc.perform(delete("/api/vehicles/10/documents/1/file"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.fileUrl", is("")));
    }

    @Test
    @DisplayName("DELETE /api/vehicles/{vehicleId}/documents/{docId} returns 204 No Content")
    void deleteDocument_Returns204() throws Exception {
        doNothing().when(documentService).deleteDocument(10L, 1L);

        mockMvc.perform(delete("/api/vehicles/10/documents/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/vehicles/{vehicleId}/documents returns 400 when expiryDate is missing for TAX_TOKEN")
    void createDocument_MissingExpiryDate_Returns400() throws Exception {
        when(documentService.createDocument(eq(10L), any(VehicleDocumentRequest.class)))
                .thenThrow(new InvalidDocumentException("Expiry date is required for TAX_TOKEN documents."));

        VehicleDocumentRequest req = new VehicleDocumentRequest(
                "TAX_TOKEN", "TAX-1", "https://example.com/tax.pdf", null, LocalDate.now(), null, null
        );

        mockMvc.perform(post("/api/vehicles/10/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("Expiry date is required for TAX_TOKEN documents.")));
    }

    @Test
    @DisplayName("POST /api/vehicles/{vehicleId}/documents returns 413 when file exceeds 10MB")
    void uploadDocument_OversizedFile_Returns413() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "big.pdf", "application/pdf", "data".getBytes());

        when(documentService.uploadAndCreateDocument(eq(10L), any(), any(VehicleDocumentRequest.class)))
                .thenThrow(new FileSizeExceededException("File size exceeds the maximum allowed limit of 10MB."));

        mockMvc.perform(multipart("/api/vehicles/10/documents")
                        .file(file)
                        .param("documentType", "REGISTRATION"))
                .andExpect(status().isPayloadTooLarge())
                .andExpect(jsonPath("$.status", is(413)))
                .andExpect(jsonPath("$.message", is("File size exceeds the maximum allowed limit of 10MB.")));
    }
}
