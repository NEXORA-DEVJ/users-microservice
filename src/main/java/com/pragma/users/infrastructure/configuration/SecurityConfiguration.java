package com.pragma.users.infrastructure.configuration;

import com.pragma.users.domain.model.RoleName;
import com.pragma.users.infrastructure.input.rest.ApiPaths;
import com.pragma.users.infrastructure.security.JwtAuthenticationFilter;
import com.pragma.users.infrastructure.security.JwtTokenParser;
import com.pragma.users.infrastructure.security.RestAccessDeniedHandler;
import com.pragma.users.infrastructure.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private static final String ERROR_PATH = "/error";
    private static final String[] DOCUMENTATION_PATHS = {"/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"};

    private final JwtTokenParser jwtTokenParser;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    // CSRF is disabled on purpose: the token travels in the Authorization header, not in cookies.
    @SuppressWarnings("java:S4502")
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, ApiPaths.LOGIN).permitAll()
                        .requestMatchers(HttpMethod.POST, ApiPaths.CREATE_CLIENT).permitAll()
                        .requestMatchers(DOCUMENTATION_PATHS).permitAll()
                        .requestMatchers(ERROR_PATH).permitAll()
                        .requestMatchers(HttpMethod.POST, ApiPaths.CREATE_OWNER).hasRole(RoleName.ADMIN.name())
                        .requestMatchers(HttpMethod.POST, ApiPaths.CREATE_EMPLOYEE).hasRole(RoleName.OWNER.name())
                        .anyRequest().authenticated())
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .addFilterBefore(new JwtAuthenticationFilter(jwtTokenParser), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}