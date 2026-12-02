
package com.civia.interventionservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
		properties = {
				"spring.datasource.url=jdbc:h2:mem:interventiontest;DB_CLOSE_DELAY=-1;MODE=MySQL",
				"spring.datasource.username=sa",
				"spring.datasource.password=",
				"spring.datasource.driver-class-name=org.h2.Driver",
				"spring.jpa.hibernate.ddl-auto=create-drop"
		}
)
@AutoConfigureMockMvc
class InterventionServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private RestTemplate restTemplate;

	@BeforeEach
	void setUp() {
		doReturn(new Object()).when(restTemplate)
				.getForObject(
						anyString(),
						eq(Object.class),
						any(Object[].class)
				);
	}

	@Test
	void contextLoads() {
	}

	@Test
	void servesOpenApiDocumentation() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andExpect(jsonPath("$.info.title").value("CiviIA Intervention Service API"))
				.andExpect(jsonPath("$.paths['/api/interventions']").exists());

		mockMvc.perform(get("/swagger-ui.html"))
				.andExpect(status().is3xxRedirection());

		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());
	}

	@Test
	void createsInterventionAndRejectsInvalidInput() throws Exception {
		mockMvc.perform(post("/api/interventions")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                  {
                    "incidentId": 10,
                    "departmentId": 20,
                    "title": "Repair streetlight",
                    "description": "Replace the damaged lamp",
                    "plannedAt": "2026-12-10T09:00:00"
                  }
                  """))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/interventions")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                  {
                    "incidentId": -1,
                    "departmentId": 20,
                    "title": "",
                    "plannedAt": "2026-12-10T09:00:00"
                  }
                  """))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/interventions/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsDuplicateAssignmentsAndCancellingCompletedInterventions() throws Exception {
		String intervention = mockMvc.perform(post("/api/interventions")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                  {
                    "incidentId": 11,
                    "departmentId": 20,
                    "title": "Inspect road",
                    "plannedAt": "2026-12-10T09:00:00"
                  }
                  """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String interventionId = extractId(intervention);

		String assignment = """
            {
              "employeeId": 42,
              "role": "Technician"
            }
            """;

		String assignmentResponse = mockMvc.perform(post("/api/interventions/" + interventionId + "/assignments")
						.contentType(MediaType.APPLICATION_JSON).content(assignment))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		mockMvc.perform(post("/api/interventions/" + interventionId + "/assignments")
						.contentType(MediaType.APPLICATION_JSON).content(assignment))
				.andExpect(status().isConflict());

		String assignmentId = extractId(assignmentResponse);

		mockMvc.perform(put("/api/intervention-assignments/" + assignmentId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "employeeId": 42,
                          "role": "Supervisor"
                        }
                        """))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/intervention-assignments/" + assignmentId))
				.andExpect(status().isNoContent());

		String completed = mockMvc.perform(post("/api/interventions")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                  {
                    "incidentId": 12,
                    "departmentId": 20,
                    "title": "Completed job",
                    "plannedAt": "2026-12-10T09:00:00",
                    "status": "COMPLETED"
                  }
                  """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String completedId = extractId(completed);

		mockMvc.perform(delete("/api/interventions/" + completedId))
				.andExpect(status().isConflict());
	}

	@Test
	void managesTasksEvidenceAndResources() throws Exception {
		String intervention = mockMvc.perform(post("/api/interventions")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                  {
                    "incidentId": 13,
                    "departmentId": 20,
                    "title": "Restore water service",
                    "plannedAt": "2026-12-10T09:00:00"
                  }
                  """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String interventionId = extractId(intervention);

		String task = mockMvc.perform(post("/api/interventions/" + interventionId + "/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "description": "Inspect the valve",
                          "dueDate": "2026-12-10T10:00:00"
                        }
                        """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String taskId = extractId(task);

		mockMvc.perform(get("/api/interventions/" + interventionId + "/tasks"))
				.andExpect(status().isOk());

		mockMvc.perform(put("/api/intervention-tasks/" + taskId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "description": "Replace the valve",
                          "status": "IN_PROGRESS",
                          "dueDate": "2026-12-10T11:00:00"
                        }
                        """))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/intervention-tasks/" + taskId))
				.andExpect(status().isNoContent());

		String evidence = mockMvc.perform(post("/api/interventions/" + interventionId + "/evidence")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "imageUrl": "https://example.test/valve.jpg",
                          "description": "Before repair"
                        }
                        """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String evidenceId = extractId(evidence);

		mockMvc.perform(get("/api/interventions/" + interventionId + "/evidence"))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/intervention-evidence/" + evidenceId))
				.andExpect(status().isNoContent());

		String resource = mockMvc.perform(post("/api/interventions/" + interventionId + "/resources")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "resourceId": 80,
                          "quantity": 3
                        }
                        """))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();

		String resourceId = extractId(resource);

		mockMvc.perform(get("/api/interventions/" + interventionId + "/resources"))
				.andExpect(status().isOk());

		mockMvc.perform(put("/api/intervention-resources/" + resourceId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
                        {
                          "resourceId": 80,
                          "quantity": 5
                        }
                        """))
				.andExpect(status().isOk());

		mockMvc.perform(delete("/api/intervention-resources/" + resourceId))
				.andExpect(status().isNoContent());
	}

	private String extractId(String responseBody) {
		return responseBody.replaceFirst("(?s).*?\"id\"\\s*:\\s*(\\d+).*", "$1");
	}
}
