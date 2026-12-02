package com.pragma.users.infrastructure.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI usersOpenApi(){

        return new OpenAPI().info(new Info()
                .title("Users Microservice API")
                .version("1.0.0")
                .description("REST API for managing Food Court users, roles and authentication"));
    }
}
