package com.pragma.users.infrastructure.output.security.adapter;

import com.pragma.users.domain.spi.IAuthenticatedUserPort;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserAdapter implements IAuthenticatedUserPort {

    @Override
    public Long getAuthenticatedUserId() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return (Long) Objects.requireNonNull(authentication).getPrincipal();
    }
}