package com.farm.microservice.service;

import com.farm.microservice.domain.AppUser;
import com.farm.microservice.dto.AuthResponse;
import com.farm.microservice.dto.LoginRequest;
import com.farm.microservice.dto.RegisterRequest;
import com.farm.microservice.exception.BadRequestException;
import com.farm.microservice.repository.AppUserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private static final List<String> DEFAULT_ROLES = List.of("ROLE_USER");

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (appUserRepository.existsByUsername(request.username())) {
            throw new BadRequestException("Username already exists: " + request.username());
        }

        List<String> roles = normalizeRoles(request.roles());

        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(roles);

        AppUser savedUser = appUserRepository.save(user);
        String accessToken = jwtService.generateToken(savedUser.getUsername(), savedUser.getRoles());

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                savedUser.getUsername(),
                savedUser.getRoles()
        );
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        AppUser user = appUserRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        String accessToken = jwtService.generateToken(user.getUsername(), user.getRoles());

        return new AuthResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                user.getUsername(),
                user.getRoles()
        );
    }

    private List<String> normalizeRoles(List<String> roles) {
        List<String> rolesToUse = (roles == null || roles.isEmpty()) ? DEFAULT_ROLES : roles;

        return rolesToUse.stream()
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role.toUpperCase())
                .distinct()
                .toList();
    }
}

