package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.util.DomainConstants;
import com.pragma.users.infrastructure.output.jpa.entity.RoleEntity;
import com.pragma.users.infrastructure.output.jpa.repository.IRoleRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class RoleSeederConfiguration {

    @Bean
    @Order(1)
    public ApplicationRunner seedRoles(IRoleRepository roleRepository){

        return args -> {
            createRoleIfNotFound(roleRepository, DomainConstants.ADMIN_ROLE_NAME, "Platform administrator");
            createRoleIfNotFound(roleRepository, DomainConstants.OWNER_ROLE_NAME, "Restaurant owner");
            createRoleIfNotFound(roleRepository, "EMPLOYEE", "Restaurant employee");
            createRoleIfNotFound(roleRepository, "CLIENT", "Food court client");
        };
    }

    private void createRoleIfNotFound(IRoleRepository roleRepository, String name, String description) {

        if (roleRepository.findByName(name).isEmpty()){

            RoleEntity roleEntity = new RoleEntity();
            roleEntity.setName(name);
            roleEntity.setDescription(description);
            roleRepository.save(roleEntity);
        }
    }
}
