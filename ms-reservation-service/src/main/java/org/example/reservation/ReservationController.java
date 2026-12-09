package org.example.reservation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final ReservationRepository reservationRepository;
    private final StudentClient studentClient;

    public ReservationController(ReservationService reservationService,
                                 ReservationRepository reservationRepository,
                                 StudentClient studentClient) {
        this.reservationService = reservationService;
        this.reservationRepository = reservationRepository;
        this.studentClient = studentClient;
    }

    @GetMapping
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }

    @PostMapping
    public Reservation create(@RequestParam Long studentId,
                              @RequestParam String yearUniv,
                              @RequestParam String startDate,
                              @RequestParam String endDate) {
        return reservationService.createReservation(
                studentId, yearUniv, LocalDate.parse(startDate), LocalDate.parse(endDate));
    }

    // Retourne l'instance de ms-student-service qui a répondu (load balancing côté client)
    @GetMapping("/instance-test")
    public Map<String, String> instanceTest() {
        return studentClient.getInstance();
    }
}
