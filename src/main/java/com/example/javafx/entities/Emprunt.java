package com.example.javafx.entities;
import javax.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "emprunts")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @ManyToOne
    @JoinColumn(name = "adherent_id", nullable = false)
    private Adherent adherent;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;

    private Double penalite = 0.0;

    // Constructeurs
    public Emprunt() {
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(14); // 14 jours par défaut
    }

    public Emprunt(Livre livre, Adherent adherent, Utilisateur utilisateur) {
        this.livre = livre;
        this.adherent = adherent;
        this.utilisateur = utilisateur;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(14);
    }

    // Méthode pour calculer la pénalité
    public void calculerPenalite() {
        if (dateRetourEffective == null) {
            // Si pas encore retourné, on calcule par rapport à aujourd'hui
            LocalDate aujourdhui = LocalDate.now();
            if (aujourdhui.isAfter(dateRetourPrevue)) {
                long joursDeRetard = ChronoUnit.DAYS.between(dateRetourPrevue, aujourdhui);
                this.penalite = joursDeRetard * 100.0; // 100 FCFA par jour de retard
            }
        } else if (dateRetourEffective.isAfter(dateRetourPrevue)) {
            // Si retourné en retard
            long joursDeRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateRetourEffective);
            this.penalite = joursDeRetard * 100.0;
        } else {
            this.penalite = 0.0;
        }
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }

    public Adherent getAdherent() { return adherent; }
    public void setAdherent(Adherent adherent) { this.adherent = adherent; }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public void setUtilisateur(Utilisateur utilisateur) { this.utilisateur = utilisateur; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate dateRetourEffective) {
        this.dateRetourEffective = dateRetourEffective;
        calculerPenalite();
    }

    public Double getPenalite() { return penalite; }
    public void setPenalite(Double penalite) { this.penalite = penalite; }
}
