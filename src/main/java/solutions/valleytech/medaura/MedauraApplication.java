package solutions.valleytech.medaura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Medaura Backend Application - Phase 0
 * 
 * Healthcare marketplace platform connecting GPs and Patients
 * 
 * @author Valley Tech Solutions
 * @version 0.1.0
 */
@SpringBootApplication
@EnableScheduling
public class MedauraApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedauraApplication.class, args);
    }
}
