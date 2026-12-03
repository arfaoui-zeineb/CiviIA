package com.civicpulse.communication.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "/municipal-communication-events-service",
                        description = "API Gateway"
                )
        }
)
public class OpenApiConfig {
}