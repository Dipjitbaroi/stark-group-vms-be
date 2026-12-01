package com.starkgroup.vms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.starkgroup.vms.dto.MaintenanceRecordRequest;
import com.starkgroup.vms.dto.MaintenanceRecordResponse;
import com.starkgroup.vms.exception.GlobalExceptionHandler;
import com.starkgroup.vms.service.MaintenanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class MaintenanceControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private MaintenanceService maintenanceService;

    @InjectMocks
    private MaintenanceController maintenanceController;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(maintenanceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();
        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("GET /api/vehicles/{vehicleId}/maintenance returns history list")
    void getVehicleMaintenanceHistory_Returns200() throws Exception {
        MaintenanceRecordResponse resp = new MaintenanceRecordResponse(
                1L, 5L, "STK-8421", LocalDate.now().minusDays(5), "Oil Change",
                new BigDecimal("250.00"), "Speedy Lube", "Replaced oil", "COMPLETED",
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(maintenanceService.getRecordsByVehicle(5L)).thenReturn(List.of(resp));

        mockMvc.perform(get("/api/vehicles/5/maintenance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].maintenanceType", is("Oil Change")))
                .andExpect(jsonPath("$[0].workshopVendor", is("Speedy Lube")));
    }

    @Test
    @DisplayName("POST /api/vehicles/{vehicleId}/maintenance creates record and returns 201 Created")
    void createRecord_Returns201() throws Exception {
        MaintenanceRecordRequest req = new MaintenanceRecordRequest(
                LocalDate.now(), "Brake Pad Replacement", new BigDecimal("450.00"),
                "Brembo Care", "Replaced front pads", "COMPLETED"
        );
        MaintenanceRecordResponse resp = new MaintenanceRecordResponse(
                2L, 5L, "STK-8421", LocalDate.now(), "Brake Pad Replacement",
                new BigDecimal("450.00"), "Brembo Care", "Replaced front pads", "COMPLETED",
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(maintenanceService.createRecord(eq(5L), any(MaintenanceRecordRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/vehicles/5/maintenance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(2)))
                .andExpect(jsonPath("$.cost", is(450.00)));
    }

    @Test
    @DisplayName("DELETE /api/maintenance/{id} returns 204 No Content")
    void deleteRecord_Returns204() throws Exception {
        doNothing().when(maintenanceService).deleteRecord(1L);

        mockMvc.perform(delete("/api/maintenance/1"))
                .andExpect(status().isNoContent());
    }
}
