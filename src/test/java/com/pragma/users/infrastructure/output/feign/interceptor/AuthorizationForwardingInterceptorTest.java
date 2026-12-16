package com.pragma.users.infrastructure.output.feign.interceptor;

import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AuthorizationForwardingInterceptorTest {

    private static final String AUTHORIZATION_VALUE = "Bearer some.jwt.token";

    private final AuthorizationForwardingInterceptor interceptor = new AuthorizationForwardingInterceptor();

    @AfterEach
    void clearRequestContext() {

        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldForwardAuthorizationHeaderOfTheIncomingRequest() {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, AUTHORIZATION_VALUE);
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate requestTemplate = new RequestTemplate();

        interceptor.apply(requestTemplate);

        assertEquals(List.of(AUTHORIZATION_VALUE),
                List.copyOf(requestTemplate.headers().get(HttpHeaders.AUTHORIZATION)));
    }

    @Test
    void shouldNotAddHeaderWhenIncomingRequestHasNoAuthorization() {

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
        RequestTemplate requestTemplate = new RequestTemplate();

        interceptor.apply(requestTemplate);

        assertFalse(requestTemplate.headers().containsKey(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void shouldNotAddHeaderWhenThereIsNoIncomingRequest() {

        RequestTemplate requestTemplate = new RequestTemplate();

        interceptor.apply(requestTemplate);

        assertFalse(requestTemplate.headers().containsKey(HttpHeaders.AUTHORIZATION));
    }
}