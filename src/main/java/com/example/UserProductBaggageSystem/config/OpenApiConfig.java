package com.example.UserProductBaggageSystem.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI baggageTrackingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("User & Baggage Tracking API")
                        .version("v1")
                        .description("REST API for managing users, baggage check-in, tracking, filtering, and status summaries."));
    }
}