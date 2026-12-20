# Plan de tests — US-02 : Créer, modifier et soumettre une offre
> Validé le 20/12/2026 (avec modifications). Sources : specification.md (critères), sprints/US-02/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver

| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| E1 | Une offre créée est en BROUILLON, avec `postesAttribues` à 0 et l'entreprise du tuteur | CA-1, donnees.md | domaine, application |
| E2 | Les contraintes des champs sont respectées : titre ≤ 150, description ≤ 4000, lieu ≤ 100, durée et postes ≥ 1, filière obligatoire et existante | CA-1, Q-15, Q-16 | domaine, application, web |
| E3 | Un brouillon est modifiable (6 champs) | CA-1, Q-8 | domaine, application |
| E4 | Une soumission fait passer BROUILLON → SOUMISE, et l'offre n'est plus modifiable | CA-2, RG-01 | domaine |
| E5 | La création et la soumission sont historisées (auteur, date, ancien et nouveau statut) | CA-2, RG-02, Q-14 | application |
| E6 | Une offre hors brouillon ne peut être ni modifiée ni soumise | CA-3, RG-01 | domaine, web |
| E7 | Une offre d'une autre entreprise ne peut être ni consultée, ni modifiée, ni soumise | CA-3, EF-02 | application, config |
| E8 | Seul un tuteur accède à ces écrans ; un visiteur est redirigé vers la connexion | EF-02, US-01 CA-3 | config |
| E9 | L'entreprise vient de la session, jamais du formulaire | EF-02, ENF-01 | application, web |
| E10 | Une offre inexistante est signalée par un 404 avec un message en français | plan.md | application, web |
| E11 | La liste ne contient que les offres de l'entreprise ; le dernier motif de refus est exposé | EF-02, Q-13 | application |
| E12 | Les règles de dépendance R1 à R6 restent respectées | architecture.md | architecture |

## 2. Stratégie par type de test

| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Fabrique, modification, soumission et contraintes de `Offre` | JUnit 5 | Aucune |
| Intégration (services) | `OffreService` : appartenance, historique, liste, motif | Spring Boot Test (`@Transactional`) | H2 en mémoire avec données de démonstration, annulée après chaque test |
| Intégration (web et sécurité) | Droits par rôle et par entreprise, formulaires, messages, CSRF | MockMvc, Spring Security Test | Idem |
| Bout en bout | Sans objet pour cette story | — | — |
| Architecture | Règles R1 à R6 | ArchUnit (`ArchitectureTest` existant) | Aucune |

## 3. Liste des tests

### Unitaires — `domaine/OffreTest`

| ID | Scénario | Relié à |
|---|---|---|
| T-US02-01 `creeUneOffreEnBrouillon` | Étant donné des champs valides, quand on appelle `Offre.creer`, alors le statut est BROUILLON, `postesAttribues` vaut 0 et l'entreprise est celle fournie | CA-1 |
| T-US02-02 `refuseUneOffreAuxChampsInvalides` (paramétré) | Étant donné un titre vide ou de 151 caractères, une description vide ou de 4001, un lieu vide ou de 101, une durée ou des postes à 0, ou une filière ou entreprise absente, quand on crée, alors `RegleMetierException` | CA-1, Q-15, Q-16 |
| T-US02-03 `modifieLesSixChampsDUnBrouillon` | Étant donné un brouillon, quand on le modifie, alors les 6 champs changent ; l'entreprise, le statut et `postesAttribues` restent inchangés | CA-1, Q-8 |
| T-US02-04 `refuseUneModificationAuxChampsInvalides` | Étant donné un brouillon, quand on le modifie avec des valeurs invalides, alors `RegleMetierException` et aucun champ ne change | CA-1, donnees.md |
| T-US02-05 `soumetUnBrouillon` | Étant donné un brouillon, quand on le soumet, alors le statut est SOUMISE | CA-2, RG-01 |
| T-US02-06 `refuseLaModificationHorsBrouillon` (SOUMISE, PUBLIEE, POURVUE) | Étant donné une offre hors brouillon, quand on la modifie, alors `RegleMetierException` et l'offre est inchangée | CA-2, CA-3, RG-01 |
| T-US02-07 `refuseLaSoumissionHorsBrouillon` (SOUMISE, PUBLIEE, POURVUE) | Étant donné une offre hors brouillon, quand on la soumet, alors `RegleMetierException` et le statut est inchangé | CA-3, RG-01 |

### Intégration des services — `application/OffreServiceTest`

| ID | Scénario | Relié à |
|---|---|---|
| T-US02-08 `creeUnBrouillonPourLEntrepriseDuTuteur` | Étant donné `tuteur.atlas`, quand il crée une offre, alors elle est enregistrée en BROUILLON, rattachée à Atlas | CA-1, EF-02 |
| T-US02-09 `historiseLaCreation` | Étant donné une création, alors une seule entrée OFFRE existe : ancien statut vide, nouveau BROUILLON, auteur le tuteur, date non nulle, motif vide | CA-1, RG-02, Q-14 |
| T-US02-10 `modifieUnBrouillonSansNouvelleEntree` | Étant donné un brouillon d'Atlas (O1), quand le tuteur le modifie, alors les champs changent et l'historique garde le même nombre d'entrées | CA-1, RG-02 |
| T-US02-11 `soumetEtHistorise` | Étant donné un brouillon d'Atlas, quand le tuteur le soumet, alors le statut est SOUMISE et une entrée BROUILLON → SOUMISE (auteur, date) est ajoutée | CA-2, RG-02 |
| T-US02-12 `refuseLaSoumissionDUneOffreNonBrouillon` (O2, O3) | Étant donné une offre d'Atlas hors brouillon, quand on la soumet, alors `RegleMetierException`, statut inchangé et aucune entrée ajoutée | CA-3, RG-01, RG-02 |
| T-US02-13 `refuseLaModificationDUneOffreNonBrouillon` (O2, O3) | Idem pour la modification | CA-3, RG-01 |
| T-US02-14 `refuseLAccesAUneOffreDUneAutreEntreprise` (consulter, modifier, soumettre) | Étant donné `tuteur.rif` et O1 (Atlas), alors `AccessDeniedException` ; rien n'est modifié ni historisé | CA-3, EF-02 |
| T-US02-15 `signaleUneOffreIntrouvable` (consulter, modifier, soumettre) | Étant donné un id inexistant, alors `OffreIntrouvableException` | plan.md (E10) |
| T-US02-16 `listeSeulementLesOffresDeSonEntreprise` | Étant donné `tuteur.atlas`, la liste contient O1, O2, O3, O7 et O9, et aucune offre de Rif | EF-02 |
| T-US02-17 `exposeLeDernierMotifDeRefus` | Étant donné O1 (déjà refusée) puis un second refus ajouté par le test, alors la vue expose le plus récent ; une offre jamais refusée a un motif vide | Q-13 |
| T-US02-18 `proposeLesFilieres` | Alors `filieresDisponibles()` contient GI et GIND | CA-1 |
| T-US02-19 `refuseUneFiliereInexistante` | Étant donné un id de filière inexistant, quand on crée, alors `RegleMetierException` et rien n'est enregistré | CA-1, donnees.md |

### Intégration web et sécurité — `web/OffreControllerTest`

| ID | Scénario | Relié à |
|---|---|---|
| T-US02-20 `afficheLaListeDeSesOffres` | Étant donné `tuteur.atlas`, GET `/tuteur/offres` renvoie 200 avec « Refonte d'un intranet » et sans « Optimisation d'un atelier » (Rif) | CA-1, EF-02 |
| T-US02-21 `creeUneOffreEtRedirige` | Quand il envoie le formulaire valide (avec jeton CSRF), alors redirection vers le détail ; l'offre existe en BROUILLON | CA-1 |
| T-US02-22 `ignoreUneEntrepriseForgee` | Étant donné un champ `entrepriseId` de Rif ajouté à la requête de `tuteur.atlas`, alors l'offre est rattachée à Atlas | EF-02, ENF-01 |
| T-US02-23 `reafficheLeFormulaireInvalide` (paramétré : titre vide ou trop long, description trop longue, lieu trop long, durée 0, postes 0, filière absente) | Alors 200, messages d'erreur en français, aucune offre créée | CA-1, Q-15, Q-16 |
| T-US02-24 `modifieUnBrouillonParLeFormulaire` | Quand il ouvre le formulaire de O1 (champs préremplis) puis l'envoie, alors les valeurs changent | CA-1 |
| T-US02-25 `soumetParPostEtAfficheLeNouveauStatut` | Quand il soumet O1, alors redirection ; le détail affiche « soumise » | CA-2 |
| T-US02-26 `masqueLesActionsHorsBrouillon` | Le détail de O2 n'a ni bouton « Soumettre » ni lien « Modifier » ; celui de O1 les a | CA-2, CA-3 |
| T-US02-27 `afficheUnMessageSiModificationHorsBrouillon` | POST modifier sur O2 → **200**, page réaffichée avec un message en français ; offre inchangée | CA-3 |
| T-US02-28 `afficheUnMessageSiSoumissionHorsBrouillon` | POST soumettre sur O2 → **200**, page réaffichée avec un message en français ; statut inchangé | CA-3 |
| T-US02-29 `refuseUneAutreEntreprise` (GET détail, GET formulaire, POST modifier, POST soumettre avec `tuteur.rif` sur O1) | 403, `forwardedUrl("/acces-refuse")`, rien de l'offre affiché, offre inchangée | CA-3, EF-02 |
| T-US02-30 `refuseUnAutreRole` (`etu.gi1` et `resp.gi` sur GET et POST `/tuteur/offres…`) | 403, page de refus, rien créé ni modifié | EF-02, US-01 CA-3 |
| T-US02-31 `redirigeUnVisiteurVersLaConnexion` | Redirection vers `/connexion`, corps vide | EF-02 |
| T-US02-32 `refuseUnPostSansJeton` | POST soumettre sans jeton CSRF → 403, offre inchangée | ENF-01 |
| T-US02-33 `afficheUn404SiOffreInexistante` | GET détail d'un id inexistant → **404** avec un message en français, sans trace technique (comme `OffreIntrouvableException` dans US-03) | plan.md (E10) |
| T-US02-34 `afficheLeLienMesOffresSurLAccueil` | L'accueil du tuteur contient le lien vers `/tuteur/offres` | plan.md |

### Architecture

| ID | Scénario | Relié à |
|---|---|---|
| T-US02-35 `ArchitectureTest` existant (R1 à R6) | Doit continuer à passer (par exemple `OffreController` n'accède pas aux repositories). Aucun nouveau paquet : pas de nouvelle règle | E12, architecture.md |

**Total : 35 tests** — 7 unitaires, 12 d'intégration des services, 15 d'intégration web et sécurité, 1 d'architecture existant. Plusieurs tests sont paramétrés.

## 4. Données de test

- Aucun test ne dépend de l'ordre d'exécution.
- Les classes d'intégration sont `@Transactional` : tout est annulé après chaque test. La base est la H2 en mémoire de `src/test/resources/application.properties`, avec les données de démonstration chargées au démarrage.
- Les tests de service et de web prennent les comptes de démonstration : `tuteur.atlas`, `tuteur.rif`, `etu.gi1`, `resp.gi`.
- Les offres utilisées sont celles de la démonstration : O1 (brouillon d'Atlas, déjà refusée une fois), O2 (soumise), O3 (publiée), O5 (pourvue, Rif) ; les autres appartiennent à Rif ou à Atlas selon `donnees.md`.
- Chaque test qui a besoin d'un brouillon propre le crée lui-même par `OffreService.creer`.
- Les tests unitaires du domaine construisent leurs objets en mémoire, sans Spring ni base. Pour obtenir une offre PUBLIEE ou POURVUE sans setter, ils posent le statut par `ReflectionTestUtils`, car aucune transition d'US-02 n'y mène.
- T-US02-17 ajoute lui-même une seconde entrée de refus dans l'historique pour vérifier que le motif le plus récent est exposé.

## 5. Tests de bout en bout

Sans objet pour cette story : US-02 n'est ni « candidater » ni « accepter un stage ».

## 6. Ce qui n'est pas testé automatiquement, et pourquoi

- **Mise en forme (CSS) et usage au clavier (ENF-04).** Vérification manuelle : créer, modifier et soumettre une offre avec `tuteur.atlas` en n'utilisant que le clavier.
- **Atomicité** de « changement de statut + historique » : elle repose sur `@Transactional` ; la provoquer demanderait de simuler une panne de base, ce qui est disproportionné.
- **Concurrence** (verrou `version`) : elle concerne l'acceptation (US-07), pas cette story.
- **Parcours Playwright** : hors périmètre.
- **Couverture :** au moins 60 % sur `domaine` et `application` (ENF-02), mesurée par JaCoCo à l'exécution des tests.

## Décisions prises à la validation

1. Une filière inexistante lève `RegleMetierException` (T-US02-19).
2. Règle métier violée (T-US02-27 et T-US02-28) : 200, page réaffichée avec le message en français. Offre inexistante (T-US02-33) : 404 avec un message en français, comme `OffreIntrouvableException` dans US-03.
3. Couverture visée : au moins 60 % sur `domaine` et `application`, mesurée à l'exécution des tests.
