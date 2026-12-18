# StageFlow Lite — projet

## Le projet en deux lignes

StageFlow Lite est une application web qui centralise la publication des offres de stage et le suivi des candidatures jusqu'à l'attribution des postes. Elle s'adresse aux étudiants (candidater, accepter un stage), aux tuteurs entreprise (publier des offres, traiter les candidatures) et aux responsables de filière (valider les offres, suivre les indicateurs).

## Équipe et outils

- Équipe : Asmae (AS), Hasnae (HA), Ikram (IK), Chaymae (CH)
- Assistant de code : Claude Code (CLI, version 2.1.352), via fcc-claude
- Modèle de langage : Claude Opus 5.5 (claude-opus-5-5), Anthropic — identique pour les approches A et B

## Pile technique et versions

| Élément | Choix | Version |
|---|---|---|
| Langage | Java | 21 |
| Framework | Spring Boot (Web, Security, Data JPA, Thymeleaf, Validation) | 3.x |
| Base de données | H2 fichier en développement (`jdbc:h2:file:./data/stageflow`) ; H2 mémoire en test (`jdbc:h2:mem:testdb`) | |
| Build | Maven via le wrapper (mvnw) | |
| Tests | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test, ArchUnit, Playwright for Java | |
| Couverture | JaCoCo | |
| Qualité | SonarCloud (ou SonarQube local Docker selon le cours), jeton dans `SONAR_TOKEN` | |

## Dépendances prévues

| Dépendance Maven | Raison |
|---|---|
| `spring-boot-starter-web` | Interface web rendue côté serveur (besoin §6) |
| `spring-boot-starter-security` | Connexion (EF-01), vérification des droits côté serveur sur chaque requête (ENF-01) ; fournit aussi BCrypt |
| `spring-boot-starter-data-jpa` | Persistance des entités (besoin §6) |
| `spring-boot-starter-thymeleaf` | Interface web côté serveur (besoin §6), en français (ENF-04) |
| `spring-boot-starter-validation` | Validation des formulaires (offres, candidatures) |
| `com.h2database:h2` | Base de données de développement et de test (besoin §6) |
| `org.postgresql:postgresql` | PostgreSQL facultatif (besoin §6) — à n'ajouter que si utilisé |
| `spring-boot-starter-test` (test) | JUnit 5, Spring Boot Test, MockMvc |
| `spring-security-test` (test) | Tests des règles d'accès (EF-02) |
| `com.tngtech.archunit:archunit-junit5` (test) | Vérification des règles de dépendance entre couches (architecture.md) |
| `com.microsoft.playwright:playwright` (test) | Tests de bout en bout (ENF-04 : interface utilisable au clavier) |
| `org.jacoco:jacoco-maven-plugin` | Couverture des tests (ENF-02 : au moins 60 % sur la logique métier) |
| `org.sonarsource.scanner.maven:sonar-maven-plugin` | Analyse SonarQube / SonarCloud (ENF-02) |

Toute dépendance ajoutée plus tard doit être annoncée dans un plan validé.

## Conventions

- Package racine : `ma.ensa.stageflow`, sous-packages `web`, `application`, `domaine`, `persistance` (noms des couches conservés tels quels, voir architecture.md)
- Classes en PascalCase, méthodes et variables en camelCase, constantes en UPPER_SNAKE_CASE
- Identifiants de code en **anglais**, appliqué partout ; interface utilisateur en français (ENF-04)
- Branches : `us-xx` par sprint, fusionnée dans `main` après ACCEPTÉ
- Commits préfixés `[agent]` ou `[manuel]`

## Commandes exactes

| Action | Commande |
|---|---|
| Lancer l'application (avec données de démo) | `./mvnw spring-boot:run` |
| Lancer les tests | `./mvnw test` |
| Tests + couverture | `./mvnw verify` |
| Analyse SonarQube | `./mvnw sonar:sonar` (jeton lu dans la variable d'environnement `SONAR_TOKEN`, jamais versionné) |
| Tests de bout en bout | `./mvnw test -Dgroups=e2e` (Playwright for Java, tagué `e2e`) |

## Sécurité et secrets

- Mots de passe stockés hachés (BCrypt, fourni par spring-boot-starter-security) ; aucun mot de passe en clair ni secret dans le dépôt (ENF-01)
- Comptes de démonstration fictifs (EF-01) créés automatiquement au démarrage par un `DataInitializer` (`ApplicationRunner`) utilisant `PasswordEncoder` ; seuls des hash BCrypt figurent dans le code, jamais de mot de passe en clair
- Le jeton SonarQube est une variable d'environnement (`SONAR_TOKEN`), jamais un fichier versionné

## Définition de « terminé » (pour une user story)

- Chaque étape du sprint a été validée puis acceptée (validations.md)
- Les tests de la story passent, ainsi que la règle ArchUnit
- La quality gate SonarQube passe sur le nouveau code
- Le bilan `sprints/US-xx/bilan.md` est rédigé

## Réponses du client

| # | Question | Réponse du client (ou interprétation retenue, signalée comme telle) | Date |
|---|---|---|---|
| Q-1 | H2 en fichier ou en mémoire ? | H2 fichier (`jdbc:h2:file:./data/stageflow`) pour l'application ; H2 mémoire (`jdbc:h2:mem:testdb`) pour le profil test afin d'isoler les tests. | 2026-12-18 |
| Q-2 | SonarQube local (Docker) ou SonarCloud ? | SonarCloud (ou SonarQube local Docker selon le cours), `SONAR_TOKEN` en variable d'environnement uniquement. | 2026-12-18 |
| Q-3 | Identifiants de code en français ou en anglais ? | Anglais ; interface utilisateur en français ; noms des 4 couches (`web`, `application`, `domaine`, `persistance`) conservés tels quels pour rester aligné avec architecture.md. | 2026-12-18 |
| Q-4 | Comptes de démonstration créés automatiquement ? | Oui : `DataInitializer` (`ApplicationRunner`) avec `PasswordEncoder` (BCrypt), ou hash BCrypt uniquement — aucun mot de passe en clair dans le dépôt (ENF-01). | 2026-12-18 |
