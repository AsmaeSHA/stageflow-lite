# StageFlow Lite — architecture

## Vue d'ensemble

Application web Spring Boot rendue côté serveur (Thymeleaf, interface en français), avec 4 couches (web, application, domaine, persistance) sur base H2 en développement.

```
web  ──►  application  ──►  domaine
              │                ▲
              └──►  persistance┘
```

## Les couches et leurs responsabilités

| Package | Rôle | A le droit d'utiliser | N'a pas le droit de |
|---|---|---|---|
| `ma.ensa.stageflow.web` | Contrôleurs Spring MVC, formulaires, vues Thymeleaf | `application`, (DTO / formulaires) | accéder aux repositories, contenir des règles métier |
| `ma.ensa.stageflow.application` | Services : cas d'utilisation, contrôle des droits, transactions, historique | `domaine`, `persistance` | dépendre de `web` |
| `ma.ensa.stageflow.domaine` | Entités JPA, énumérations, règles métier (transitions de statut, invariants) | — (aucune autre couche du projet) | dépendre de `web`, `application`, `persistance` |
| `ma.ensa.stageflow.persistance` | Repositories Spring Data JPA | `domaine` | dépendre de `web`, `application` |
| `ma.ensa.stageflow.config` | Configuration (Spring Security, données de démo) | toutes les couches | — |

Règle ArchUnit additionnelle : aucune des couches `web`, `application`, `domaine` et `persistance` ne doit dépendre de `config` (évite tout cycle entre paquets).

## Règles de dépendance et tests ArchUnit

| # | Règle | Test ArchUnit |
|---|---|---|
| R1 | `domaine` ne dépend d'aucune autre couche du projet | `ArchitectureTest` |
| R2 | `web` n'accède jamais à `persistance` (ni aux repositories) | `ArchitectureTest` |
| R3 | Pas de cycle entre les paquets ; aucune des couches `web`, `application`, `domaine`, `persistance` ne dépend de `config` | `ArchitectureTest` |

Au moins une règle est traduite en test ArchUnit dès le premier sprint.

## Sécurité et contrôle des droits (EF-01, EF-02, ENF-01)

- Authentification : formulaire Spring Security, mots de passe hachés BCrypt (jamais en clair, ENF-01)
- Contrôle par rôle : configuration des URL et annotations Spring Security (`@PreAuthorize` ou équivalent)
- Contrôle d'appartenance (ses propres candidatures, offres de son entreprise, offres de sa filière) : vérifications manuelles dans les services de la couche `application`, sur chaque requête (EF-02)
- Réponse en cas d'accès refusé : une exception est levée et traduite en HTTP 403 (EF-02, vérifiable par les tests MockMvc)

## Transactions et historique

- `@Transactional` : dans les services de la couche `application` (sur les cas d'utilisation qui modifient le domaine)
- Historique (RG-02) : chaque changement de statut d'une offre ou d'une candidature crée une entrée `HistoriqueStatut` (objet concerné, ancien statut, nouveau statut, auteur, date/heure), enregistrée dans le service qui effectue le changement ; la création d'un objet (offre en brouillon, candidature en soumise) ne génère pas d'entrée d'historique

## Déroulé d'une action utilisateur

Exemple : un étudiant candidate à une offre.

1. Le contrôleur `web` reçoit le formulaire de candidature (offre, lettre de motivation).
2. Le service `application` vérifie les droits (l'étudiant est connecté, l'offre est publiée et de sa filière, RG-03) et les règles métier (une seule candidature par offre, au plus 5 candidatures actives — EF-06).
3. Le domaine vérifie les invariants (donnees.md) et la persistance enregistre la candidature en statut `SOUMISE`.
4. L'action de création ne génère pas d'entrée d'historique (RG-02, donnees.md) ; seule un changement ultérieur de statut (ex. `SOUMISE → EN_ETUDE`) serait historisé.
5. La vue renvoie le résultat à l'étudiant (confirmation ou message d'erreur en français).

## Validation des données et gestion des erreurs

- Contrôles de saisie : Bean Validation dans les formulaires
- Règles métier violées : exception métier → message en français dans la vue
- Erreurs techniques : page d'erreur générique

## Stratégie de test par couche

| Couche | Type de test | Outil |
|---|---|---|
| domaine | unitaire | JUnit 5 |
| application | unitaire / intégration | JUnit 5, Spring Boot Test |
| web + sécurité | intégration | MockMvc, Spring Security Test (y compris le HTTP 403 pour EF-02) |
| parcours candidater et accepter | bout en bout | Playwright |
| architecture | règles de dépendance | ArchUnit |

## Ajouter une user story

1. Ordre de création : `domaine` → `persistance` → `application` → `web` → vue
2. Ajouter ou adapter le test ArchUnit si une nouvelle règle de dépendance apparaît

## Décisions d'architecture

| Décision | Raison | Alternative écartée |
|---|---|---|
| H2 fichier en développement, H2 mémoire en test | besoin §6 (H2 en développement), isolation des tests | — |
| Spring Security côté serveur, pas de framework client JS | besoin §6 (Spring Security, rendu côté serveur Thymeleaf) | SPA React/Vue |
| Entités JPA dans `domaine` | conforme au modèle `architecture.md` et à `donnees.md` | entités métier séparées des entités JPA |
| BCrypt via spring-boot-starter-security (pas de dépendance séparée) | besoin §6 + ENF-01, BCrypt fourni par Spring Security | dépendance `bcrypt` séparée |

## Checklist

- [x] Les 4 couches du sujet (web, application, domaine, persistance) sont décrites avec leur rôle
- [x] Les règles de dépendance sont explicites et au moins une est traduite en test ArchUnit (R1, R2, R3 dans `ArchitectureTest`)
- [x] Les droits sont vérifiés côté serveur, sur chaque requête, dans la couche `application` ; accès refusé → HTTP 403
- [x] L'historisation RG-02 a une place claire (services `application`, création non historisée)
- [x] Cohérent avec `donnees.md` (mêmes entités, mêmes noms : Utilisateur, Filiere, Entreprise, Offre, Candidature, HistoriqueStatut)

## Questions au client (Q-13 à Q-15, numérotation poursuivie depuis donnees.md)

| # | Question | Interprétation retenue par défaut (en attente de réponse du client) |
|---|---|---|
| Q-13 | Le contrôle d'appartenance (offres de son entreprise, candidatures propres, offres de sa filière) est-il implémenté par des annotations Spring Security ou par des vérifications manuelles dans les services ? | Vérifications manuelles dans les services de `application`, sur chaque requête ; accès refusé → HTTP 403. |
| Q-14 | La couche `config` doit-elle faire l'objet d'une règle ArchUnit explicite ? | Oui : aucune des couches `web`, `application`, `domaine`, `persistance` ne doit dépendre de `config` (R3). |
| Q-15 | Les entités JPA vivent-elles dans `domaine` ou dans `persistance` ? | Dans `domaine`, comme le modèle ; `persistance` contient uniquement les repositories. |

Les réponses du client aux questions Q-n seront consignées dans la section « Réponses du client » de `projet.md` (jamais dans `besoin.md`).
