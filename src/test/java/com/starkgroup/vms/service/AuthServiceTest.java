package com.starkgroup.vms.service;

import com.starkgroup.vms.config.DataInitializer;
import com.starkgroup.vms.domain.User;
import com.starkgroup.vms.dto.AuthResponse;
import com.starkgroup.vms.dto.LoginRequest;
import com.starkgroup.vms.exception.InvalidCredentialsException;
import com.starkgroup.vms.repository.DriverRepository;
import com.starkgroup.vms.repository.MaintenanceRecordRepository;
import com.starkgroup.vms.repository.UserRepository;
import com.starkgroup.vms.repository.VehicleDocumentRepository;
import com.starkgroup.vms.repository.VehicleRepository;
import com.starkgroup.vms.security.JwtService;
import com.starkgroup.vms.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private VehicleDocumentRepository documentRepository;

    @Mock
    private MaintenanceRecordRepository maintenanceRepository;

    private PasswordEncoder passwordEncoder;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService);
    }

    @Test
    @DisplayName("Login authenticates against DB user and BCrypt hash")
    void login_ValidCredentials_ReturnsAuthResponse() {
        String rawPass = "Stark@Admin2026";
        String hashed = passwordEncoder.encode(rawPass);
        User dbUser = new User("admin@starkgroup.com", hashed, "Stark Admin", "FLEET_ADMIN");

        when(userRepository.findByUsernameIgnoreCase("admin@starkgroup.com"))
                .thenReturn(Optional.of(dbUser));
        when(jwtService.generateToken("admin@starkgroup.com", "FLEET_ADMIN", "Stark Admin"))
                .thenReturn("jwt-token-123");

        AuthResponse response = authService.login(new LoginRequest("  admin@starkgroup.com  ", rawPass));

        assertThat(response.getToken()).isEqualTo("jwt-token-123");
        assertThat(response.getEmailOrUsername()).isEqualTo("admin@starkgroup.com");
        assertThat(response.getFullName()).isEqualTo("Stark Admin");
        assertThat(response.getRole()).isEqualTo("FLEET_ADMIN");
    }

    @Test
    @DisplayName("Login fails with InvalidCredentialsException when password does not match BCrypt hash")
    void login_WrongPassword_ThrowsInvalidCredentials() {
        String hashed = passwordEncoder.encode("CorrectPass123!");
        User dbUser = new User("admin@starkgroup.com", hashed, "Stark Admin", "FLEET_ADMIN");

        when(userRepository.findByUsernameIgnoreCase("admin@starkgroup.com"))
                .thenReturn(Optional.of(dbUser));

        assertThatThrownBy(() -> authService.login(new LoginRequest("admin@starkgroup.com", "WrongPass!")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("Login fails when user is inactive in database")
    void login_InactiveUser_ThrowsInvalidCredentials() {
        String hashed = passwordEncoder.encode("Pass123!");
        User dbUser = new User("disabled@starkgroup.com", hashed, "Disabled User", "FLEET_ADMIN");
        dbUser.setActive(false);

        when(userRepository.findByUsernameIgnoreCase("disabled@starkgroup.com"))
                .thenReturn(Optional.of(dbUser));

        assertThatThrownBy(() -> authService.login(new LoginRequest("disabled@starkgroup.com", "Pass123!")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("DataInitializer stores initial admin user in DB with BCrypt password even when demo seed is disabled")
    void dataInitializer_SeedsAdminUserWithBCryptHash() {
        when(userRepository.existsByUsernameIgnoreCase("admin@starkgroup.com")).thenReturn(false);

        DataInitializer initializer = new DataInitializer(
                vehicleRepository,
                driverRepository,
                documentRepository,
                maintenanceRepository,
                userRepository,
                passwordEncoder,
                false,
                "admin@starkgroup.com",
                "MySecret#123",
                "Stark Admin",
                "FLEET_ADMIN"
        );

        initializer.run();

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("admin@starkgroup.com");
        assertThat(saved.getFullName()).isEqualTo("Stark Admin");
        assertThat(saved.getRole()).isEqualTo("FLEET_ADMIN");
        assertThat(saved.getPasswordHash()).isNotEqualTo("MySecret#123");
        assertThat(saved.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("MySecret#123", saved.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("DataInitializer skips creating admin user if already present in DB")
    void dataInitializer_ExistingUser_DoesNotOverwrite() {
        when(userRepository.existsByUsernameIgnoreCase("admin@starkgroup.com")).thenReturn(true);

        DataInitializer initializer = new DataInitializer(
                vehicleRepository,
                driverRepository,
                documentRepository,
                maintenanceRepository,
                userRepository,
                passwordEncoder,
                false,
                "admin@starkgroup.com",
                "MySecret#123",
                "Stark Admin",
                "FLEET_ADMIN"
        );

        initializer.run();

        verify(userRepository, never()).save(any(User.class));
    }
}
