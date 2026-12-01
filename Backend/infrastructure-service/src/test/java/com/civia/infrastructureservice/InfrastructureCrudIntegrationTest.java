package com.civia.infrastructureservice;

import com.civia.infrastructureservice.repository.EquipmentRepository;
import com.civia.infrastructureservice.repository.MaintenanceRecordRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InfrastructureCrudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @BeforeEach
    void cleanDatabase() {
        maintenanceRecordRepository.deleteAll();
        equipmentRepository.deleteAll();
    }

    @Test
    void equipmentCrudShouldWork() throws Exception {
        String id = createEquipment("REF-CRUD-EQUIPMENT");

        mockMvc.perform(get("/api/equipments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].reference").value("REF-CRUD-EQUIPMENT"))
                .andExpect(jsonPath("$.content[0].status").value("IN_SERVICE"));

        mockMvc.perform(get("/api/equipments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        mockMvc.perform(put("/api/equipments/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson("REF-CRUD-EQUIPMENT", "BENCH", "Zone B",
                                36.81, 10.19, "FAULTY")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").value("Zone B"))
                .andExpect(jsonPath("$.status").value("FAULTY"));

        mockMvc.perform(delete("/api/equipments/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/equipments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DECOMMISSIONED"));

        mockMvc.perform(get("/api/equipments").param("status", "DECOMMISSIONED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void maintenanceRecordCrudShouldWork() throws Exception {
        String equipmentId = createEquipment("REF-CRUD-MAINTENANCE");

        String response = mockMvc.perform(post("/api/equipments/{id}/maintenance-records", equipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-10", "Réparation lampadaire", 120.5, "INT-1")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/maintenance-records/")))
                .andReturn().getResponse().getContentAsString();

        String maintenanceId = JsonPath.read(response, "$.id");

        mockMvc.perform(get("/api/equipments/{id}/maintenance-records", equipmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].equipmentId").value(equipmentId));

        mockMvc.perform(get("/api/maintenance-records/{id}", maintenanceId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Réparation lampadaire"))
                .andExpect(jsonPath("$.interventionId").value("INT-1"));

        mockMvc.perform(put("/api/maintenance-records/{id}", maintenanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-12", "Réparation et contrôle", 145.0, "INT-2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Réparation et contrôle"))
                .andExpect(jsonPath("$.interventionId").value("INT-2"));

        mockMvc.perform(delete("/api/maintenance-records/{id}", maintenanceId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/maintenance-records/{id}", maintenanceId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());

        mockMvc.perform(get("/api/equipments/{id}/maintenance-records", equipmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void validationAndErrorsShouldReturnStructuredResponses() throws Exception {
        mockMvc.perform(post("/api/equipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson("", "ROAD_SIGN", "Zone C", 95.0, 10.0, null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("reference")))
                .andExpect(jsonPath("$.message", containsString("latitude")))
                .andExpect(jsonPath("$.timestamp").exists());

        mockMvc.perform(get("/api/equipments/{id}", "missing-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("Équipement introuvable")));
    }

    private String createEquipment(String reference) throws Exception {
        String response = mockMvc.perform(post("/api/equipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson(reference, "STREET_LIGHT", "Zone A",
                                36.8, 10.2, null)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();

        return JsonPath.read(response, "$.id");
    }

    private String equipmentJson(String reference, String type, String zone,
                                 double latitude, double longitude, String status) {
        return """
                {
                  "reference": "%s",
                  "type": "%s",
                  "zone": "%s",
                  "latitude": %s,
                  "longitude": %s,
                  "status": %s,
                  "installationDate": "2026-01-10"
                }
                """.formatted(reference, type, zone, latitude, longitude,
                status == null ? "null" : "\"" + status + "\"");
    }

    private String maintenanceJson(String date, String description, double cost, String interventionId) {
        return """
                {
                  "date": "%s",
                  "description": "%s",
                  "cost": %s,
                  "interventionId": "%s"
                }
                """.formatted(date, description, cost, interventionId);
    }
}
