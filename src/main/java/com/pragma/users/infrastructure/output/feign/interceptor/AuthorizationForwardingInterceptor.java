package com.pragma.users.infrastructure.output.feign.interceptor;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class AuthorizationForwardingInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate requestTemplate) {

        findIncomingAuthorization()
                .ifPresent(authorization -> requestTemplate.header(HttpHeaders.AUTHORIZATION, authorization));
    }

    private Optional<String> findIncomingAuthorization() {

        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {

            return Optional.ofNullable(attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION));
        }

        return Optional.empty();
    }
}