package com.starkgroup.vms.service.impl;

import com.starkgroup.vms.domain.User;
import com.starkgroup.vms.dto.AuthResponse;
import com.starkgroup.vms.dto.LoginRequest;
import com.starkgroup.vms.exception.InvalidCredentialsException;
import com.starkgroup.vms.repository.UserRepository;
import com.starkgroup.vms.security.JwtService;
import com.starkgroup.vms.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        String inputUser = request.getEmailOrUsername() != null ? request.getEmailOrUsername().trim() : "";
        String inputPass = request.getPassword() != null ? request.getPassword() : "";

        User user = userRepository.findByUsernameIgnoreCase(inputUser)
                .filter(User::isActive)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid username/email or password."));

        if (!passwordEncoder.matches(inputPass, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username/email or password.");
        }

        String jwtToken = jwtService.generateToken(user.getUsername(), user.getRole(), user.getFullName());
        return new AuthResponse(
                jwtToken,
                user.getUsername(),
                user.getFullName(),
                user.getRole(),
                "Authentication successful. Welcome to Stark Group VMS."
        );
    }
}
