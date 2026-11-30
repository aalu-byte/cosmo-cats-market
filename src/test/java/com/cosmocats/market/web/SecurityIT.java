package com.cosmocats.market.web;

import com.cosmocats.market.config.SecurityConfiguration;
import com.cosmocats.market.mapper.ProductMapper;
import com.cosmocats.market.security.ProblemDetailsAccessDeniedHandler;
import com.cosmocats.market.security.ProblemDetailsAuthenticationEntryPoint;
import com.cosmocats.market.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import({ProductMapper.class, SecurityConfiguration.class,
        ProblemDetailsAuthenticationEntryPoint.class, ProblemDetailsAccessDeniedHandler.class})
class SecurityIT {

    private static final String PRODUCTS = "/api/products";
    private static final String REPORT = "/api/products/top-sold";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    // ---------- JWT (OAuth 2.0 Bearer Token) ----------

    @Test
    void products_withoutToken_returns401() throws Exception {
        mockMvc.perform(get(PRODUCTS))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"))
                .andExpect(jsonPath("$.instance").value(PRODUCTS));
    }

    @Test
    void products_withBrokenToken_returns401() throws Exception {
        mockMvc.perform(get(PRODUCTS).header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void products_withValidJwt_returns200() throws Exception {
        when(productService.getAll(0, 10)).thenReturn(List.of());
        when(productService.count()).thenReturn(0L);

        mockMvc.perform(get(PRODUCTS).with(jwt()))
                .andExpect(status().isOk());
    }

    // ---------- API Key для звіту ----------

    @Test
    void report_withoutApiKey_returns401() throws Exception {
        mockMvc.perform(get(REPORT))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Missing API key"));
    }

    @Test
    void report_withUnknownApiKey_returns401() throws Exception {
        mockMvc.perform(get(REPORT).header("X-API-Key", "hacker-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid API key"));
    }

    @Test
    void report_withRevokedApiKey_returns401() throws Exception {
        mockMvc.perform(get(REPORT).header("X-API-Key", "moon-base-key-9c4d0e"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("API key revoked"));
    }

    @Test
    void report_withCommitteeKey_returns200() throws Exception {
        when(productService.getTopSold(5)).thenReturn(List.of());

        mockMvc.perform(get(REPORT).header("X-API-Key", "committee-key-7f3a9c"))
                .andExpect(status().isOk());
    }

    @Test
    void report_withObserverKey_returns200() throws Exception {
        when(productService.getTopSold(5)).thenReturn(List.of());

        mockMvc.perform(get(REPORT).header("X-API-Key", "mars-observer-key-2b8e1d"))
                .andExpect(status().isOk());
    }

    @Test
    void report_withJwtButWithoutApiKey_returns401() throws Exception {
        // для звіту потрібен саме ключ станції
        mockMvc.perform(get(REPORT).with(jwt()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Missing API key"));
    }
}