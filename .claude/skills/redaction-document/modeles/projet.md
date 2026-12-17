# Modèle — projet.md

```markdown
# StageFlow Lite — projet

## Le projet en deux lignes
<À quoi sert l'application, pour qui (d'après besoin.md §1 et §2).>

## Équipe et outils
- Équipe : Asmae (AS), Hasnae (HA), Ikram (IK), Chaymae (CH)
- Assistant de code : <nom et version>
- Modèle de langage : <nom exact, fournisseur> — identique pour les approches A et B

## Pile technique et versions
| Élément | Choix | Version |
|---|---|---|
| Langage | Java | 21 |
| Framework | Spring Boot (Web, Security, Data JPA, Thymeleaf, Validation) | 3.x |
| Base de données | H2 (fichier ou mémoire, à préciser) | |
| Build | Maven via le wrapper (mvnw) | |
| Tests | JUnit 5, Spring Boot Test, MockMvc, Spring Security Test, ArchUnit, Playwright for Java | |
| Couverture | JaCoCo | |
| Qualité | SonarQube (<local Docker ou SonarCloud>) | |

## Dépendances prévues
<Liste des dépendances Maven, avec leur raison. Toute dépendance ajoutée plus tard doit être annoncée dans un plan validé.>

## Conventions
- Package racine : `ma.ensa.stageflow`, sous-packages `web`, `application`, `domaine`, `persistance` (voir architecture.md)
- Classes en PascalCase, méthodes et variables en camelCase, constantes en UPPER_SNAKE_CASE
- Code (identifiants) en français ou en anglais : <choix>, appliqué partout
- Interface en français (ENF-04)
- Branches : `us-xx` par sprint, fusionnée dans `main` après ACCEPTÉ
- Commits préfixés `[agent]` ou `[manuel]`

## Commandes exactes
| Action | Commande |
|---|---|
| Lancer l'application (avec données de démo) | <ex. ./mvnw spring-boot:run> |
| Lancer les tests | <ex. ./mvnw test> |
| Tests + couverture | <ex. ./mvnw verify> |
| Analyse SonarQube | <commande, le jeton étant lu dans une variable d'environnement SONAR_TOKEN> |
| Tests de bout en bout | <commande Playwright> |

## Sécurité et secrets
- Mots de passe stockés hachés (BCrypt) ; aucun mot de passe en clair ni secret dans le dépôt (ENF-01)
- Le jeton SonarQube est une variable d'environnement, jamais un fichier versionné

## Définition de « terminé » (pour une user story)
- Chaque étape du sprint a été validée puis acceptée (validations.md)
- Les tests de la story passent, ainsi que la règle ArchUnit
- La quality gate SonarQube passe sur le nouveau code
- Le bilan sprints/US-xx/bilan.md est rédigé

## Réponses du client
| # | Question | Réponse du client (ou interprétation retenue, signalée comme telle) | Date |
|---|---|---|---|
```

## Checklist
- [ ] Assistant et modèle renseignés (ou marqués « à compléter » clairement)
- [ ] Toutes les contraintes de besoin.md §6 reprises
- [ ] Chaque commande est exacte et exécutable telle quelle
- [ ] Aucun secret ni mot de passe dans le document
- [ ] Définition de « terminé » conforme au sujet
