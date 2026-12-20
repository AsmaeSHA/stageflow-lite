# Plan de tests — US-06 : Traiter les candidatures reçues
> Validé le 20/12/2026. Sources : specification.md (critères), sprints/US-06/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| P1 | Le tuteur voit toutes les candidatures reçues sur les offres de son entreprise (y compris les statuts finaux, en lecture seule), et elles seules | EF-07, EF-02 | persistance, application, web |
| P2 | SOUMISE → EN_ETUDE puis EN_ETUDE → RETENUE | CA-1 | domaine, application |
| P3 | EN_ETUDE → REFUSEE | CA-2 | domaine, application |
| P4 | Tout autre passage est refusé avec un message, sans rien modifier | CA-2, cycle de vie de la candidature | domaine, web |
| P5 | Chaque changement est historisé (qui, quand, ancien et nouveau statut), dans la même transaction | CA-1, RG-02 | application |
| P6 | Pas de lecture ni d'action sur la candidature d'une autre entreprise ; le contrôle d'entreprise passe avant celui de la transition | CA-3, EF-02, ENF-01 | application |
| P7 | Ni étudiant, ni responsable, ni visiteur ; envoi sans jeton CSRF refusé | CA-3, EF-02, ENF-01 | config |
| P8 | Une candidature d'une offre POURVUE reste traitable ; plusieurs RETENUE peuvent dépasser le nombre de postes ; l'offre n'est pas modifiée | Q-9, Q-17, invariants | domaine, application |
| P9 | Identifiant de candidature inconnu → 404 | plan.md §4 | web |
| P10 | Les vues affichent le candidat, la lettre, l'historique et les seuls boutons permis par le statut | plan.md §3, §10 | web, vues |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Transitions de `Candidature` | JUnit 5 | aucune |
| Intégration | Service (appartenance, historique, atomicité), contrôleur, droits, vues | Spring Boot Test, MockMvc, Spring Security Test, Mockito | H2 en mémoire, chaque test annulé par `@Transactional` |
| Bout en bout | sans objet | — | — |
| Architecture | `ArchitectureTest` (R1 à R6) | ArchUnit | aucune |

## 3. Liste des tests
Les noms de méthodes de test sont en ASCII uniquement (sans accent ni caractère invisible).
Comportement web : après une action réussie, redirection vers le détail de la candidature, avec une confirmation.

### Unitaires : `domaine/CandidatureTraitementTest`
| ID | Méthode | Scénario | Relié à |
|---|---|---|---|
| T-US06-01 | `metEnEtudeUneCandidatureSoumise` | Étant donné une candidature SOUMISE, quand `mettreEnEtude()`, alors EN_ETUDE | CA-1 |
| T-US06-02 | `retientUneCandidatureEnEtude` | EN_ETUDE, `retenir()` → RETENUE | CA-1 |
| T-US06-03 | `refuseUneCandidatureEnEtude` | EN_ETUDE, `refuser()` → REFUSEE | CA-2 |
| T-US06-04 | `refuseDeMettreEnEtudeHorsSoumise` | EN_ETUDE, RETENUE, REFUSEE, ACCEPTEE, RETIREE → exception, statut inchangé | CA-2 |
| T-US06-05 | `refuseDeRetenirHorsEnEtude` | SOUMISE (cas cité par la spec), RETENUE, REFUSEE, ACCEPTEE, RETIREE → exception, statut inchangé | CA-2 |
| T-US06-06 | `refuseDeRefuserHorsEnEtude` | SOUMISE, RETENUE, REFUSEE, ACCEPTEE, RETIREE → exception, statut inchangé | CA-2 |
| T-US06-07 | `laisseLOffreInchangee` | offre à 1 poste, deux candidatures retenues → les deux RETENUE ; `postesAttribues` et statut de l'offre inchangés | Q-9, invariants |

### Intégration, service
| ID | Classe et méthode | Scénario | Relié à |
|---|---|---|---|
| T-US06-08 | `ServiceTraitementCandidatureTest.listeLesCandidaturesDeSonEntreprise` | `tuteur.atlas` obtient C2, C3, C5, C8 dans cet ordre ; `tuteur.rif` obtient C1, C4, C6, C7, C9 | P1, EF-02 |
| T-US06-09 | `ServiceTraitementCandidatureTest.consulteUneCandidatureAvecSonHistorique` | C9 vue par `tuteur.rif` : nom affiché du candidat, titre de l'offre, lettre, statut EN_ETUDE, historique (création, puis EN_ETUDE par tuteur.rif) | P10, RG-02 |
| T-US06-10 | `ServiceTraitementCandidatureTest.historiseLaMiseEnEtude` | C8 par `tuteur.atlas` → EN_ETUDE ; une seule nouvelle entrée : SOUMISE → EN_ETUDE, auteur, date, sans motif | CA-1, RG-02 |
| T-US06-11 | `ServiceTraitementCandidatureTest.historiseLaRetenue` | C5 → RETENUE ; une entrée EN_ETUDE → RETENUE | CA-1, RG-02 |
| T-US06-12 | `ServiceTraitementCandidatureTest.historiseLeRefus` | C5 → REFUSEE ; une entrée EN_ETUDE → REFUSEE | CA-2, RG-02 |
| T-US06-13 | `ServiceTraitementCandidatureTest.enchaineEtudePuisRetenue` | C8 : étude puis retenue → RETENUE, deux entrées dans l'ordre | CA-1 |
| T-US06-14 | `ServiceTraitementCandidatureTest.refuseUnPassageNonPrevu` | C8 SOUMISE : `retenir` et `refuser` → `RegleMetierException`, statut inchangé, aucune entrée | CA-2 |
| T-US06-15 | `ServiceTraitementCandidatureTest.refuseUneAutreEntreprise` | `tuteur.rif` sur C8 : consulter et les trois actions → `AccessDeniedException`, rien ne change | CA-3, ENF-01 |
| T-US06-16 | `ServiceTraitementCandidatureTest.verifieLEntrepriseAvantLaTransition` | `tuteur.rif` fait `retenir` sur C8 (transition interdite) → `AccessDeniedException`, et non l'exception de règle | CA-3 |
| T-US06-17 | `ServiceTraitementCandidatureTest.signaleUneCandidatureInconnue` | identifiant inexistant → `CandidatureIntrouvableException` | P9 |
| T-US06-18 | `ServiceTraitementCandidatureTest.traiteUneCandidatureDUneOffrePourvue` | offre de C4 fixée à POURVUE dans le test ; `tuteur.rif` met C4 en étude → accepté, offre inchangée | Q-17 |
| T-US06-19 | `TraitementCandidatureAtomiciteTest.annuleLeChangementSiLHistoriqueEchoue` | l'écriture de l'historique échoue (spy), sans `@Transactional` → C8 reste SOUMISE | RG-02 |

### Intégration, web : `web/TraitementCandidatureControllerTest`
| ID | Méthode | Scénario | Relié à |
|---|---|---|---|
| T-US06-20 | `afficheLesCandidaturesRecues` | lien sur l'accueil ; la liste de `tuteur.atlas` montre C2 (RETIREE, en lecture seule), C3, C5, C8 (nom du candidat, offre, statut) et aucune candidature de Rif | P1 |
| T-US06-21 | `signaleUneListeVide` (classe `TraitementCandidatureListeVideTest`, service simulé) | liste vide → message « aucune candidature » | P1 |
| T-US06-22 | `proposeMettreEnEtudeSurUneSoumise` | détail de C8 : lettre, candidat, historique, bouton « Mettre en étude » seul | CA-1, P10 |
| T-US06-23 | `proposeRetenirOuRefuserSurUneCandidatureEnEtude` | détail de C5 : « Retenir » et « Refuser », sans « Mettre en étude » | CA-1, CA-2 |
| T-US06-24 | `afficheLesStatutsFinauxSansBouton` | C3 (RETENUE) et C2 (RETIREE) pour atlas ; C6 (REFUSEE) et C1 (ACCEPTEE) pour rif → lecture seule, aucun bouton | plan.md §10 |
| T-US06-25 | `metEnEtudeDepuisLeFormulaire` | POST étude sur C8 → retour au détail avec confirmation, EN_ETUDE, une entrée d'historique | CA-1 |
| T-US06-26 | `retientDepuisLeFormulaire` | POST retenue sur C5 → retour au détail avec confirmation, RETENUE | CA-1 |
| T-US06-27 | `refuseDepuisLeFormulaire` | POST refus sur C5 → retour au détail avec confirmation, REFUSEE | CA-2 |
| T-US06-28 | `refuseUnPassageNonPrevuAvecUnMessage` | POST retenue sur C8 (SOUMISE) → message en français, statut inchangé, aucun historique | CA-2 |
| T-US06-29 | `repond404PourUneCandidatureInconnue` | GET et POST sur un identifiant inexistant → 404 | P9 |

### Intégration, droits : `web/TraitementCandidatureAccesTest`
| ID | Méthode | Scénario | Relié à |
|---|---|---|---|
| T-US06-30 | `redirigeUnVisiteur` | 5 routes sans session → connexion, rien ne change | CA-3 |
| T-US06-31 | `refuseLesAutresRoles` | `etu.gi1` et `resp.gi`, 5 routes → 403, rien ne change | CA-3, EF-02 |
| T-US06-32 | `refuseUneAutreEntreprise` | `tuteur.rif` sur C8 et `tuteur.atlas` sur C4, lecture et 3 actions → 403, ni nom ni lettre affichés, rien ne change | CA-3, ENF-01 |
| T-US06-33 | `verifieLEntrepriseAvantLeStatut` | `tuteur.rif` sur C3 (RETENUE), actions → 403, et non le message de statut | CA-3 |
| T-US06-34 | `refuseUnEnvoiSansJetonCsrf` | POST sans jeton → 403, rien ne change | ENF-01 |

**Architecture :** les 6 tests d'`ArchitectureTest` doivent continuer à passer. US-06 ne crée aucun paquet, donc aucune nouvelle règle (pas de règle R7 dans ce sprint).

**Total : 34 tests**, soit 7 unitaires et 27 d'intégration.

## 4. Données de test
- **Intégration :** les données de démonstration (C1 à C9, O3 à O10 et les comptes), chargées dans H2 en mémoire. Chaque test est annulé par `@Transactional`.
- **T-US06-19 :** sans transaction de test, avec un spy sur `HistoriqueStatutRepository`, pour observer la vraie annulation.
- **T-US06-18 :** le test passe l'offre de C4 à POURVUE avec `ReflectionTestUtils` ; ce changement est annulé.
- **T-US06-21 :** `ServiceTraitementCandidature` est simulé avec `@MockitoBean`, car aucun tuteur de démonstration n'est sans candidature.
- **Unitaires :** chaque test crée sa candidature et son offre, et fixe le statut avec `ReflectionTestUtils`, sans ajouter de constructeur au code de production.
- **Utilitaires :** les nouvelles classes de test s'appuient sur une `BaseTraitementCandidatureTest`, copiée du modèle de `BaseCandidatureTest` (comptes, routes, comptages). Aucun test existant n'est modifié.

## 5. Tests de bout en bout
Sans objet pour cette story.

## 6. Ce qui n'est pas testé automatiquement, et pourquoi
- **Essai réel de fin de sprint (plan.md §8) :** `tuteur.atlas` met C8 en étude puis la retient, et `tuteur.rif` reçoit un 403 sur C8.
- **Navigation au clavier (ENF-04) et rendu visuel :** vérification manuelle.
- **Accès concurrents (risque connu, plan.md §5) :** pas de test, car `Candidature` n'a pas de `version`. L'écrasement possible par US-07 sera repris dans le bilan.
- **Règle « aucune entité du domaine dans web » :** pas de test automatique ; vérifiée à la relecture et notée dans le bilan.
