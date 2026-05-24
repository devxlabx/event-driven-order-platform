package com.ybenhaddou.shipping.infrastructure.config;

import com.ybenhaddou.shipping.domain.service.ShippingDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public ShippingDomainService shippingDomainService() {
        return new ShippingDomainService();
    }
}
