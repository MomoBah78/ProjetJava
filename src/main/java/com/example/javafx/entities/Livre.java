package com.example.javafx.entities;
import javax.persistence.*;
import java.time.Year;
import java.util.List;

@Entity
@Table(name = "livres")
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 255)
    private String titre;

    @Column(nullable = false, length = 100)
    private String auteur;

    @ManyToOne
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    @Column(name = "annee_publication")
    private Year anneePublication;

    @Column(name = "nombre_exemplaires", nullable = false)
    private Integer nombreExemplaires = 1;

    @Column(nullable = false)
    private Boolean disponible = true;

    @OneToMany(mappedBy = "livre")
    private List<Emprunt> emprunts;

    // Constructeurs
    public Livre() {}

    public Livre(String isbn, String titre, String auteur, Year anneePublication) {
        this.isbn = isbn;
        this.titre = titre;
        this.auteur = auteur;
        this.anneePublication = anneePublication;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getAuteur() { return auteur; }
    public void setAuteur(String auteur) { this.auteur = auteur; }

    public Categorie getCategorie() { return categorie; }
    public void setCategorie(Categorie categorie) { this.categorie = categorie; }

    public Year getAnneePublication() { return anneePublication; }
    public void setAnneePublication(Year anneePublication) { this.anneePublication = anneePublication; }

    public Integer getNombreExemplaires() { return nombreExemplaires; }
    public void setNombreExemplaires(Integer nombreExemplaires) {
        this.nombreExemplaires = nombreExemplaires;
        this.disponible = nombreExemplaires > 0;
    }

    public Boolean getDisponible() { return disponible; }
    public void setDisponible(Boolean disponible) { this.disponible = disponible; }

    public List<Emprunt> getEmprunts() { return emprunts; }
    public void setEmprunts(List<Emprunt> emprunts) { this.emprunts = emprunts; }
}