package org.example.reservation;

/**
 * DTO : données d'un étudiant reçues du MS Student via OpenFeign.
 * Ce n'est pas une entité JPA (pas de couplage fort entre les deux MS).
 * Les champs JSON non déclarés ici (ex. dateNaissance) sont ignorés.
 */
public class Student {
    private Long id;
    private String nom;
    private String prenom;
    private String email;

    public Student() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "Student{id=" + id + ", nom=" + nom + ", prenom=" + prenom + ", email=" + email + "}";
    }
}
