# Modèle — architecture.md

```markdown
# StageFlow Lite — architecture

## Vue d'ensemble
<2-3 phrases : application web Spring Boot rendue côté serveur, 4 couches, base H2.>

    web  ──►  application  ──►  domaine
                  │                ▲
                  └──►  persistance┘

## Les couches et leurs responsabilités
| Package | Rôle | A le droit d'utiliser | N'a pas le droit de |
|---|---|---|---|
| ma.ensa.stageflow.web | Contrôleurs Spring MVC, formulaires, vues Thymeleaf | application, (DTO / formulaires) | accéder aux repositories, contenir des règles métier |
| ma.ensa.stageflow.application | Services : cas d'utilisation, contrôle des droits, transactions, historique | domaine, persistance | dépendre de web |
| ma.ensa.stageflow.domaine | Entités JPA, énumérations, règles métier (transitions de statut, invariants) | — (aucune autre couche du projet) | dépendre de web, application, persistance |
| ma.ensa.stageflow.persistance | Repositories Spring Data JPA | domaine | dépendre de web, application |
| ma.ensa.stageflow.config | Configuration (Spring Security, données de démo) | toutes | — |

## Règles de dépendance et tests ArchUnit
| # | Règle | Test ArchUnit |
|---|---|---|
| R1 | <ex. le domaine ne dépend d'aucune autre couche> | <nom du test> |
| R2 | <ex. web n'accède jamais à persistance> | |
| R3 | <ex. pas de cycle entre paquets> | |

Au moins une règle est traduite en test ArchUnit dès le premier sprint.

## Sécurité et contrôle des droits (EF-01, EF-02, ENF-01)
- Authentification : <formulaire Spring Security, mots de passe BCrypt>
- Contrôle par rôle : <où (configuration des URL / annotations)>
- Contrôle d'appartenance (ses propres candidatures, offres de son entreprise, offres de sa filière) : <dans les services de la couche application, sur chaque requête>
- Réponse en cas d'accès refusé : <ex. 403 ou redirection avec message>

## Transactions et historique
- <Où sont les @Transactional>
- <Comment chaque changement de statut crée une entrée d'historique (RG-02)>

## Déroulé d'une action utilisateur
<Exemple : un étudiant candidate à une offre.>
1. <le contrôleur reçoit le formulaire…>
2. <le service vérifie les droits et les règles…>
3. <…>

## Validation des données et gestion des erreurs
- Contrôles de saisie : <Bean Validation dans les formulaires>
- Règles métier violées : <exception métier → message en français dans la vue>
- Erreurs techniques : <page d'erreur générique>

## Stratégie de test par couche
| Couche | Type de test | Outil |
|---|---|---|
| domaine | unitaire | JUnit 5 |
| application | unitaire / intégration | JUnit 5, Spring Boot Test |
| web + sécurité | intégration | MockMvc, Spring Security Test |
| parcours candidater et accepter | bout en bout | Playwright |
| architecture | règles de dépendance | ArchUnit |

## Ajouter une user story
1. <ordre de création : domaine → persistance → application → web → vue>
2. <…>

## Décisions d'architecture
| Décision | Raison | Alternative écartée |
|---|---|---|
```

## Checklist
- [ ] Les 4 couches du sujet (web, application, domaine, persistance) sont décrites avec leur rôle
- [ ] Les règles de dépendance sont explicites et au moins une est traduite en test ArchUnit
- [ ] Les droits sont vérifiés côté serveur, sur chaque requête, dans une couche identifiée
- [ ] L'historisation RG-02 a une place claire
- [ ] Cohérent avec donnees.md (mêmes entités, mêmes noms)
