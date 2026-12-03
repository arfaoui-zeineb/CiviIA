package com.civia.infrastructureservice.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "/infrastructure-service",
                        description = "API Gateway"
                )
        }
)
public class OpenApiConfig {
}