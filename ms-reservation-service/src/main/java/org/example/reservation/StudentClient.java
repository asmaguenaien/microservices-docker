package org.example.reservation;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

/**
 * Client REST déclaratif : aucune URL ici.
 * "ms-student-service" = spring.application.name du MS Student ;
 * Eureka fournit les adresses des instances et Spring Cloud LoadBalancer
 * alterne entre elles (round robin).
 */
@FeignClient(name = "ms-student-service")
public interface StudentClient {

    @GetMapping("/students/{id}")
    Student getStudentById(@PathVariable("id") Long id);

    @GetMapping("/students/instance")
    Map<String, String> getInstance();
}
