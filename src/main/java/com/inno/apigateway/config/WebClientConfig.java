package com.inno.apigateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    WebClient authServiceClient(
            @Value("${services.auth.url}") String url) {
        return WebClient.builder()
                .baseUrl(url)
                .build();
    }

    @Bean
    WebClient userServiceClient(
            @Value("${services.user.url}") String url) {
        return WebClient.builder()
                .baseUrl(url)
                .build();
    }
}