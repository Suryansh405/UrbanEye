package com.urbaneye.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI userServiceOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("UrbanEye - User Service")
                        .description("APIs for authentication, users, "
                                + "employees, regions, departments "
                                + "and subscriptions")
                        .version("1.0.0"));
    }
}