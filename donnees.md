# StageFlow Lite — données

## Vue d'ensemble

```
Filiere 1 ── * Utilisateur (ETUDIANT, RESPONSABLE) ; Entreprise 1 ── * Utilisateur (TUTEUR)
Entreprise 1 ── * Offre (offres du tuteur)
Filiere 1 ── * Offre (offre ciblée sur une filière)
Offre 1 ── * Candidature
Utilisateur(ETUDIANT) 1 ── * Candidature
Offre 1 ── * postes attribués (via les Candidatures ACCEPTEE)
HistoriqueStatut référencé par Offre et Candidature
```

## Entités

### Utilisateur
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| identifiant | String | Oui | Un identifiant (login) par utilisateur | EF-01 |
| motDePasse | String | Oui | Haché BCrypt, jamais en clair (ENF-01) | EF-01, ENF-01 |
| role | Role | Oui | Un seul rôle : ETUDIANT, TUTEUR ou RESPONSABLE | EF-01 |
| filiere | Filiere | Non | Obligatoire si role ∈ {ETUDIANT, RESPONSABLE} | — |
| entreprise | Entreprise | Non | Obligatoire si role = TUTEUR | — |

### Filiere
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| nom | String | Oui | — | — |

### Entreprise
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| nom | String | Oui | — | — |

### Offre
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| titre | String | Oui | — | EF-03 |
| description | String | Oui | — | EF-03 |
| filiereCiblee | Filiere | Oui | Une filière | EF-03 |
| dureeSemaines | Integer | Oui | ≥ 1 | EF-03 |
| lieu | String | Oui | — | EF-03 |
| nombrePostes | Integer | Oui | ≥ 1 | EF-03 |
| statut | StatutOffre | Oui | Cycle de vie (RG-01) | RG-01, EF-03, EF-04, EF-08 |
| motifRefus | String | Non | Nullable ; obligatoire dès qu'un motif de refus existe (EF-04) | EF-04 |
| postesAttribues | Integer | Oui | ≥ 0 ; initialisé à 0, mis à jour à chaque acceptation d'une candidature (EF-08) | EF-08 |
| entreprise | Entreprise | Oui | Propriétaire (offre du tuteur de l'entreprise) | EF-03 |
| createur | Utilisateur | Oui | Le tuteur créateur de l'offre | EF-03 |

### Candidature
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| offre | Offre | Oui | 1..1 | EF-06 |
| etudiant | Utilisateur | Oui | L'étudiant candidat | EF-06 |
| lettreMotivation | String | Oui | Texte | EF-06 |
| statut | StatutCandidature | Oui | Cycle de vie | EF-06 à EF-09 |
| dateCreation | DateTime | Oui | Automatique à la création | EF-06 |

### HistoriqueStatut
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| id | Entité (Long) | Oui | Clé primaire | — |
| objetType | String | Oui | « Offre » ou « Candidature » | RG-02 |
| objetId | Long | Oui | Identifiant de l'objet concerné | RG-02 |
| ancienStatut | String | Oui | — | RG-02 |
| nouveauStatut | String | Oui | — | RG-02 |
| auteur | Utilisateur | Oui | Qui a effectué le changement | RG-02 |
| dateHeure | DateTime | Oui | Automatique | RG-02 |

## Relations
| Relation | Cardinalité | Règle |
|---|---|---|
| Filiere 1 ── * Utilisateur | * | Un utilisateur appartient à une filière (ETUDIANT, RESPONSABLE) ou à une entreprise (TUTEUR) ; un seul rôle par utilisateur (besoin §2) |
| Entreprise 1 ── * Utilisateur | * | Un utilisateur appartient à une entreprise (TUTEUR) ou à une filière (ETUDIANT, RESPONSABLE) ; un seul rôle par utilisateur (besoin §2) |
| Entreprise 1 ── * Offre | * | Chaque offre appartient à l'entreprise du tuteur créateur |
| Filiere 1 ── * Offre | * | Une offre cible une filière (offre filière ciblée, EF-03) |
| Offre 1 ── * Candidature | * | Chaque offre reçoit des candidatures |
| Utilisateur(ETUDIANT) 1 ── * Candidature | * | Un étudiant ne gère que ses propres candidatures (EF-02) |
| Offre 1 ── * postes attribués | * | Nombre de postes attribués = nombre de candidatures ACCEPTEE de l'offre (EF-08) |

## Énumérations
| Énumération | Valeurs |
|---|---|
| Role | ETUDIANT, TUTEUR, RESPONSABLE |
| StatutOffre | BROUILLON, SOUMISE, PUBLIEE, POURVUE |
| StatutCandidature | SOUMISE, EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE, RETIREE |

- StatutOffre : cycle de vie strict (RG-01), aucun autre passage n'est permis.
- StatutCandidature : cycle de vie défini dans « Cycle de vie d'une candidature ».

## Cycle de vie d'une offre (RG-01, EF-03, EF-04, EF-08)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|
| — (création, nouveau) | BROUILLON | Système | l'offre est créée avec son statut initial brouillon | Non (création de l'objet) |
| BROUILLON | SOUMISE | Tuteur | le tuteur soumet l'offre quand elle est prête | Oui |
| SOUMISE | PUBLIEE | Responsable | le responsable publie l'offre soumise de sa filière | Oui |
| SOUMISE | BROUILLON | Responsable | le responsable refuse l'offre soumise avec un motif (motif conservé sur l'offre) | Oui |
| PUBLIEE | POURVUE | Système | tous les postes de l'offre sont attribués (postesAttribues = nombrePostes) | Oui |

Tout passage absent de ce tableau est interdit (RG-01).

## Cycle de vie d'une candidature (EF-06 à EF-09)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|
| — (création, nouveau) | SOUMISE | Étudiant | l'étudiant candidate à une offre publiée de sa filière avec une lettre de motivation ; une seule candidature par offre (sauf celles retirées) | Non (création de l'objet) |
| SOUMISE | EN_ETUDE | Tuteur | le tuteur passe la candidature à « en étude » | Oui |
| EN_ETUDE | RETENUE | Tuteur | le tuteur retient la candidature | Oui |
| EN_ETUDE | REFUSEE | Tuteur | le tuteur refuse la candidature | Oui |
| RETENUE | ACCEPTEE | Étudiant | l'étudiant accepte la candidature retenue (EF-08) | Oui |
| SOUMISE | RETIREE | Étudiant | le retrait est autorisé tant que la candidature n'est pas retenue (EF-09) | Oui |
| EN_ETUDE | RETIREE | Étudiant | le retrait est autorisé tant que la candidature n'est pas retenue (EF-09) | Oui |

Tout passage absent de ce tableau est interdit ; REFUSEE, ACCEPTEE et RETIREE sont des états terminaux.
Lorsqu'un étudiant accepte une candidature RETENUE, ses autres candidatures actives passent automatiquement à RETIREE.

## Invariants (règles vérifiées par le domaine)
- Une seule candidature par couple (étudiant, offre), sauf les candidatures retirées qui peuvent faire l'objet d'une nouvelle candidature (EF-06).
- Au plus 5 candidatures actives par étudiant ; une candidature est active si son statut est SOUMISE, EN_ETUDE ou RETENUE (les candidatures REFUSEE, ACCEPTEE ou RETIREE ne comptent pas — EF-06).
- Nombre de postes attribués ≤ nombre de postes ; postes attribués = nombre de candidatures ACCEPTEE de l'offre ; l'offre passe POURVUE quand postes attribués = nombre de postes (EF-08).
- On ne candidate qu'à une offre publiée de sa filière (RG-03).
- Le motif de refus d'une offre soumise est obligatoire (EF-04).

## Historique (RG-02)
Chaque changement de statut d'une offre ou d'une candidature est enregistré : objet concerné (type et identifiant), ancien statut, nouveau statut, auteur (qui a effectué le changement) et date/heure. Création d'objet : pas d'enregistrement.

## Données de démonstration (fictives)
| Type | Contenu |
|---|---|
| Filières | au moins 2 fictives (ex. « Informatique », « Génie industriel ») |
| Entreprises | au moins 2 fictives (ex. « TechCorp », « WebAgency ») |
| Comptes | au moins un par rôle et par filière/entreprise : étudiant (2, une par filière), tuteur (2, une par entreprise), responsable (2, un par filière) ; identifiants listés ; mots de passe hachés (BCrypt) |
| Offres | quelques-unes dans des statuts variés (un brouillon, une soumise, une publiée, une pourvue) |
| Candidatures | quelques-unes dans des statuts variés (soumise, en étude, retenue, refusée, acceptée, retirée) pour pouvoir jouer la recette |

Les mots de passe sont stockés hachés (BCrypt).

## Questions au client (Q-9 à Q-12, numérotation poursuivie depuis projet.md)

| # | Question | Interprétation retenue par défaut (en attente de réponse du client) |
|---|---|---|
| Q-9 | L'identifiant de connexion est-il un login ou un email ? | Identifiant (login), conformément au besoin §1 (« identifiant et mot de passe »). |
| Q-10 | Une candidature acceptée prend-elle un statut « ACCEPTEE » ? | Oui, statut ACCEPTEE (RETENUE → ACCEPTEE lors de l'action d'acceptation de l'étudiant, EF-08), nécessaire pour le calcul du taux de placement (EF-10) et pour empêcher retrait ou double acceptation. |
| Q-11 | Une offre POURVUE accepte-t-elle encore des candidatures ? | Non (plus de poste) ; postes attribués ≤ nombre de postes. |
| Q-12 | Contraintes de borne sur durée en semaines / nombre de postes ? | Aucune dans besoin.md ; durées et nombre de postes positifs uniquement, pas de borne ajoutée. |

## Checklist
- [x] Toutes les données citées dans besoin.md ont un attribut (titre, description, filière ciblée, durée en semaines, lieu, nombre de postes, lettre de motivation, motif de refus…)
- [x] Les deux cycles de vie sont complets et respectent RG-01 (offre refusée → brouillon)
- [x] La notion de « candidature active » est définie (SOUMISE, EN_ETUDE, RETENUE)
- [x] L'historique RG-02 est modélisé
- [x] Données de démo : 2 filières, 2 entreprises, comptes pour chaque rôle, aucune donnée personnelle réelle
