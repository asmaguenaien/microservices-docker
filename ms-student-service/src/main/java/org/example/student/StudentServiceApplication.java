package org.example.student;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }

    // Données de démonstration (base H2 en mémoire, propre à chaque instance)
    @Bean
    ApplicationRunner start(StudentRepository repo) {
        return args -> repo.saveAll(List.of(
                new Student("Rihab", "Idoudi", "rihab@example.com", LocalDate.of(2003, 5, 12)),
                new Student("Ahmed", "Mrabet", "ahmed@example.com", LocalDate.of(2002, 9, 3))
        ));
    }
}
