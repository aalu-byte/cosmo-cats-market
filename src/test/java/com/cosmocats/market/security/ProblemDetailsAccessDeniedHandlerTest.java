package com.cosmocats.market.security;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemDetailsAccessDeniedHandlerTest {

    @Test
    void handle_writesForbiddenProblem() throws Exception {
        ProblemDetailsAccessDeniedHandler handler = new ProblemDetailsAccessDeniedHandler();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/products");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("no access"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).startsWith("application/problem+json");
        assertThat(response.getContentAsString()).contains("\"title\":\"Forbidden\"");
        assertThat(response.getContentAsString()).contains("/api/products");
    }
}