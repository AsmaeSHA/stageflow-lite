# StageFlow Lite — architecture

Sources : besoin.md, specification.md, donnees.md, projet.md (pile et conventions). Les interprétations Q-1 à Q-17 sont dans projet.md ; Q-18 à Q-20 sont consignées ici (section « Décisions d'architecture »).

## Vue d'ensemble
StageFlow Lite est une application web Spring Boot 3 (Java 21) rendue côté serveur avec Thymeleaf. Le code est organisé en 4 couches (web, application, domaine, persistance) et un paquet de configuration, sous le package racine `ma.ensa.stageflow`. La base est H2 (fichier en développement, mémoire pour les tests).

    web  ──►  application  ──►  domaine
                  │                ▲
                  └──►  persistance┘

    config ──► toutes les couches (personne ne dépend de config)

## Les couches et leurs responsabilités
| Package | Rôle | A le droit d'utiliser | N'a pas le droit de |
|---|---|---|---|
| `ma.ensa.stageflow.web` | Contrôleurs Spring MVC, formulaires (Bean Validation), vues Thymeleaf, traduction des exceptions en messages | application, domaine (énumérations et exceptions seulement, pour l'affichage) | accéder aux repositories, contenir des règles métier ou de droits d'appartenance |
| `ma.ensa.stageflow.application` | Services : un cas d'utilisation par méthode, contrôle d'appartenance, transactions, écriture de l'historique, calcul du tableau de bord, `UserDetailsService` | domaine, persistance | dépendre de web ou de config |
| `ma.ensa.stageflow.domaine` | Entités JPA (`Filiere`, `Entreprise`, `Utilisateur`, `Offre`, `Candidature`, `HistoriqueStatut`), énumérations (`Role`, `StatutOffre`, `StatutCandidature`, `TypeObjet`), règles de transition des deux cycles de vie, invariants, exceptions métier | — (aucune autre couche du projet ; seulement Java et les annotations `jakarta.persistence`) | dépendre de web, application, persistance ou config |
| `ma.ensa.stageflow.persistance` | Repositories Spring Data JPA (requêtes de recherche par mot-clé et lieu, comptages du tableau de bord) | domaine | dépendre de web, application ou config |
| `ma.ensa.stageflow.config` | Configuration Spring Security (`SecurityFilterChain`, `BCryptPasswordEncoder`), chargement des données de démonstration | toutes | être utilisé par une autre couche |

Les noms d'entités, d'attributs et d'énumérations sont ceux de donnees.md.

## Règles de dépendance et tests ArchUnit
| # | Règle | Test ArchUnit (classe `ArchitectureTest`) |
|---|---|---|
| R1 | Le domaine ne dépend d'aucune autre couche du projet (web, application, persistance, config). | `domaineIndependant` |
| R2 | `web` n'accède jamais à `persistance`. | `webSansPersistance` |
| R3 | `application` ne dépend ni de `web` ni de `config`. | `applicationSansWebNiConfig` |
| R4 | `persistance` ne dépend ni de `web`, ni de `application`, ni de `config`. | `persistanceIsolee` |
| R5 | Aucun cycle entre les paquets `web`, `application`, `domaine`, `persistance` et `config`. | `sansCycle` |
| R6 | `domaine`, `application` et `persistance` ne dépendent pas de `config`. | `aucuneCoucheNeDependDeConfig` |

R6 est la règle demandée explicitement ; R1, R3 et R4 la recouvrent déjà en partie, mais elle reste un test à part pour qu'un échec soit lisible. `web` ne doit pas non plus dépendre de `config` : cela est couvert par R5 (aucun cycle, `config` dépendant de `web`) et par la table des couches.

`ArchitectureTest` est créé dès le sprint US-01 (au moins R1, R2 et R5) et complété avec R3, R4 et R6 dans le même sprint. Les tests s'appliquent au package racine `ma.ensa.stageflow`.

## Sécurité et contrôle des droits (EF-01, EF-02, ENF-01)
- Authentification : formulaire de connexion Spring Security ; identifiant et mot de passe ; les mots de passe sont comparés à l'empreinte BCrypt (`Utilisateur.motDePasseHash`). Aucun mot de passe en clair ni secret dans le dépôt. Le `UserDetailsService` est dans `application` ; l'encodeur BCrypt est déclaré dans `config`.
- Contrôle par rôle : dans `config`, `SecurityFilterChain` réserve chaque famille d'URL à un rôle (tuteur : offres de l'entreprise et candidatures reçues ; responsable : validation et tableau de bord ; étudiant : consultation et candidatures). Toute URL non prévue exige une authentification.
- Contrôle d'appartenance (ses propres candidatures, offres de son entreprise, offres et tableau de bord de sa filière) : dans les services de la couche `application`, sur chaque requête et pour chaque lecture ou action. L'utilisateur courant vient de la session, jamais d'un paramètre de formulaire. Le contrôle ne repose pas sur la vue : masquer un bouton ne remplace pas la vérification.
- Réponse en cas d'accès refusé : utilisateur non connecté, redirection vers la page de connexion ; utilisateur connecté sans droit, réponse 403 avec une page de refus explicite en français, sans afficher la ressource (US-01 CA-3 et critères « droits d'accès » des autres stories).

## Transactions et historique
- `@Transactional` : sur les méthodes des services de la couche `application`, une méthode = un cas d'utilisation = une transaction. Jamais dans `web` ni dans `persistance`.
- Les transitions sont validées dans le domaine (méthodes des entités `Offre` et `Candidature`, selon les tableaux de cycle de vie de donnees.md) ; un passage non prévu lève une exception métier.
- Historique (RG-02) : après chaque création ou changement de statut, le service ajoute une entrée `HistoriqueStatut` (objetType, objetId, ancienStatut vide à la création, nouveauStatut, auteur, dateHeure, motif pour un refus d'offre) dans la même transaction. Si le changement échoue, l'entrée n'est pas écrite. Les entrées ne sont jamais modifiées ni supprimées ; il n'existe pas de méthode de modification dans l'application.
- Acceptation d'une candidature (EF-08) : une seule transaction réalisant candidature ACCEPTEE, autres candidatures actives de l'étudiant RETIREE, `postesAttribues` + 1, offre POURVUE si tous les postes sont attribués, une entrée d'historique par changement.
- Verrou optimiste : `Offre.version` (présent dans donnees.md) empêche deux acceptations simultanées du dernier poste ; en cas de conflit, la seconde transaction est annulée et l'étudiant reçoit un message (Q-19).
- Tableau de bord (EF-10) : lecture seule, calculée à chaque affichage par des comptages en base ; rien n'est enregistré (Q-11, Q-20).

## Déroulé d'une action utilisateur
Exemple 1 — un étudiant candidate à une offre (US-05, EF-06) :
1. Le contrôleur de `web` reçoit le formulaire (identifiant de l'offre, lettre de motivation) ; Bean Validation vérifie que la lettre est non vide et au plus 4000 caractères ; en cas d'erreur, le formulaire est réaffiché avec les messages.
2. Le contrôleur appelle `CandidatureService.candidater(...)` de `application` avec l'utilisateur connecté (récupéré de la session).
3. Le service, dans une transaction, charge l'offre et l'étudiant via les repositories, et vérifie : rôle ETUDIANT, offre PUBLIEE de sa filière (RG-03), pas de candidature existante sur cette offre, moins de 5 candidatures actives, aucun stage déjà accepté (Q-10).
4. Les règles de candidature (statut initial SOUMISE) sont portées par le domaine ; le service enregistre la `Candidature` puis l'entrée `HistoriqueStatut` (ancien statut vide → SOUMISE, auteur : l'étudiant).
5. Le contrôleur redirige vers la liste des candidatures de l'étudiant avec un message de confirmation ; si une règle est violée, l'exception métier est traduite en message français sur la page de l'offre.

Exemple 2 — un étudiant accepte une candidature retenue (US-07, EF-08) :
1. Le contrôleur reçoit la demande et appelle `CandidatureService.accepter(idCandidature, utilisateur)`.
2. Le service vérifie que la candidature appartient à l'étudiant et qu'elle est RETENUE, puis que l'offre a un poste disponible (Q-9).
3. Dans la même transaction : candidature ACCEPTEE, autres candidatures actives RETIREE, `postesAttribues` + 1, offre POURVUE si besoin ; une entrée d'historique par changement.
4. En cas de conflit de version sur l'offre, tout est annulé et un message est affiché (Q-19) ; sinon redirection avec confirmation.

## Validation des données et gestion des erreurs
- Contrôles de saisie : Bean Validation dans les formulaires de `web` (champs non vides, longueurs de Q-16, entiers d'au moins 1 pour la durée et le nombre de postes, Q-15). Les mêmes contraintes sont aussi protégées par les attributs de donnees.md côté domaine.
- Règles métier violées (transition interdite, limite de 5 candidatures, offre sans poste, refus sans motif…) : exception métier du domaine ou de `application`, interceptée dans `web`, convertie en message en français affiché dans la vue ; aucune donnée modifiée.
- Accès refusé : voir « Sécurité » (redirection vers la connexion ou 403).
- Erreurs techniques : page d'erreur générique en français, sans trace ni détail interne.

## Stratégie de test par couche
| Couche | Type de test | Outil |
|---|---|---|
| domaine | unitaire (transitions, invariants) | JUnit 5 |
| persistance + application | intégration (services, requêtes, transactions, historique) | JUnit 5, Spring Boot Test |
| web + sécurité | intégration (droits par rôle, appartenance, messages) | MockMvc, Spring Security Test |
| deux parcours principaux : candidater, accepter un stage | bout en bout (classes `*E2ETest`) | Playwright |
| architecture | règles de dépendance R1 à R6 | ArchUnit |

- Chaque test est relié à un critère d'acceptation de specification.md (plan de tests de la story).
- Les tests de bout en bout Playwright ne couvrent que les deux parcours principaux : « candidater » (US-05) et « accepter un stage » (US-07). Les autres stories sont testées aux niveaux unitaire et intégration.
- La couverture de 60 % (ENF-02) est mesurée par JaCoCo sur `application` et `domaine` (Q-3).

## Ajouter une user story
Ordre d'un sprint (AGENTS.md), chaque étape avec sa double validation :
1. Plan d'implémentation de la story.
2. Plan de tests : unitaires, intégration, bout en bout si la story est un des deux parcours, chacun relié à un critère d'acceptation.
3. Tests écrits d'abord : tests unitaires du domaine, puis tests d'intégration (services et MockMvc/Spring Security Test) ; ils échouent au départ.
4. Code qui fait passer les tests, dans cet ordre : domaine → persistance → application → web → vues Thymeleaf. Un test existant n'est jamais modifié pour passer.
5. Exécution des tests ; `ArchitectureTest` (R1 à R6) doit passer.
6. Analyse SonarQube Cloud du nouveau code (quality gate « Sonar way »).
7. Bilan `sprints/US-xx/bilan.md`.

## Décisions d'architecture
| Décision | Raison | Alternative écartée |
|---|---|---|
| Règles de transition et invariants dans le domaine | Testables sans Spring ; comptent dans la couverture de `domaine` (Q-3) | Règles dans les services ou les contrôleurs |
| Droits à deux niveaux : rôle par URL dans `config`, appartenance dans les services | EF-02 et ENF-01 : vérification côté serveur sur chaque requête, indépendante de l'interface | Annotations ou contrôle seulement dans les vues et contrôleurs |
| Historique écrit explicitement par le service, dans la même transaction | L'auteur, le motif et la cohérence avec le changement sont connus du service ; RG-02 | Listener JPA ou trigger (auteur et motif cachés) |
| `HistoriqueStatut` référence son objet par `objetType` + `objetId` | Une seule table pour offres et candidatures, comme dans donnees.md | Deux tables d'historique |
| Verrou optimiste `Offre.version` (attribut présent dans donnees.md) | Empêche deux acceptations simultanées du dernier poste (EF-08) | Verrou pessimiste ; pas de verrou |
| Pas de couche DTO séparée ; formulaires dans `web` | Application courte ; aucune entité JPA modifiée directement par un formulaire | DTO partout |
| Aucune nouvelle dépendance | Tout est déjà annoncé dans projet.md | — |
| Q-18 (interprétation retenue) : accès à une ressource existante mais interdite → 403 avec message de refus explicite | Les critères « droits d'accès » demandent un refus explicite | 404 qui masque l'existence de la ressource |
| Q-19 (interprétation retenue) : deux acceptations simultanées du dernier poste → la seconde est refusée avec un message en français, sans changement de données | Cohérent avec Q-9 ; garanti par le verrou optimiste | Attribuer plus de postes que prévu |
| Q-20 (interprétation retenue) : tableau de bord calculé en temps réel, sans cache ni valeur enregistrée | Cohérent avec Q-11 ; évite des valeurs périmées | Cache ou table de statistiques |

Questions Q-18 à Q-20 : le client n'a pas répondu ; ces lignes sont des interprétations retenues par l'équipe, à remplacer par ses réponses. Elles ne sont pas reportées dans projet.md.

## Points ouverts
- Aucune contradiction détectée avec besoin.md, specification.md, donnees.md et projet.md.
- Les versions d'ArchUnit et de Playwright restent à figer au sprint US-01 (projet.md).
