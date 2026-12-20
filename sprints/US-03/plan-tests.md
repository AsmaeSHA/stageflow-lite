# Plan de tests — US-03 : Publier ou refuser une offre soumise
> Validé le 20/12/2026. Sources : specification.md (critères), sprints/US-03/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| P1 | Le responsable voit les offres soumises de sa filière | EF-04, CA-1 | application, web |
| P2 | Publier : SOUMISE → PUBLIEE | CA-1, RG-01 | domaine, application |
| P3 | Refuser avec motif : SOUMISE → BROUILLON, motif conservé | CA-2, Q-12 | domaine, application |
| P4 | Un refus sans motif, ou de plus de 500 caractères, est rejeté avec un message | CA-2, Q-16 | domaine, web |
| P5 | Aucune action sur une offre non soumise | CA-3, RG-01 | domaine |
| P6 | Ni autre filière, ni autre rôle, ni visiteur | CA-3, EF-02, ENF-01 | config, application |
| P7 | Chaque changement est historisé, dans la même transaction | RG-02 | application |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Transitions et motif dans `Offre` | JUnit 5 | aucune |
| Intégration | Service, contrôleur, droits, persistance | Spring Boot Test, MockMvc, Spring Security Test, Mockito | H2 en mémoire |
| Bout en bout | sans objet | — | — |
| Architecture | R1 à R6 existantes | ArchUnit | aucune |

## 3. Liste des tests
Comportement web vérifié par les tests :
- **Succès :** redirection vers la liste, avec une confirmation.
- **Offre non soumise :** redirection vers le détail, avec un message.
- **Motif invalide :** le détail est réaffiché avec l'erreur.
- **Identifiant inconnu :** 404.

### Unitaires : `domaine/OffreValidationTest`
| ID | Méthode | Scénario | Relié à |
|---|---|---|---|
| T-US03-01 | `publieUneOffreSoumise` | offre SOUMISE, publier → PUBLIEE | CA-1 |
| T-US03-02 | `rameneEnBrouillonUneOffreRefusee` | offre SOUMISE, refuser avec motif → BROUILLON | CA-2 |
| T-US03-03 | `refuseDePublierUneOffreNonSoumise` | BROUILLON, PUBLIEE, POURVUE → exception, statut inchangé | CA-3, RG-01 |
| T-US03-04 | `refuseDeRefuserUneOffreNonSoumise` | mêmes statuts → exception, statut inchangé | CA-3, RG-01 |
| T-US03-05 | `exigeUnMotif` | motif nul, vide ou fait d'espaces → exception, reste SOUMISE | CA-2 |
| T-US03-06 | `limiteLeMotifA500Caracteres` | 500 acceptés, 501 rejetés | Q-16 |

### Intégration, service
| ID | Classe et méthode | Scénario | Relié à |
|---|---|---|---|
| T-US03-07 | `ServiceValidationOffreTest.listeLesSeulesOffresSoumisesDeSaFiliere` | `resp.gi` obtient O2 seule, `resp.gind` aucune | CA-1, EF-02 |
| T-US03-08 | `ServiceValidationOffreTest.historiseLaPublication` | publier O2 → une entrée : SOUMISE → PUBLIEE, `resp.gi`, date, sans motif | CA-1, RG-02 |
| T-US03-09 | `ServiceValidationOffreTest.historiseLeRefusAvecSonMotif` | refuser O2 → une entrée : SOUMISE → BROUILLON, auteur, date, motif | CA-2, RG-02 |
| T-US03-10 | `ValidationOffreAtomiciteTest.annuleLeChangementSiLHistoriqueEchoue` | l'écriture de l'historique échoue → O2 reste SOUMISE | RG-02 |

### Intégration, web : `web/ValidationOffreControllerTest`
| ID | Méthode | Scénario | Relié à |
|---|---|---|---|
| T-US03-11 | `afficheLesOffresAValider` | lien sur l'accueil ; la liste montre O2 et pas les autres | CA-1 |
| T-US03-12 | `signaleUneListeVide` | `resp.gind` voit un message « aucune offre » | EF-04 |
| T-US03-13 | `proposeLesActionsSurUneOffreSoumise` | détail d'O2 avec « Publier » et le formulaire de refus | CA-1, CA-2 |
| T-US03-14 | `afficheUneOffreNonSoumiseEnLectureSeule` | détail d'O3 sans aucun bouton d'action | CA-3 |
| T-US03-15 | `publieDepuisLeFormulaire` | POST publication d'O2 → confirmation, PUBLIEE | CA-1 |
| T-US03-16 | `refuseDepuisLeFormulaire` | POST refus avec motif → confirmation, BROUILLON | CA-2 |
| T-US03-17 | `rejetteUnRefusSansMotif` | message, reste SOUMISE, aucun historique | CA-2 |
| T-US03-18 | `rejetteUnMotifTropLong` | 501 caractères → message, rien ne change | Q-16 |
| T-US03-19 | `compteUnRetourALaLignePourUnCaractere` | 500 caractères avec des retours `CRLF` → accepté | Q-16 |
| T-US03-20 | `refuseLesActionsSurUneOffreNonSoumise` | O1, O3, O5, publication et refus → message, rien ne change | CA-3, RG-01 |
| T-US03-21 | `repond404PourUneOffreInconnue` | identifiant inexistant → 404 | CA-3 |

### Intégration, droits et conflit
| ID | Classe et méthode | Scénario | Relié à |
|---|---|---|---|
| T-US03-22 | `ValidationOffreAccesTest.redirigeUnVisiteur` | 4 routes → connexion, rien ne change | CA-3 |
| T-US03-23 | `ValidationOffreAccesTest.refuseLesAutresRoles` | `etu.gi1`, `tuteur.atlas`, 4 routes → 403, rien ne change | CA-3, EF-02 |
| T-US03-24 | `ValidationOffreAccesTest.refuseUneAutreFiliere` | `resp.gind` sur O2, lecture et actions → 403, rien n'est affiché | CA-3, ENF-01 |
| T-US03-25 | `ValidationOffreAccesTest.verifieLaFiliereAvantLeStatut` | `resp.gind` sur O3 → 403, et non le message de statut | CA-3 |
| T-US03-26 | `ValidationOffreAccesTest.refuseUnEnvoiSansJetonCsrf` | POST sans jeton → 403, rien ne change | ENF-01 |
| T-US03-27 | `ValidationOffreConflitTest.signaleUneModificationSimultanee` | le service simulé lève un conflit de version → message en français | plan.md §5 |

**Architecture :** les 6 tests d'`ArchitectureTest` doivent continuer à passer. Aucun nouveau paquet, donc aucune nouvelle règle.

## 4. Données de test
- **Intégration :** les données de démonstration (O1, O2, O3, O5 et les comptes), chargées dans H2 en mémoire. Chaque test est annulé par `@Transactional`.
- **T-US03-10 :** sans transaction de test, pour observer la vraie annulation.
- **Unitaires :** chaque test crée son offre et fixe son statut avec `ReflectionTestUtils`, sans ajouter de constructeur au code de production.

## 5. Tests de bout en bout
Sans objet pour cette story.

## 6. Non testé automatiquement
- **Navigation au clavier (ENF-04) et rendu visuel :** vérification manuelle avec `resp.gi`.
- **Deux actions réellement simultanées :** T-US03-27 vérifie seulement le message ; le rejet lui-même repose sur `@Version`.

## Écart avec le plan d'implémentation (à reprendre dans le bilan)
`FormulaireRefus` convertit les `CRLF` en un seul caractère avant le contrôle des 500 caractères (T-US03-19). `plan.md` ne le prévoyait pas et n'est pas modifié. Sans cette conversion, un motif accepté par le navigateur pourrait être rejeté par le serveur.
