package com.example.EduSphere.auth;

import com.example.EduSphere.auth.dto.AuthResponse;
import com.example.EduSphere.auth.dto.LoginRequest;
import com.example.EduSphere.auth.dto.RegisterRequest;
import com.example.EduSphere.common.exception.BadRequestException;
import com.example.EduSphere.common.exception.ResourceNotFoundException;
import com.example.EduSphere.domain.enums.UserRole;
import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.repository.AppUserRepository;
import com.example.EduSphere.service.AuditService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;

    public AuthService(
        AppUserRepository appUserRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtTokenProvider jwtTokenProvider,
        AuditService auditService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditService = auditService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        appUserRepository.findByEmailIgnoreCase(request.email()).ifPresent(existing -> {
            throw new BadRequestException("Email is already registered");
        });
        if (request.role() != null && request.role() != UserRole.STUDENT) {
            throw new BadRequestException("Self-registration only supports STUDENT role");
        }

        AppUser user = new AppUser();
        user.setName(request.name());
        user.setEmail(request.email().toLowerCase());
        user.setPhone(request.phone());
        user.setRole(UserRole.STUDENT);
        if (request.universityId() != null && !request.universityId().isBlank()) {
            user.setUniversityId(request.universityId());
        }
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        AppUser saved = appUserRepository.save(user);
        auditService.log(saved.getEmail(), "REGISTER", "auth/register");

        return new AuthResponse(
            jwtTokenProvider.generateToken(saved),
            saved.getId(),
            saved.getName(),
            saved.getRole()
        );
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().toLowerCase();
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(email, request.password())
        );

        AppUser user = appUserRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        auditService.log(email, "LOGIN", "auth/login");

        return new AuthResponse(
            jwtTokenProvider.generateToken(user),
            user.getId(),
            user.getName(),
            user.getRole()
        );
    }
}
