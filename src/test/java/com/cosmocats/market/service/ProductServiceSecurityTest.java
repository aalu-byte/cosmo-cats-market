package com.cosmocats.market.service;

import com.cosmocats.market.repository.CategoryRepository;
import com.cosmocats.market.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(ProductServiceSecurityTest.Config.class)
class ProductServiceSecurityTest {

    @Configuration
    @EnableMethodSecurity
    static class Config {

        @Bean
        ProductRepository productRepository() {
            return Mockito.mock(ProductRepository.class);
        }

        @Bean
        CategoryRepository categoryRepository() {
            return Mockito.mock(CategoryRepository.class);
        }

        @Bean
        ProductService productService(ProductRepository productRepository,
                                      CategoryRepository categoryRepository) {
            return new ProductService(productRepository, categoryRepository);
        }
    }

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Test
    @WithMockUser(roles = "USER")
    void user_cannotDeleteProduct() {
        assertThatThrownBy(() -> productService.delete(1L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "USER")
    void user_cannotCreateProduct() {
        assertThatThrownBy(() -> productService.create(null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void admin_canDeleteProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);
        productService.delete(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    @WithMockUser(roles = "OBSERVER")
    void observer_canSeeTopThree() {
        when(productRepository.findTopSoldProducts(any(), any())).thenReturn(List.of());
        assertThat(productService.getTopSold(3)).isEmpty();
    }

    @Test
    @WithMockUser(roles = "OBSERVER")
    void observer_cannotSeeTopFive() {
        assertThatThrownBy(() -> productService.getTopSold(5))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @WithMockUser(roles = "COMMITTEE")
    void committee_canSeeTopTen() {
        when(productRepository.findTopSoldProducts(any(), any())).thenReturn(List.of());

        assertThat(productService.getTopSold(10)).isEmpty();
    }
}