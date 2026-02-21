package com.example.EduSphere.config;

import com.example.EduSphere.domain.enums.UserRole;
import com.example.EduSphere.domain.model.AppUser;
import com.example.EduSphere.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BootstrapAdminConfig {

    @Bean
    public CommandLineRunner bootstrapAdmin(
        AppUserRepository appUserRepository,
        PasswordEncoder passwordEncoder,
        @Value("${app.bootstrap-admin.email:}") String email,
        @Value("${app.bootstrap-admin.password:}") String password,
        @Value("${app.bootstrap-admin.name:Platform Admin}") String name,
        @Value("${app.bootstrap-admin.phone:+10000000000}") String phone,
        @Value("${app.bootstrap-admin.university-id:UNIV-001}") String universityId
    ) {
        return args -> {
            if (email.isBlank() || password.isBlank() || appUserRepository.findByEmailIgnoreCase(email).isPresent()) {
                return;
            }

            AppUser admin = new AppUser();
            admin.setName(name);
            admin.setEmail(email.toLowerCase());
            admin.setPhone(phone);
            admin.setRole(UserRole.ADMIN);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setUniversityId(universityId);
            appUserRepository.save(admin);
        };
    }
}
