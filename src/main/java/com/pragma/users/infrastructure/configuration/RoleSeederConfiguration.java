package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.model.RoleName;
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

            for (RoleName roleName : RoleName.values()) {
                createRoleIfNotFound(roleRepository, roleName);
            }
        };
    }

    private void createRoleIfNotFound(IRoleRepository roleRepository, RoleName roleName) {

        if (roleRepository.findByName(roleName.name()).isEmpty()){

            RoleEntity roleEntity = new RoleEntity();
            roleEntity.setName(roleName.name());
            roleEntity.setDescription(roleName.getDescription());
            roleRepository.save(roleEntity);
        }
    }
}
