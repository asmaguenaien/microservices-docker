package org.example.reservation;

import feign.FeignException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ReservationService {

    private final StudentClient studentClient;
    private final ReservationRepository reservationRepository;

    public ReservationService(StudentClient studentClient, ReservationRepository reservationRepository) {
        this.studentClient = studentClient;
        this.reservationRepository = reservationRepository;
    }

    public Reservation createReservation(Long studentId, String yearUniv, LocalDate start, LocalDate end) {
        try {
            // Appel OpenFeign -> ms-student-service : l'étudiant existe-t-il ?
            studentClient.getStudentById(studentId);
        } catch (FeignException.NotFound e) {
            throw new StudentNotFoundException(studentId);
        }
        return reservationRepository.save(new Reservation(studentId, yearUniv, start, end, true));
    }
}
