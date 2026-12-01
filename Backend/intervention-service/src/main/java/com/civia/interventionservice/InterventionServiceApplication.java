package com.civia.interventionservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(
		info = @Info(
				title = "CiviIA Intervention Service API",
				version = "1.0.0",
				description = "API de gestion des interventions, tâches, affectations, ressources et preuves."
		)
)
public class InterventionServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InterventionServiceApplication.class, args);
	}

}
