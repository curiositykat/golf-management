package com.management.golf_management.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Golf Management API",
                version = "v1",
                description = "REST API for managing golf players, courses, scores, matches, and memberships."
        )
)
public class OpenApiConfiguration {

    @Bean
    public GroupedOpenApi golfManagementOpenApi() {
        return GroupedOpenApi.builder()
                .group("golf-management")
                .pathsToMatch("/golf-management/**")
                .build();
    }
}
