package com.lctx9.techstore.config;

import com.lctx9.techstore.repository.product.ProductDocumentRepository;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;

@Configuration
public class MockConfig {

    @Bean
    @Primary
    public ProductDocumentRepository productDocumentRepository() {
        return Mockito.mock(ProductDocumentRepository.class);
    }

    @Bean
    @Primary
    public RedisConnectionFactory redisConnectionFactory() {
        return Mockito.mock(RedisConnectionFactory.class);
    }

    @Bean
    @Primary
    public RedisTemplate<Object, Object> redisTemplate() {
        return Mockito.mock(RedisTemplate.class);
    }
}
