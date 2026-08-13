package com.lctx9.techstore.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PrometheusMetricConfig {

    @Bean
    public Counter orderSuccessCounter(MeterRegistry registry) {
        return Counter.builder("techstore_orders_success_total")
                .description("Total number of successful order placements")
                .register(registry);
    }

    @Bean
    public Counter orderCancelledCounter(MeterRegistry registry) {
        return Counter.builder("techstore_orders_cancelled_total")
                .description("Total number of cancelled orders")
                .register(registry);
    }
}
