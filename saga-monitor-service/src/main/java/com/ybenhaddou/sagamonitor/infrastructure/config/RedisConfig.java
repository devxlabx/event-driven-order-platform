package com.ybenhaddou.sagamonitor.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Configuration Redis du service de monitoring des sagas.
 * <p>
 * Configure le template Redis et l'ObjectMapper avec support des types Java 8 Date/Time.
 * </p>
 *
 * @author Yassim BEN HADDOU
 */
@Configuration
public class RedisConfig {

    /**
     * Template Redis utilisant la sérialisation String (JSON géré manuellement).
     *
     * @param connectionFactory factory de connexion Redis
     * @return template Redis configuré
     */
    @Bean
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    /**
     * ObjectMapper configuré pour la sérialisation Redis avec support des types temporels Java 8.
     *
     * @return ObjectMapper configuré
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
