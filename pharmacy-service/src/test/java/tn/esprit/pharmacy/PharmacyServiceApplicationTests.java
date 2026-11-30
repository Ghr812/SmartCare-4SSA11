package tn.esprit.pharmacy;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Tests : Eureka désactivé et base H2 en mémoire, pour qu'ils passent même sans Eureka ni MySQL
@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.datasource.driver-class-name=org.h2.Driver"
})
@AutoConfigureMockMvc
class PharmacyServiceApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
    }

    @Test
    void swaggerEndpointsShouldBeAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/pharmacies")))
                .andExpect(content().string(containsString("/api/medicines")))
                .andExpect(content().string(containsString("/api/medicines/search")));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    @Test
    void pharmacyCrudShouldWork() throws Exception {
        String createBody = """
                {
                  "name": "Pharmacie Centrale",
                  "address": "Avenue Habib Bourguiba, Tunis",
                  "phone": "+216 71 123 456"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/pharmacies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Pharmacie Centrale"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = node.get("id").asText();

        // Doublon -> 409
        mockMvc.perform(post("/api/pharmacies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isConflict());

        // Validation -> 400
        mockMvc.perform(post("/api/pharmacies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"address\":\"\",\"phone\":\"abc\"}"))
                .andExpect(status().isBadRequest());

        // Afficher tout
        mockMvc.perform(get("/api/pharmacies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Afficher par ID
        mockMvc.perform(get("/api/pharmacies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pharmacie Centrale"));

        // Modifier
        String updateBody = """
                {
                  "name": "Pharmacie Centrale Tunis",
                  "address": "12 Rue de Marseille, Tunis",
                  "phone": "+216 71 999 888"
                }
                """;
        mockMvc.perform(put("/api/pharmacies/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Pharmacie Centrale Tunis"));

        // Supprimer
        mockMvc.perform(delete("/api/pharmacies/{id}", id))
                .andExpect(status().isNoContent());

        // Vérifier suppression -> 404
        mockMvc.perform(get("/api/pharmacies/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void medicineCrudShouldWork() throws Exception {
        String createBody = """
                {
                  "name": "Doliprane",
                  "dosage": "1000 mg",
                  "price": 3.500
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/medicines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Doliprane"))
                .andReturn();

        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String id = node.get("id").asText();

        // Validation -> 400
        mockMvc.perform(post("/api/medicines")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"dosage\":\"\",\"price\":0}"))
                .andExpect(status().isBadRequest());

        // Afficher tout
        mockMvc.perform(get("/api/medicines"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Rechercher
        mockMvc.perform(get("/api/medicines/search").param("keyword", "doli"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Doliprane"));

        // Afficher par ID
        mockMvc.perform(get("/api/medicines/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dosage").value("1000 mg"));

        // Modifier
        String updateBody = """
                {
                  "name": "Doliprane",
                  "dosage": "500 mg",
                  "price": 2.800
                }
                """;
        mockMvc.perform(put("/api/medicines/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dosage").value("500 mg"));

        // Supprimer
        mockMvc.perform(delete("/api/medicines/{id}", id))
                .andExpect(status().isNoContent());

        // Vérifier suppression -> 404
        mockMvc.perform(get("/api/medicines/{id}", id))
                .andExpect(status().isNotFound());
    }
}
