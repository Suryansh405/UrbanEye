package com.urbaneye.complaint.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI complaintServiceOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("UrbanEye - Complaint Service")
                        .description("APIs for complaints, feedback, "
                                + "upvotes, complaint history "
                                + "and moderation")
                        .version("1.0.0"));
    }
}