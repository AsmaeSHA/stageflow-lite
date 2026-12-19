package fr.stageflow.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Trace d'un changement de statut (RG-02) : qui, quand, ancien et nouveau statut. */
@Entity
public class HistoriqueStatut {
    public enum TypeObjet { OFFRE, CANDIDATURE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeObjet typeObjet;

    @Column(nullable = false)
    private Long objetId;

    /** Null lors de la création. */
    private String ancienStatut;

    @Column(nullable = false)
    private String nouveauStatut;

    @Column(nullable = false)
    private String acteur;

    @Column(nullable = false)
    private LocalDateTime date;

    private String commentaire;

    protected HistoriqueStatut() {
    }

    public HistoriqueStatut(TypeObjet typeObjet, Long objetId, String ancienStatut, String nouveauStatut,
                            String acteur, String commentaire) {
        this.typeObjet = typeObjet;
        this.objetId = objetId;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.acteur = acteur;
        this.commentaire = commentaire;
        this.date = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public TypeObjet getTypeObjet() { return typeObjet; }
    public Long getObjetId() { return objetId; }
    public String getAncienStatut() { return ancienStatut; }
    public String getNouveauStatut() { return nouveauStatut; }
    public String getActeur() { return acteur; }
    public LocalDateTime getDate() { return date; }
    public String getCommentaire() { return commentaire; }
}
