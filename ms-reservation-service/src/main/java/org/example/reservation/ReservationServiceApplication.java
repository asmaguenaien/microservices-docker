package org.example.reservation;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
@EnableFeignClients
public class ReservationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservationServiceApplication.class, args);
    }

    @Bean
    ApplicationRunner start(ReservationRepository repo) {
        return args -> repo.saveAll(List.of(
                new Reservation(1L, "2026-2027", LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 10), true),
                new Reservation(2L, "2026-2027", LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 15), false)
        ));
    }
}
