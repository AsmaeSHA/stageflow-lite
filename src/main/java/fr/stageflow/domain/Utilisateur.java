package fr.stageflow.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String identifiant;

    /** Empreinte BCrypt : jamais de mot de passe en clair. */
    @Column(nullable = false)
    private String motDePasseHache;

    @Column(nullable = false)
    private String nomComplet;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    /** Renseignée pour un étudiant ou un responsable. */
    @ManyToOne(fetch = FetchType.EAGER)
    private Filiere filiere;

    /** Renseignée pour un tuteur. */
    @ManyToOne(fetch = FetchType.EAGER)
    private Entreprise entreprise;

    protected Utilisateur() {
    }

    public Utilisateur(String identifiant, String motDePasseHache, String nomComplet, Role role,
                       Filiere filiere, Entreprise entreprise) {
        this.identifiant = identifiant;
        this.motDePasseHache = motDePasseHache;
        this.nomComplet = nomComplet;
        this.role = role;
        this.filiere = filiere;
        this.entreprise = entreprise;
    }

    public Long getId() { return id; }
    public String getIdentifiant() { return identifiant; }
    public String getMotDePasseHache() { return motDePasseHache; }
    public String getNomComplet() { return nomComplet; }
    public Role getRole() { return role; }
    public Filiere getFiliere() { return filiere; }
    public Entreprise getEntreprise() { return entreprise; }
}
