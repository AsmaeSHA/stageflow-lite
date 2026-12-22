# StageFlow Lite — données

Sources : besoin.md, specification.md, demande de changement DC-01. Les interprétations Q-1 à Q-17 et Q-21 à Q-26 sont consignées dans projet.md (« Réponses du client »).

## Vue d'ensemble
```
Filiere    1 ── * Utilisateur (ETUDIANT, RESPONSABLE)
Entreprise 1 ── * Utilisateur (TUTEUR)
Entreprise 1 ── * Offre * ── 1 Filiere (filière ciblée)
Offre      1 ── * Candidature * ── 1 Utilisateur (ETUDIANT)
HistoriqueStatut * ── 1 Utilisateur (auteur)
HistoriqueStatut * ── 1 Offre ou Candidature (objetType + objetId)
```

## Entités
Chaque entité a un attribut `id` (Long, obligatoire, unique, généré).

### Filiere
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| code | String | oui | unique | EF-01 |
| nom | String | oui | non vide | EF-01 |

### Entreprise
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| nom | String | oui | unique | EF-01, EF-02 |

### Utilisateur
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| identifiant | String | oui | unique | EF-01 |
| motDePasseHash | String | oui | empreinte BCrypt, jamais le mot de passe en clair | EF-01, ENF-01 |
| nomAffiche | String | oui | fictif ; permet au tuteur d'identifier un candidat (choix de l'équipe) | EF-07 |
| role | Role | oui | un seul rôle | besoin.md §2 |
| filiere | Filiere | selon le rôle | obligatoire pour ETUDIANT et RESPONSABLE, vide pour TUTEUR | besoin.md §2, EF-02 |
| entreprise | Entreprise | selon le rôle | obligatoire pour TUTEUR, vide sinon | besoin.md §2, EF-02 |

### Offre
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| titre | String | oui | non vide, 150 caractères au plus (Q-16) | EF-03 |
| description | String | oui | non vide, 4000 caractères au plus (Q-16) | EF-03 |
| filiereCiblee | Filiere | oui | filière existante | EF-03, EF-04, EF-05 |
| dureeSemaines | Integer | oui | au moins 1 (Q-15) | EF-03 |
| lieu | String | oui | non vide, 100 caractères au plus (Q-16), texte libre | EF-03, EF-05 |
| nombrePostes | Integer | oui | au moins 1 (Q-15) | EF-03 |
| postesAttribues | Integer | oui | de 0 à nombrePostes ; 0 à la création | EF-08 |
| entreprise | Entreprise | oui | celle du tuteur créateur, non modifiable | EF-02, EF-03 |
| statut | StatutOffre | oui | BROUILLON à la création | EF-03, RG-01 |
| version | Long | oui | verrou optimiste : empêche deux acceptations simultanées du dernier poste | EF-08 |
| dateLimiteCandidature | LocalDate | non | dernier jour où l'on peut candidater (Q-22) ; vide = pas de limite (Q-21) ; une date passée est acceptée à la saisie (Q-23) | DC-01 |

Les champs saisis par le tuteur ne sont modifiables qu'au statut BROUILLON (Q-8).

### Candidature
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| etudiant | Utilisateur | oui | rôle ETUDIANT ; couple (etudiant, offre) unique | EF-06 |
| offre | Offre | oui | couple (etudiant, offre) unique | EF-06, RG-03 |
| lettreMotivation | String | oui | non vide, 4000 caractères au plus (Q-16) | EF-06 |
| statut | StatutCandidature | oui | SOUMISE à la création | EF-06, EF-07 |

### HistoriqueStatut
| Attribut | Type | Obligatoire | Contrainte | Origine (EF/RG) |
|---|---|---|---|---|
| objetType | TypeObjet | oui | OFFRE ou CANDIDATURE | RG-02 |
| objetId | Long | oui | id de l'offre ou de la candidature | RG-02 |
| ancienStatut | String | non | vide uniquement pour la création (Q-14) ; sinon valeur de l'énumération de statut de l'objet | RG-02 |
| nouveauStatut | String | oui | valeur de l'énumération de statut de l'objet | RG-02 |
| auteur | Utilisateur | oui | utilisateur à l'origine du changement | RG-02 |
| dateHeure | Instant | oui | date et heure du changement | RG-02 |
| motif | String | selon le passage | obligatoire et non vide pour un refus d'offre (SOUMISE → BROUILLON), vide sinon ; 500 caractères au plus (Q-16) | EF-04 |

La date de création d'une offre ou d'une candidature est celle de sa première entrée d'historique : elle n'est pas dupliquée dans l'objet.

## Relations
| Relation | Cardinalité | Règle |
|---|---|---|
| Filiere – Utilisateur | 1 – 0..* | étudiants et responsables uniquement |
| Entreprise – Utilisateur | 1 – 0..* | tuteurs uniquement |
| Entreprise – Offre | 1 – 0..* | un tuteur n'accède qu'aux offres de son entreprise (EF-02) |
| Filiere – Offre | 1 – 0..* | un responsable n'accède qu'aux offres de sa filière ; un étudiant ne voit que les offres publiées de sa filière (EF-02, EF-05) |
| Offre – Candidature | 1 – 0..* | un tuteur n'accède qu'aux candidatures reçues par les offres de son entreprise (EF-02) |
| Utilisateur (étudiant) – Candidature | 1 – 0..* | un étudiant n'accède qu'à ses candidatures (EF-02) |
| Utilisateur (auteur) – HistoriqueStatut | 1 – 0..* | RG-02 |
| Offre ou Candidature – HistoriqueStatut | 1 – 1..* | au moins l'entrée de création ; entrées jamais modifiées ni supprimées |

## Énumérations
| Énumération | Valeurs |
|---|---|
| Role | ETUDIANT, TUTEUR, RESPONSABLE |
| StatutOffre | BROUILLON, SOUMISE, PUBLIEE, POURVUE |
| StatutCandidature | SOUMISE, EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE, RETIREE |
| TypeObjet | OFFRE, CANDIDATURE |

ACCEPTEE et RETIREE complètent les statuts d'EF-07 : ils sont nécessaires à EF-08 et EF-09 (Q-7).

## Cycle de vie d'une offre (RG-01, EF-03, EF-04, EF-08)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|
| (création) | BROUILLON | tuteur | offre rattachée à son entreprise | oui, ancien statut vide |
| BROUILLON | SOUMISE | tuteur de l'entreprise | — | oui |
| SOUMISE | PUBLIEE | responsable de la filière ciblée | — | oui |
| SOUMISE | BROUILLON | responsable de la filière ciblée | refus avec motif non vide (Q-12) | oui, avec motif |
| PUBLIEE | POURVUE | automatique, à l'acceptation par un étudiant (auteur : cet étudiant) | postesAttribues = nombrePostes | oui |

Tout passage absent de ce tableau est interdit. POURVUE est un état final.

## Cycle de vie d'une candidature (EF-06 à EF-09)
| De | Vers | Qui | Condition | Historisé |
|---|---|---|---|---|
| (création) | SOUMISE | étudiant | offre PUBLIEE de sa filière (RG-03), moins de 5 candidatures actives, pas de candidature sur cette offre, aucun stage déjà accepté (Q-10) | oui, ancien statut vide |
| SOUMISE | EN_ETUDE | tuteur de l'entreprise de l'offre | — | oui |
| EN_ETUDE | RETENUE | tuteur de l'entreprise de l'offre | — | oui |
| EN_ETUDE | REFUSEE | tuteur de l'entreprise de l'offre | — | oui |
| RETENUE | ACCEPTEE | étudiant propriétaire | offre avec un poste disponible (Q-9) | oui |
| SOUMISE | RETIREE | étudiant propriétaire, ou automatique à l'acceptation d'une autre candidature | — | oui |
| EN_ETUDE | RETIREE | étudiant propriétaire, ou automatique à l'acceptation d'une autre candidature | — | oui |
| RETENUE | RETIREE | automatique uniquement, à l'acceptation d'une autre candidature (auteur : l'étudiant) | retrait manuel interdit (EF-09) | oui |

Tout passage absent de ce tableau est interdit. REFUSEE, ACCEPTEE et RETIREE sont des états finaux.

L'acceptation forme une seule opération, entièrement appliquée ou annulée : candidature ACCEPTEE, autres candidatures actives de l'étudiant RETIREE, postesAttribues augmenté de 1, offre POURVUE si tous les postes sont attribués, et une entrée d'historique par changement de statut.

## Invariants (règles vérifiées par le domaine)
- Une candidature est « active » si son statut est SOUMISE, EN_ETUDE ou RETENUE (Q-6).
- Une seule candidature par couple (étudiant, offre), quel que soit son statut : pas de nouvelle candidature après un retrait ou un refus (EF-06).
- Au plus 5 candidatures actives par étudiant (EF-06).
- On ne candidate qu'à une offre PUBLIEE de sa propre filière (RG-03).
- Une offre est « ouverte » si elle est PUBLIEE et que dateLimiteCandidature est vide ou égale ou postérieure à la date du jour. Un étudiant ne consulte que les offres ouvertes de sa filière et ne candidate qu'à elles (DC-01). La date du jour vient d'une horloge injectable (`java.time.Clock`), pour que les tests de date ne dépendent pas du jour d'exécution.
- L'expiration ne change ni le statut de l'offre ni ses candidatures, et n'ajoute aucune entrée d'historique (Q-24).
- Un étudiant a au plus une candidature ACCEPTEE ; il n'a alors aucune candidature active et ne peut plus candidater (EF-08, Q-10).
- 0 ≤ postesAttribues ≤ nombrePostes, et postesAttribues = nombre de candidatures ACCEPTEE de l'offre.
- Une offre est POURVUE si et seulement si postesAttribues = nombrePostes (EF-08).
- Le nombre de candidatures RETENUE peut dépasser le nombre de postes (Q-9).
- Quand une offre devient POURVUE, ses autres candidatures ne changent pas : le tuteur peut encore les traiter, aucune ne peut être acceptée (Q-9, Q-17).
- La filière et l'entreprise d'un utilisateur respectent son rôle (voir Utilisateur).

## Historique (RG-02)
Chaque création et chaque changement de statut d'une offre ou d'une candidature ajoute une entrée HistoriqueStatut : objet concerné (objetType, objetId), ancien statut (vide à la création), nouveau statut, auteur, date et heure, et motif pour un refus d'offre. Tous les motifs de refus sont conservés ; le tuteur voit le plus récent sur son offre (Q-13).

Le taux de placement (EF-10) est calculé, non enregistré : étudiants distincts de la filière ayant une candidature ACCEPTEE / étudiants de la filière, 0 % sans étudiant (Q-11).

## Données de démonstration (fictives)

### Filières et entreprises
| Type | Contenu |
|---|---|
| Filières | GI (Génie informatique), GIND (Génie industriel) |
| Entreprises | Atlas Logiciel (fictive), Rif Industrie (fictive) |

### Comptes
| Identifiant | Nom affiché | Rôle | Filière | Entreprise |
|---|---|---|---|---|
| etu.gi1 | Étudiant GI 1 | ETUDIANT | GI | — |
| etu.gi2 | Étudiant GI 2 | ETUDIANT | GI | — |
| etu.gi3 | Étudiant GI 3 | ETUDIANT | GI | — |
| etu.gind1 | Étudiant GIND 1 | ETUDIANT | GIND | — |
| resp.gi | Responsable GI | RESPONSABLE | GI | — |
| resp.gind | Responsable GIND | RESPONSABLE | GIND | — |
| tuteur.atlas | Tuteur Atlas | TUTEUR | — | Atlas Logiciel |
| tuteur.rif | Tuteur Rif | TUTEUR | — | Rif Industrie |

Les données de démonstration contiennent uniquement les empreintes BCrypt des mots de passe, aucun mot de passe en clair. Le mot de passe fictif commun aux 8 comptes figure uniquement dans le README, signalé comme fictif (Q-5).

### Offres
| Réf. | Titre | Entreprise | Filière | Postes (attribués) | Statut |
|---|---|---|---|---|---|
| O1 | Refonte d'un intranet | Atlas Logiciel | GI | 1 (0) | BROUILLON (refusée une fois, avec motif) |
| O2 | Application mobile de planning | Atlas Logiciel | GI | 1 (0) | SOUMISE |
| O3 | API de gestion de stock | Atlas Logiciel | GI | 2 (0) | PUBLIEE |
| O4 | Tableau de suivi de production | Rif Industrie | GI | 1 (0) | PUBLIEE |
| O5 | Automatisation des tests | Rif Industrie | GI | 1 (1) | POURVUE |
| O6 | Optimisation d'un atelier | Rif Industrie | GIND | 2 (0) | PUBLIEE |
| O7 | Portail de réservation de salles | Atlas Logiciel | GI | 1 (0) | PUBLIEE |
| O8 | Supervision de capteurs | Rif Industrie | GI | 1 (0) | PUBLIEE |
| O9 | Outil de gestion des tickets | Atlas Logiciel | GI | 1 (0) | PUBLIEE |
| O10 | Tableau de bord qualité | Rif Industrie | GI | 1 (0) | PUBLIEE |

### Dates limites de candidature (DC-01)
| Offre | Date limite | Ce qu'elle permet de vérifier |
|---|---|---|
| O2 | 15/12/2026 (passée) | après publication par resp.gi, etu.gi3 ne la voit pas ; son accès direct est refusé avec le message |
| O9 | jour du chargement + 30 jours | offre visible, candidature possible |
| O10 | jour du chargement | cas limite : encore ouverte le jour même |
| Autres offres | vide | comportement inchangé |

Les dates d'O9 et O10 sont calculées au chargement des données (date de la base) : sur une base conservée, O10 est fermée dès le lendemain. Les données n'étant chargées que dans une base vide, supprimer la base locale `data/` avant de vérifier. Les tests de date fixent leur horloge et leurs propres dates, sans s'appuyer sur celles d'O9 et O10.

### Candidatures
| Réf. | Étudiant | Offre | Statut |
|---|---|---|---|
| C1 | etu.gi1 | O5 | ACCEPTEE |
| C2 | etu.gi1 | O3 | RETIREE (automatiquement, à l'acceptation de C1) |
| C3 | etu.gi2 | O3 | RETENUE |
| C4 | etu.gi2 | O4 | SOUMISE |
| C5 | etu.gi3 | O3 | EN_ETUDE |
| C6 | etu.gi3 | O4 | REFUSEE |
| C7 | etu.gind1 | O6 | SOUMISE |
| C8 | etu.gi2 | O7 | SOUMISE |
| C9 | etu.gi2 | O8 | EN_ETUDE |

### Vérification de la limite de 5 candidatures actives (EF-06)
Au démarrage, etu.gi2 a 4 candidatures actives (C3, C4, C8, C9), n'a accepté aucun stage et n'a pas candidaté à O9 ni à O10.
1. etu.gi2 candidate à O9 : la candidature est acceptée (5e active).
2. etu.gi2 candidate ensuite à O10 : la candidature est refusée avec un message (6e active).

### Historique des offres O7 à O10 et des candidatures C8 et C9
| Objet | Passages (auteur) |
|---|---|
| O7, O9 | (création) → BROUILLON → SOUMISE (tuteur.atlas), puis → PUBLIEE (resp.gi) |
| O8, O10 | (création) → BROUILLON → SOUMISE (tuteur.rif), puis → PUBLIEE (resp.gi) |
| C8 | (création) → SOUMISE (etu.gi2) |
| C9 | (création) → SOUMISE (etu.gi2), puis → EN_ETUDE (tuteur.rif) |

Chaque candidature est datée après la publication de son offre.

Chaque offre et chaque candidature de démonstration a un historique complet et cohérent avec les deux cycles de vie, depuis sa création.
