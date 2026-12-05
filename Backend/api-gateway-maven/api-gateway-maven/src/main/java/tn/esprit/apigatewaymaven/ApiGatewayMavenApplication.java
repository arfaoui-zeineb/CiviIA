package tn.esprit.apigatewaymaven;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ApiGatewayMavenApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayMavenApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("citizen-engagement", r -> r.path("/api/citizen-engagement/**")
                        .uri("http://localhost:8083"))
                .route("infrastructure", r -> r.path( "/api/infrastructure/**")
                        .uri("http://localhost:8182"))
                .route("intervention", r -> r.path("/api/intervention/**")
                        .uri("http://localhost:8085"))
                .route("municipal-communication-events", r -> r.path("/api/municipal-communication-events/**")
                        .uri("http://localhost:8081"))
                .route("report", r -> r.path("/api/report/**")
                        .uri("http://localhost:8086"))
                .route("resource-logistics", r -> r.path("/api/resource-logistics/**")
                        .uri("http://localhost:8087"))
                .build();
    }

}
