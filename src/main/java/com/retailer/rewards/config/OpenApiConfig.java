package com.retailer.rewards.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI rewardsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Retailer Rewards Program API")
                        .description("REST API for calculating customer reward points based on purchase transactions.")
                        .version("1.0.0"));
    }
}
