package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.util.DomainConstants;
import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.output.jpa.entity.UserEntity;
import com.pragma.users.infrastructure.output.jpa.repository.IRoleRepository;
import com.pragma.users.infrastructure.output.jpa.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class AdminSeederConfiguration {

    private static final String ADMIN_FIRST_NAME = "Admin";
    private static final String ADMIN_LAST_NAME = "Plazoleta";
    private static final String ADMIN_DOCUMENT_NUMBER = "1000000000";
    private static final String ADMIN_PHONE = "+573000000000";
    private static final LocalDate ADMIN_BIRTH_DATE = LocalDate.of(1990, 1, 1);

    @Bean
    @Order(2)
    public ApplicationRunner seedAdmin(IUserRepository userRepository,
                                       IRoleRepository roleRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${admin.email}") String adminEmail,
                                       @Value("${admin.password}") String adminPassword) {

        return args -> {

            if (userRepository.existsByEmail(adminEmail)) {
                return;
            }

            RoleEntity adminRole = roleRepository.findByName(DomainConstants.ADMIN_ROLE_NAME)
                    .orElseThrow(() -> new IllegalStateException("Role ADMIN must exist before creating the admin user"));

            UserEntity admin = new UserEntity();
            admin.setFirstName(ADMIN_FIRST_NAME);
            admin.setLastName(ADMIN_LAST_NAME);
            admin.setDocumentNumber(ADMIN_DOCUMENT_NUMBER);
            admin.setPhone(ADMIN_PHONE);
            admin.setBirthDate(ADMIN_BIRTH_DATE);
            admin.setEmail(adminEmail);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(adminRole);

            userRepository.save(admin);
        };
    }
}