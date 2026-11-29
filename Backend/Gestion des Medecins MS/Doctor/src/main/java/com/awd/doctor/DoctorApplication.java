package com.awd.doctor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/** DOCTOR-SERVICE (port 8083) : medecins et disponibilites, enregistre dans Eureka. */
@SpringBootApplication
@EnableDiscoveryClient
public class DoctorApplication {

    public static void main(String[] args) {
        SpringApplication.run(DoctorApplication.class, args);
    }
}
