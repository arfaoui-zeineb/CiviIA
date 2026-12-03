package com.civia.citizenengagementservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "/citizen-engagement-service",
                        description = "API Gateway"
                )
        }
)
public class OpenApiConfig {
}