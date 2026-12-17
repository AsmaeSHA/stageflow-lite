# Modèle — donnees.md

(Nom de fichier sans accent, comme demandé par le sujet.)

```markdown
# StageFlow Lite — données

## Vue d'ensemble
<Diagramme texte des entités et de leurs relations, ex. :
Filiere 1 ── * Utilisateur ; Entreprise 1 ── * Utilisateur(tuteur) ; Offre * ── 1 Entreprise ...>

## Entités
### <Entité>
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|

(Une section par entité : Utilisateur, Filiere, Entreprise, Offre, Candidature, HistoriqueStatut, et toute autre entité justifiée.)

## Relations
| Relation | Cardinalité | Règle |
|---|---|---|

## Énumérations
| Énumération | Valeurs |
|---|---|
| Role | ETUDIANT, TUTEUR, RESPONSABLE |
| StatutOffre | BROUILLON, SOUMISE, PUBLIEE, POURVUE |
| StatutCandidature | SOUMISE, EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE?, RETIREE (à justifier) |

## Cycle de vie d'une offre (RG-01, EF-03, EF-04, EF-08)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|

Tout passage absent de ce tableau est interdit.

## Cycle de vie d'une candidature (EF-06 à EF-09)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|

## Invariants (règles vérifiées par le domaine)
- <ex. une seule candidature par couple (étudiant, offre)>
- <ex. au plus 5 candidatures actives par étudiant — définir « active »>
- <ex. postes attribués ≤ nombre de postes>
- <ex. on ne candidate qu'à une offre publiée de sa propre filière (RG-03)>

## Historique (RG-02)
<Ce qui est enregistré à chaque changement de statut : objet concerné, ancien statut, nouveau statut, auteur, date et heure.>

## Données de démonstration (fictives)
| Type | Contenu |
|---|---|
| Filières | au moins 2 |
| Entreprises | au moins 2 |
| Comptes | au moins un par rôle et par filière / entreprise, identifiants listés |
| Offres et candidatures | quelques-unes dans des statuts variés, pour pouvoir jouer la recette |

Les mots de passe sont stockés hachés (BCrypt).
```

## Checklist
- [ ] Toutes les données citées dans besoin.md ont un attribut (titre, description, filière ciblée, durée en semaines, lieu, nombre de postes, lettre de motivation, motif de refus…)
- [ ] Les deux cycles de vie sont complets et respectent RG-01 (offre refusée → brouillon)
- [ ] La notion de « candidature active » est définie
- [ ] L'historique RG-02 est modélisé
- [ ] Données de démo : 2 filières, 2 entreprises, comptes pour chaque rôle, aucune donnée personnelle réelle
