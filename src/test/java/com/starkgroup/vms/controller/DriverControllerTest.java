package com.starkgroup.vms.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.starkgroup.vms.dto.DriverRequest;
import com.starkgroup.vms.dto.DriverResponse;
import com.starkgroup.vms.dto.PageResponse;
import com.starkgroup.vms.exception.DriverNotFoundException;
import com.starkgroup.vms.exception.DuplicateLicenseNumberException;
import com.starkgroup.vms.exception.GlobalExceptionHandler;
import com.starkgroup.vms.service.DriverService;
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
class DriverControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private DriverService driverService;

    @InjectMocks
    private DriverController driverController;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(driverController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setValidator(validator)
                .build();

        objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Test
    @DisplayName("GET /api/drivers returns 200 OK and driver list")
    void getAllDrivers_Returns200AndList() throws Exception {
        DriverResponse resp = new DriverResponse(
                1L, "James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(2),
                "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );

        when(driverService.getAllDrivers(any(), any())).thenReturn(List.of(resp));

        mockMvc.perform(get("/api/drivers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("James Rhodes")))
                .andExpect(jsonPath("$[0].licenseNumber", is("DL-STK-9011")));
    }

    @Test
    @DisplayName("GET /api/drivers?page=0&size=8 returns paginated PageResponse")
    void getDriversPaginated_Returns200AndPageResponse() throws Exception {
        DriverResponse resp = new DriverResponse(
                1L, "James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(2),
                "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );
        PageResponse<DriverResponse> pageResp = new PageResponse<>(
                List.of(resp), 0, 8, 1L, 1, true, true
        );

        when(driverService.getDriversPaginated(any(), any(), any())).thenReturn(pageResp);

        mockMvc.perform(get("/api/drivers")
                        .param("page", "0")
                        .param("size", "8")
                        .param("sortBy", "name")
                        .param("sortDir", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name", is("James Rhodes")))
                .andExpect(jsonPath("$.totalElements", is(1)))
                .andExpect(jsonPath("$.totalPages", is(1)));
    }

    @Test
    @DisplayName("GET /api/drivers/available returns available drivers")
    void getAvailableDrivers_Returns200() throws Exception {
        DriverResponse resp = new DriverResponse(
                2L, "Harold Hogan", "DL-STK-4420", LocalDate.now().plusYears(1),
                "+1-555-0144", "happy@starkgroup.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );

        when(driverService.getAvailableDrivers()).thenReturn(List.of(resp));

        mockMvc.perform(get("/api/drivers/available"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Harold Hogan")));
    }

    @Test
    @DisplayName("GET /api/drivers/available?search=... queries filtered available drivers")
    void getAvailableDriversWithSearch_Returns200() throws Exception {
        DriverResponse resp = new DriverResponse(
                2L, "Harold Hogan", "DL-STK-4420", LocalDate.now().plusYears(1),
                "+1-555-0144", "happy@starkgroup.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );

        when(driverService.getAvailableDrivers("hogan")).thenReturn(List.of(resp));

        mockMvc.perform(get("/api/drivers/available").param("search", "hogan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Harold Hogan")));
    }

    @Test
    @DisplayName("POST /api/drivers creates driver and returns 201 Created")
    void createDriver_Returns201() throws Exception {
        DriverRequest req = new DriverRequest("Sam Wilson", "DL-STK-8821", LocalDate.now().plusYears(3), "+1-555-0188", "sam@stark.com", "ACTIVE");
        DriverResponse resp = new DriverResponse(
                3L, "Sam Wilson", "DL-STK-8821", LocalDate.now().plusYears(3),
                "+1-555-0188", "sam@stark.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );

        when(driverService.createDriver(any(DriverRequest.class))).thenReturn(resp);

        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.licenseNumber", is("DL-STK-8821")));
    }

    @Test
    @DisplayName("POST /api/drivers with duplicate license returns 409 Conflict")
    void createDriver_DuplicateLicense_Returns409() throws Exception {
        DriverRequest req = new DriverRequest("Sam Wilson", "DL-STK-8821", LocalDate.now().plusYears(3), "+1-555-0188", "sam@stark.com", "ACTIVE");

        when(driverService.createDriver(any(DriverRequest.class)))
                .thenThrow(new DuplicateLicenseNumberException("Driver with license number 'DL-STK-8821' already exists."));

        mockMvc.perform(post("/api/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    @Test
    @DisplayName("DELETE /api/drivers/{id}/file removes driver file and returns 200 OK")
    void removeDriverFile_Returns200() throws Exception {
        DriverResponse resp = new DriverResponse(
                1L, "James Rhodes", "DL-STK-9011", LocalDate.now().plusYears(2),
                "+1-555-0191", "j.rhodes@starkgroup.com", "ACTIVE",
                null, null, LocalDateTime.now(), LocalDateTime.now()
        );
        when(driverService.removeDriverFile(1L)).thenReturn(resp);

        mockMvc.perform(delete("/api/drivers/1/file"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));
    }

    @Test
    @DisplayName("DELETE /api/drivers/{id} returns 204 No Content")
    void deleteDriver_Returns204() throws Exception {
        doNothing().when(driverService).deleteDriver(1L);

        mockMvc.perform(delete("/api/drivers/1"))
                .andExpect(status().isNoContent());
    }
}
