
package com.civia.infrastructureservice;

import com.civia.infrastructureservice.exception.ErrorResponse;
import com.civia.infrastructureservice.exception.GlobalExceptionHandler;
import com.civia.infrastructureservice.model.Equipment;
import com.civia.infrastructureservice.repository.EquipmentRepository;
import com.civia.infrastructureservice.repository.MaintenanceRecordRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.IndexInfo;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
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

    @Autowired
    private MongoTemplate mongoTemplate;
    @MockitoBean
    private RestTemplate restTemplate;

    @BeforeEach
    void cleanDatabase() {
        String database = mongoTemplate.getDb().getName();
        if (!"infrastructure_test_db".equals(database)) {
            throw new IllegalStateException(
                    "Les tests ne doivent jamais supprimer de données dans la base " + database
                            + " ; base attendue : infrastructure_test_db");
        }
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
    void equipmentReferenceUniqueIndexShouldBeCreated() throws Exception {
        createEquipment("REF-INDEX-CHECK");

        IndexInfo referenceIndex = mongoTemplate.indexOps(Equipment.class).getIndexInfo().stream()
                .filter(index -> index.isIndexForFields(List.of("reference")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Index sur reference absent"));

        assertTrue(referenceIndex.isUnique(), "L'index sur reference doit être unique");
    }

    @Test
    void duplicatedReferenceOnCreateShouldReturnConflict() throws Exception {
        createEquipment("REF-DUPLICATE-POST");

        mockMvc.perform(post("/api/equipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson("REF-DUPLICATE-POST", "STREET_LIGHT", "Zone A",
                                36.8, 10.2, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("Référence déjà utilisée")))
                .andExpect(jsonPath("$.timestamp").exists());

        mockMvc.perform(get("/api/equipments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
    }

    @Test
    void duplicatedReferenceOnUpdateShouldReturnConflict() throws Exception {
        String firstId = createEquipment("REF-DUPLICATE-PUT-A");
        createEquipment("REF-DUPLICATE-PUT-B");

        mockMvc.perform(put("/api/equipments/{id}", firstId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson("REF-DUPLICATE-PUT-B", "STREET_LIGHT", "Zone A",
                                36.8, 10.2, null)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("Référence déjà utilisée")));

        mockMvc.perform(get("/api/equipments/{id}", firstId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reference").value("REF-DUPLICATE-PUT-A"));
    }

    @Test
    void duplicateKeyExceptionShouldProduceStructuredConflict() {
        ResponseEntity<ErrorResponse> response = new GlobalExceptionHandler()
                .duplicateKey(new DuplicateKeyException("E11000 duplicate key error"));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().status());
        assertEquals("Conflict", response.getBody().error());
        assertEquals("Référence déjà utilisée", response.getBody().message());
        assertNotNull(response.getBody().timestamp());
    }

    @Test
    void maintenanceRecordCrudShouldWork() throws Exception {
        String equipmentId = createEquipment("REF-CRUD-MAINTENANCE");

        when(restTemplate.getForObject(
                "http://intervention-service/api/interventions/{id}",
                Object.class,
                "1"
        )).thenReturn(new Object());

        when(restTemplate.getForObject(
                "http://intervention-service/api/interventions/{id}",
                Object.class,
                "2"
        )).thenReturn(new Object());

        String response = mockMvc.perform(post("/api/equipments/{id}/maintenance-records", equipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-10", "Réparation lampadaire", 120.5, "1")))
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
                .andExpect(jsonPath("$.interventionId").value("1"));

        mockMvc.perform(put("/api/maintenance-records/{id}", maintenanceId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-12", "Réparation et contrôle", 145.0, "2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Réparation et contrôle"))
                .andExpect(jsonPath("$.interventionId").value("2"));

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

    @Test
    void maintenanceRequestValidationShouldReturnStructuredBadRequest() throws Exception {
        String equipmentId = createEquipment("REF-MAINT-VALIDATION");

        mockMvc.perform(post("/api/equipments/{id}/maintenance-records", equipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "date": null,
                                  "description": "Réparation",
                                  "cost": 10.0,
                                  "interventionId": "INT-1"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("date")))
                .andExpect(jsonPath("$.timestamp").exists());

        mockMvc.perform(post("/api/equipments/{id}/maintenance-records", equipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-10", "", 10.0, "INT-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("description")));

        mockMvc.perform(post("/api/equipments/{id}/maintenance-records", equipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-10", "Réparation", -1.0, "INT-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("cost")));
    }

    @Test
    void maintenanceWithUnknownEquipmentShouldReturnNotFound() throws Exception {
        mockMvc.perform(post("/api/equipments/{id}/maintenance-records", "missing-equipment")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(maintenanceJson("2026-03-10", "Réparation", 10.0, "INT-1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("Équipement introuvable")));

        mockMvc.perform(get("/api/equipments/{id}/maintenance-records", "missing-equipment"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("Équipement introuvable")));
    }

    @Test
    void equipmentZoneAndTypeFiltersShouldWork() throws Exception {
        String zoneId = createEquipment("REF-FILTER-ZONE", "STREET_LIGHT", "Zone A", 36.8, 10.2, null);
        String typeId = createEquipment("REF-FILTER-TYPE", "BENCH", "Zone B", 36.8, 10.2, null);

        mockMvc.perform(get("/api/equipments").param("zone", "Zone A"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(zoneId))
                .andExpect(jsonPath("$.content[0].reference").value("REF-FILTER-ZONE"));

        mockMvc.perform(get("/api/equipments").param("type", "BENCH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(typeId))
                .andExpect(jsonPath("$.content[0].reference").value("REF-FILTER-TYPE"));
    }

    @Test
    void equipmentGpsProximityFilterShouldWork() throws Exception {
        createEquipment("REF-GPS-IN", "STREET_LIGHT", "Zone A", 36.801, 10.201, null);
        createEquipment("REF-GPS-OUT", "STREET_LIGHT", "Zone A", 36.9, 10.3, null);

        mockMvc.perform(get("/api/equipments")
                        .param("lat", "36.8")
                        .param("lng", "10.2")
                        .param("radiusKm", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].reference").value("REF-GPS-IN"));
    }

    @Test
    void invalidTypeParameterAndMalformedJsonShouldReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/equipments").param("type", "INVALID_TYPE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("type")))
                .andExpect(jsonPath("$.timestamp").exists());

        mockMvc.perform(post("/api/equipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"reference\": \"REF-BROKEN\", "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message", containsString("Corps de requête invalide")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void updateWithNullStatusShouldKeepPreviousStatus() throws Exception {
        String id = createEquipment("REF-STATUS-KEEP", "STREET_LIGHT", "Zone A", 36.8, 10.2, "FAULTY");

        mockMvc.perform(put("/api/equipments/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson("REF-STATUS-KEEP", "STREET_LIGHT", "Zone B",
                                36.81, 10.21, null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").value("Zone B"))
                .andExpect(jsonPath("$.status").value("FAULTY"));

        mockMvc.perform(get("/api/equipments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.zone").value("Zone B"))
                .andExpect(jsonPath("$.status").value("FAULTY"));
    }

    private String createEquipment(String reference) throws Exception {
        return createEquipment(reference, "STREET_LIGHT", "Zone A", 36.8, 10.2, null);
    }

    private String createEquipment(String reference, String type, String zone,
                                   double latitude, double longitude, String status) throws Exception {
        String response = mockMvc.perform(post("/api/equipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equipmentJson(reference, type, zone, latitude, longitude, status)))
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
