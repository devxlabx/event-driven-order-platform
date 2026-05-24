package com.ybenhaddou.payment.infrastructure.config;

import com.ybenhaddou.payment.domain.service.PaymentDomainService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public PaymentDomainService paymentDomainService(
            @Value("${payment.failure-rate:0.1}") double failureRate) {
        return new PaymentDomainService(failureRate);
    }
}
