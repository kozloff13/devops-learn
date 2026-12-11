package com.practice.devopslearn.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI primarchsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Devops Learn API")
                        .description("API для управления примархами Warhammer 40 000")
                        .version("v1"));
    }
}
