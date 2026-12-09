package org.example.reservation;

public class StudentNotFoundException extends RuntimeException {
    public StudentNotFoundException(Long id) {
        super("Etudiant introuvable : id=" + id);
    }
}
