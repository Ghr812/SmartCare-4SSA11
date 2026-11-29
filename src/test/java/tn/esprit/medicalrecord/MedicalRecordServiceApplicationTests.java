package tn.esprit.medicalrecord;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Eureka desactive pendant les tests pour ne pas avoir besoin du serveur
@SpringBootTest(properties = "eureka.client.enabled=false")
class MedicalRecordServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}
