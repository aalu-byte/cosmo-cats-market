package com.cosmocats.market.web;

import com.cosmocats.market.config.NoAuthSecurityConfiguration;
import com.cosmocats.market.mapper.ProductMapper;
import com.cosmocats.market.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@ActiveProfiles("no-auth")
@Import({ProductMapper.class, NoAuthSecurityConfiguration.class})
class NoAuthProfileIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void products_withoutToken_returns200InNoAuthProfile() throws Exception {
        when(productService.getAll(0, 10)).thenReturn(List.of());
        when(productService.count()).thenReturn(0L);

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }
}