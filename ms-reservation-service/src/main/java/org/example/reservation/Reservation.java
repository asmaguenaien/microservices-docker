package org.example.reservation;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    // Simple référence vers le MS Student (pas de relation JPA entre microservices)
    private Long studentId;
    private String yearUniv;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean estValide;

    public Reservation() {
    }

    public Reservation(Long studentId, String yearUniv, LocalDate startDate, LocalDate endDate, boolean estValide) {
        this.studentId = studentId;
        this.yearUniv = yearUniv;
        this.startDate = startDate;
        this.endDate = endDate;
        this.estValide = estValide;
    }

    public Long getIdReservation() { return idReservation; }
    public void setIdReservation(Long idReservation) { this.idReservation = idReservation; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getYearUniv() { return yearUniv; }
    public void setYearUniv(String yearUniv) { this.yearUniv = yearUniv; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public boolean isEstValide() { return estValide; }
    public void setEstValide(boolean estValide) { this.estValide = estValide; }
}
