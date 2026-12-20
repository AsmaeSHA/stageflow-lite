package ma.ensa.stageflow.domaine;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String identifiant;

    @Column(nullable = false)
    private String motDePasseHash;

    @Column(nullable = false)
    private String nomAffiche;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    private Filiere filiere;

    @ManyToOne(fetch = FetchType.LAZY)
    private Entreprise entreprise;

    protected Utilisateur() {
        // requis par JPA
    }

    public Utilisateur(String identifiant, String motDePasseHash, String nomAffiche, Role role,
                       Filiere filiere, Entreprise entreprise) {
        verifierRattachement(role, filiere, entreprise);
        this.identifiant = identifiant;
        this.motDePasseHash = motDePasseHash;
        this.nomAffiche = nomAffiche;
        this.role = role;
        this.filiere = filiere;
        this.entreprise = entreprise;
    }

    /** Un tuteur est rattaché à une entreprise seulement, les autres rôles à une filière seulement. */
    private static void verifierRattachement(Role role, Filiere filiere, Entreprise entreprise) {
        boolean tuteur = role == Role.TUTEUR;
        if (tuteur == (filiere != null) || tuteur != (entreprise != null)) {
            throw new IllegalArgumentException("Rattachement incompatible avec le rôle " + role);
        }
    }

    public Long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public String getNomAffiche() {
        return nomAffiche;
    }

    public Role getRole() {
        return role;
    }

    public Filiere getFiliere() {
        return filiere;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
}
