package fr.stageflow.domain;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class Offre {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 4000)
    private String description;

    @ManyToOne(optional = false)
    private Filiere filiere;

    @ManyToOne(optional = false)
    private Entreprise entreprise;

    @ManyToOne(optional = false)
    private Utilisateur auteur;

    private int dureeSemaines;

    @Column(nullable = false)
    private String lieu;

    private int nombrePostes;

    private int postesAttribues;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutOffre statut = StatutOffre.BROUILLON;

    private String motifRefus;

    /** Dernier jour (inclus) pour candidater ; null = pas de date limite. */
    private LocalDate dateLimite;

    @Version
    private Long version;

    protected Offre() {
    }

    public Offre(String titre, String description, Filiere filiere, Entreprise entreprise, Utilisateur auteur,
                 int dureeSemaines, String lieu, int nombrePostes) {
        this.titre = titre;
        this.description = description;
        this.filiere = filiere;
        this.entreprise = entreprise;
        this.auteur = auteur;
        this.dureeSemaines = dureeSemaines;
        this.lieu = lieu;
        this.nombrePostes = nombrePostes;
    }

    public void modifier(String titre, String description, Filiere filiere, int dureeSemaines, String lieu,
                         int nombrePostes) {
        this.titre = titre;
        this.description = description;
        this.filiere = filiere;
        this.dureeSemaines = dureeSemaines;
        this.lieu = lieu;
        this.nombrePostes = nombrePostes;
    }

    /** Vrai si la date limite est dépassée à la date donnée (le jour de la date limite reste ouvert). */
    public boolean isDateLimiteDepassee(LocalDate aujourdhui) {
        return dateLimite != null && aujourdhui.isAfter(dateLimite);
    }

    public int getPostesRestants() {
        return nombrePostes - postesAttribues;
    }

    public void attribuerUnPoste() {
        if (getPostesRestants() <= 0) {
            throw new IllegalStateException("Plus aucun poste disponible");
        }
        postesAttribues++;
    }

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public Filiere getFiliere() { return filiere; }
    public Entreprise getEntreprise() { return entreprise; }
    public Utilisateur getAuteur() { return auteur; }
    public int getDureeSemaines() { return dureeSemaines; }
    public String getLieu() { return lieu; }
    public int getNombrePostes() { return nombrePostes; }
    public int getPostesAttribues() { return postesAttribues; }
    public StatutOffre getStatut() { return statut; }
    public void setStatut(StatutOffre statut) { this.statut = statut; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }
}
