# StageFlow Lite — projet

## Le projet en deux lignes
StageFlow Lite centralise la publication des offres de stage de l'établissement et le suivi des candidatures, jusqu'à l'attribution des postes (besoin.md §1).
Il s'adresse à trois acteurs : l'étudiant, le tuteur entreprise et le responsable de filière (besoin.md §2).

## Équipe et outils
- Équipe : Asmae (AS), Hasnae (HA), Ikram (IK), Chaymae (CH)
- Rôles dans l'approche B : pilotes AS et HA ; validatrices IK et CH
- Assistant de code : Claude Code 2.1.353 (Asmae) et 2.1.351 (Hasnae), effort Medium
- Modèle de langage : Claude Sonnet 5.5 (`claude-sonnet-5-5`), Anthropic — identique pour les approches A et B

## Pile technique et versions
| Élément | Choix | Version |
|---|---|---|
| Langage | Java | 21 |
| Framework | Spring Boot (Web, Security, Data JPA, Thymeleaf, Validation) | 3.5.16 (3.x ; voir la remarque ci-dessous) |
| Base de données | H2 : fichier en développement (`jdbc:h2:file:./data/stageflow`), mémoire pour les tests. PostgreSQL facultatif, non livré | version gérée par Spring Boot |
| Build | Maven via le wrapper (mvnw) | Maven 3.9.16, Maven Wrapper 3.3.4 |
| Tests | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test, ArchUnit, Playwright for Java | versions gérées par Spring Boot, sauf ArchUnit 1.5.1 et Playwright 1.66.1 |
| Couverture | JaCoCo | 0.8.16 |
| Qualité | SonarQube Cloud (organisation `asmaesha`, projet `AsmaeSHA_stageflow-lite`) | service en ligne ; `sonar-maven-plugin` 5.9.0.7382 |

Remarque : le support libre de Spring Boot 3.5 a pris fin le 30 juin 2026 ; 3.5.16 est sa dernière version libre et ne recevra plus de correctifs gratuits. La version est conservée car le projet impose Spring Boot 3.x.

## Dépendances prévues
| Dépendance | Raison |
|---|---|
| `spring-boot-starter-web` | Contrôleurs MVC et serveur web |
| `spring-boot-starter-thymeleaf` | Interface rendue côté serveur (besoin.md §6) |
| `spring-boot-starter-security` | Authentification, autorisations, `BCryptPasswordEncoder` (EF-01, EF-02, ENF-01) |
| `spring-boot-starter-data-jpa` | Persistance (besoin.md §6) |
| `spring-boot-starter-validation` | Validation des formulaires |
| `h2` | Base de développement et de test |
| `spring-boot-starter-test` | JUnit 5, Spring Boot Test, MockMvc |
| `spring-security-test` | Tests des droits d'accès (EF-02) |
| `archunit-junit5` | Règles de dépendance entre couches (architecture.md) |
| `playwright` | Tests de bout en bout |
| `jacoco-maven-plugin` | Mesure de la couverture (ENF-02) |
| `sonar-maven-plugin` | Analyse SonarQube Cloud |

Aucune bibliothèque BCrypt séparée : Spring Security fournit déjà `BCryptPasswordEncoder`.
Toute dépendance ajoutée plus tard doit être annoncée dans un plan validé.

## Conventions
- Package racine : `ma.ensa.stageflow`, sous-packages `web`, `application`, `domaine`, `persistance` (voir architecture.md)
- Classes en PascalCase, méthodes et variables en camelCase, constantes en UPPER_SNAKE_CASE
- Code (identifiants) en français, appliqué partout (ex. `Offre`, `Candidature`, `statut`)
- Interface en français, utilisable au clavier (ENF-04)
- Tests de bout en bout : classes suffixées `E2ETest`
- Branches : `us-xx` par sprint, fusionnée dans `main` après ACCEPTÉ
- Commits préfixés `[agent]` ou `[manuel]`

## Commandes exactes
Commandes pour PowerShell (Windows) ; sous bash, remplacer `.\mvnw.cmd` par `./mvnw`.
Le projet Maven n'existe pas encore : chaque commande est à vérifier au sprint US-01.

| Action | Commande |
|---|---|
| Lancer l'application (avec données de démo) | `.\mvnw.cmd spring-boot:run` |
| Lancer les tests | `.\mvnw.cmd test` |
| Tests + couverture | `.\mvnw.cmd verify` (rapport JaCoCo dans `target/site/jacoco`) |
| Analyse SonarQube Cloud (pull request `us-xx` vers `main`) | `.\mvnw.cmd verify sonar:sonar "-Dsonar.host.url=https://sonarcloud.io" "-Dsonar.organization=asmaesha" "-Dsonar.projectKey=AsmaeSHA_stageflow-lite" "-Dsonar.pullrequest.key=<numéro>" "-Dsonar.pullrequest.branch=us-xx" "-Dsonar.pullrequest.base=main"` — le scanner lit le jeton dans la variable d'environnement `SONAR_TOKEN` |
| Tests de bout en bout | `.\mvnw.cmd test "-Dtest=*E2ETest"` (installation des navigateurs Playwright à préciser au sprint concerné) |

## Sécurité et secrets
- Mots de passe stockés hachés (BCrypt) ; aucun mot de passe en clair ni secret dans le dépôt (ENF-01)
- Les données de démonstration fictives contiennent directement les empreintes BCrypt ; aucun code ne contient de mot de passe en clair
- Le mot de passe fictif de démonstration peut figurer uniquement dans le README, signalé comme fictif (Q-5)
- Le jeton SonarQube est la variable d'environnement `SONAR_TOKEN`, jamais un fichier versionné ni un paramètre de commande

## Définition de « terminé » (pour une user story)
- Chaque étape du sprint a été validée puis acceptée (validations.md)
- Les tests de la story passent, ainsi que la règle ArchUnit
- La couverture de la logique métier est d'au moins 60 % (ENF-02)
- La quality gate « Sonar way » passe sur le nouveau code de la pull request `us-xx`
- Le bilan sprints/US-xx/bilan.md est rédigé

## Demandes de changement
| # | Texte de la demande du client (mot pour mot) | Date | Story |
|---|---|---|---|
| DC-01 | « le tuteur saisit une date limite de candidature sur son offre ; après cette date, l'offre n'apparaît plus dans les offres consultables par l'étudiant, et toute candidature est refusée avec un message » | 22/12/2026 | US-09 |

## Réponses du client
Le client n'a pas encore répondu : les réponses ci-dessous sont des interprétations retenues par l'équipe, à remplacer par les réponses du client.

| # | Question | Réponse du client (ou interprétation retenue, signalée comme telle) | Date |
|---|---|---|---|
| Q-1 | Quelle base de données pour la livraison ? | Interprétation retenue : H2 uniquement ; PostgreSQL facultatif, non livré | 20/12/2026 |
| Q-2 | Que désigne « la quality gate SonarQube du cours » (ENF-02) ? | Interprétation retenue : SonarQube Cloud, quality gate « Sonar way » appliquée au nouveau code | 20/12/2026 |
| Q-3 | Quel périmètre pour « 60 % de couverture sur la logique métier » (ENF-02) ? | Interprétation retenue : couches `application` et `domaine`, mesurées par JaCoCo | 20/12/2026 |
| Q-4 | « Une seule commande » (ENF-03) suppose-t-elle Maven installé ? | Interprétation retenue : non, le wrapper `mvnw` suffit, avec Java 21 installé | 20/12/2026 |
| Q-5 | Le mot de passe fictif de démo peut-il figurer dans le README ? | Interprétation retenue : oui, uniquement dans le README, signalé comme fictif | 20/12/2026 |
| Q-6 | Que signifie « candidature active » (EF-06, EF-08) ? | Interprétation retenue : statuts soumise, en étude et retenue ; refusée et retirée ne comptent pas | 20/12/2026 |
| Q-7 | Quels statuts de candidature existent en plus de ceux d'EF-07 ? | Interprétation retenue : ajout de « acceptée » et « retirée », états finaux | 20/12/2026 |
| Q-8 | Une offre peut-elle être modifiée hors brouillon (EF-03) ? | Interprétation retenue : non, seul un brouillon est modifiable ; le refus la ramène en brouillon (EF-04) | 20/12/2026 |
| Q-9 | Le tuteur peut-il retenir plus de candidatures que de postes ? Que se passe-t-il quand l'offre n'a plus de poste ? | Interprétation retenue : oui pour la sélection, seule l'acceptation consomme un poste ; l'acceptation est refusée avec un message si l'offre n'a plus de poste disponible ; aucune nouvelle candidature sur une offre pourvue (RG-03) | 20/12/2026 |
| Q-10 | Un étudiant ayant déjà accepté un stage peut-il encore candidater ? | Interprétation retenue : non, la candidature est refusée avec un message | 20/12/2026 |
| Q-11 | Quel taux de placement si la filière n'a aucun étudiant ? Comment compter un étudiant qui accepte ? | Interprétation retenue : 0 % sans étudiant ; le numérateur compte les étudiants distincts ayant une candidature acceptée | 20/12/2026 |
| Q-12 | RG-01 (« aucun autre passage n'est permis ») contredit EF-04 (offre refusée → brouillon). Que retenir ? | Interprétation retenue : le refus (soumise → brouillon) est la seule exception à RG-01, car EF-04 le demande explicitement | 20/12/2026 |
| Q-13 | Faut-il conserver tous les motifs de refus d'une offre ou seulement le dernier (EF-04) ? | Interprétation retenue : tous, dans l'historique ; le tuteur voit le plus récent sur son offre | 20/12/2026 |
| Q-14 | La création d'une offre ou d'une candidature est-elle à historiser (RG-02) ? | Interprétation retenue : oui, pour respecter RG-02 au sens strict ; ancien statut vide → BROUILLON pour une offre, → SOUMISE pour une candidature | 20/12/2026 |
| Q-15 | Quelles bornes pour la durée et le nombre de postes (EF-03) ? | Interprétation retenue : entiers d'au moins 1, sans maximum | 20/12/2026 |
| Q-16 | Quelles limites pour les textes ? | Interprétation retenue : textes saisis non vides ; titre 150 caractères, lieu 100, description 4000, lettre de motivation 4000, motif de refus 500 | 20/12/2026 |
| Q-17 | Quand une offre devient pourvue, que deviennent ses autres candidatures ? | Interprétation retenue : aucun changement automatique ; le tuteur peut encore les traiter, aucune ne peut être acceptée | 20/12/2026 |
| Q-21 | La date limite de candidature est-elle obligatoire (DC-01) ? | Interprétation retenue : non, elle est facultative ; une offre sans date reste ouverte | 22/12/2026 |
| Q-22 | Le jour de la date limite est-il encore ouvert (DC-01) ? | Interprétation retenue : oui, l'offre est fermée à partir du lendemain ; la date du jour est celle du serveur | 22/12/2026 |
| Q-23 | Peut-on saisir, soumettre ou publier une offre dont la date limite est déjà passée ? | Interprétation retenue : oui, aucun contrôle n'est demandé ; l'offre est alors invisible pour les étudiants | 22/12/2026 |
| Q-24 | Que deviennent les candidatures déposées avant la date limite ? | Interprétation retenue : aucun changement ; elles restent visibles, traitables, acceptables et retirables selon les règles existantes | 22/12/2026 |
| Q-25 | Le tuteur peut-il modifier la date limite d'une offre publiée ? | Interprétation retenue : non, seulement en brouillon, comme les autres champs (Q-8) | 22/12/2026 |
| Q-26 | Que se passe-t-il en cas d'accès direct à une offre dont la date limite est dépassée ? | Interprétation retenue : la même page de refus 403 que pour Q-18 (architecture.md), avec le message « La date limite de candidature est dépassée », sans nouvelle page d'erreur ; une candidature envoyée est refusée avec le même message | 22/12/2026 |
