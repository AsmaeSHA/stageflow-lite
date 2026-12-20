# Plan de tests — US-01 : Connexion, rôles et données de démonstration
> Validé le 20/12/2026 (avec modification). Sources : specification.md (critères), sprints/US-01/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver

| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| P1 | Connexion correcte, puis arrivée sur l'accueil du rôle | CA-1, EF-01 | application, config |
| P2 | Connexion incorrecte refusée avec un message, sans session authentifiée | CA-1 | config, web |
| P3 | Mots de passe stockés uniquement hachés | ENF-01 | config |
| P4 | Jeu de démonstration complet | CA-2 | config |
| P5 | Données conformes aux invariants et aux cycles de vie | donnees.md, RG-01 à RG-03 | config |
| P6 | Historique complet et cohérent | RG-02 | config |
| P7 | Pages réservées à un rôle | CA-3, EF-02 | config, web |
| P8 | Rôle cohérent avec la filière et l'entreprise | invariant | domaine |
| P9 | Règles de dépendance | architecture.md R1 à R6 | toutes |

## 2. Stratégie par type de test

| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Invariant de `Utilisateur`, `UserDetailsService` | JUnit 5, Mockito (fourni par `spring-boot-starter-test`) | Aucune |
| Intégration | Connexion, droits, données, schéma | Spring Boot Test, MockMvc, Spring Security Test | H2 en mémoire ; toute écriture est annulée après le test |
| Bout en bout | Sans objet pour cette story | — | — |
| Architecture | Règles R1 à R6 | ArchUnit | Aucune |

## 3. Liste des tests

| ID | Type | Classe et méthode | Scénario (Étant donné / Quand / Alors) | Relié à |
|---|---|---|---|---|
| T-US01-01 | Unitaire | `UtilisateurTest.refuseUnEtudiantOuUnResponsableSansFiliere` | Sans filière, à la construction → refusée | P8 |
| T-US01-02 | Unitaire | `UtilisateurTest.refuseUnTuteurSansEntreprise` | Sans entreprise → refusée | P8 |
| T-US01-03 | Unitaire | `UtilisateurTest.refuseUnRattachementInterditAuRole` | Tuteur avec filière, ou autre rôle avec entreprise → refusée | P8 |
| T-US01-04 | Unitaire | `UtilisateurTest.accepteLesRattachementsValides` | Les trois rôles bien rattachés → acceptés | P8 |
| T-US01-05 | Unitaire | `ServiceUtilisateurDetailsTest.chargeLIdentiteEtLeRole` | Identifiant connu → empreinte, rôle et nom affiché | CA-1 |
| T-US01-06 | Unitaire | `ServiceUtilisateurDetailsTest.refuseUnIdentifiantInconnu` | Identifiant inconnu → `UsernameNotFoundException` | CA-1 |
| T-US01-07 | Intégration | `ConnexionTest.connecteEtRedirigeVersLAccueilDuRole` (3 rôles) | Bons identifiants → authentifié, redirigé vers son accueil | CA-1 |
| T-US01-08 | Intégration | `ConnexionTest.refuseUnMotDePasseIncorrect` | Mauvais mot de passe → `/connexion?erreur`, non authentifié, page protégée inaccessible | CA-1 |
| T-US01-09 | Intégration | `ConnexionTest.refuseUnIdentifiantInconnuDeLaMemeFacon` | Identifiant inconnu → même réponse qu'en 08 | CA-1, ENF-01 |
| T-US01-10 | Intégration | `ConnexionTest.afficheLeMessageDErreur` | `/connexion?erreur` → message en français | CA-1 |
| T-US01-11 | Intégration | `ConnexionTest.refuseUneConnexionSansJetonCsrf` | POST sans jeton → 403, non authentifié | ENF-01 |
| T-US01-12 | Intégration | `ConnexionTest.deconnecteLUtilisateur` | Connecté, déconnexion → non authentifié | EF-01 |
| T-US01-13 | Intégration | `AccesParRoleTest.redirigeUnVisiteurVersLaConnexion` (3 zones et une URL inconnue) | Non connecté → redirection, rien d'affiché | CA-3 |
| T-US01-14 | Intégration | `AccesParRoleTest.refuseLaPageDUnAutreRole` (6 combinaisons) | Mauvais rôle → 403, renvoi vers `/acces-refuse`, contenu absent | CA-3 |
| T-US01-15 | Intégration | `AccesParRoleTest.ouvreLAccueilDeSonRole` (3 rôles) | Bon rôle → 200, nom affiché | CA-1, CA-3 |
| T-US01-16 | Intégration | `AccesParRoleTest.afficheUnRefusExplicite` | Page de refus → message en français | CA-3 |
| T-US01-17 | Intégration | `DonneesDemoTest.contientLesFilieresEntreprisesEtComptes` | 2 filières, 2 entreprises, les 8 comptes avec leur rattachement | CA-2 |
| T-US01-18 | Intégration | `DonneesDemoTest.couvreTousLesStatuts` | 10 offres, 9 candidatures, chaque statut présent | CA-2 |
| T-US01-19 | Intégration | `DonneesDemoTest.stockeUniquementDesEmpreintesBCrypt` | Chaque `motDePasseHash` est une empreinte BCrypt | ENF-01 |
| T-US01-20 | Intégration | `DonneesDemoTest.permetDeSeConnecterAvecLeMotDePasseDuReadme` | Mot de passe lu dans le README → valide pour les 8 comptes ; ligne introuvable → échec avec un message clair | CA-1, CA-2 |
| T-US01-21 | Intégration | `DonneesDemoTest.respecteLesInvariantsDesCandidatures` | 1 par couple, 5 actives au plus, 1 acceptée au plus et alors aucune active, filière de l'étudiant, offre publiée ou pourvue | EF-06, RG-03 |
| T-US01-22 | Intégration | `DonneesDemoTest.respecteLesPostesAttribues` | Postes attribués = candidatures acceptées, ≤ nombre de postes, pourvue si et seulement si complète | EF-08 |
| T-US01-23 | Intégration | `DonneesDemoTest.prepareLaLimiteDesCinqCandidatures` | etu.gi2 : 4 actives, aucune sur O9 ni O10 | EF-06 |
| T-US01-24 | Intégration | `HistoriqueDemoTest.retraceChaqueCycleDeVie` | Création à ancien statut vide, chaîne continue, passages autorisés seulement, dernier = statut actuel | RG-01, RG-02 |
| T-US01-25 | Intégration | `HistoriqueDemoTest.attribueAuteurDateEtMotif` | Auteur autorisé, dates croissantes, candidature après publication, motif pour le refus seulement | RG-02, EF-04 |
| T-US01-26 | Intégration | `ContraintesSchemaTest.refuseUneSecondeCandidatureALaMemeOffre` | Insertion en double → violation d'intégrité | EF-06 |
| T-US01-27 | Intégration | `ContraintesSchemaTest.refuseUnIdentifiantEnDouble` | Même identifiant → violation d'intégrité | EF-01 |
| T-US01-28 | Intégration | `ChargeurDonneesDemoTest.neRechargePasUneBaseDejaRemplie` | Base remplie, chargeur relancé → mêmes effectifs | plan.md §8 |
| T-US01-29 | Architecture | `ArchitectureTest.domaineIndependant` | Le domaine ne dépend d'aucune autre couche | R1 |
| T-US01-30 | Architecture | `ArchitectureTest.webSansPersistance` | `web` n'accède pas à `persistance` | R2 |
| T-US01-31 | Architecture | `ArchitectureTest.applicationSansWebNiConfig` | `application` ne dépend ni de `web` ni de `config` | R3 |
| T-US01-32 | Architecture | `ArchitectureTest.persistanceIsolee` | `persistance` ne dépend ni de `web`, ni de `application`, ni de `config` | R4 |
| T-US01-33 | Architecture | `ArchitectureTest.sansCycle` | Aucun cycle entre les cinq paquets | R5 |
| T-US01-34 | Architecture | `ArchitectureTest.aucuneCoucheNeDependDeConfig` | `domaine`, `application`, `persistance` ne dépendent pas de `config` | R6 |
| T-US01-35 | Intégration | `RacineTest.redirigeUnVisiteurVersLaConnexion` | Non connecté, sur `/` → redirigé vers `/connexion` | CA-3 |
| T-US01-36 | Intégration | `RacineTest.redirigeUnUtilisateurConnecteVersLAccueilDeSonRole` (3 rôles) | Connecté, sur `/` → redirigé vers l'accueil de son rôle | CA-1 |
| T-US01-37 | Intégration | `AccesRefuseTest.repond403AvecUnRefusExpliciteEnGetCommeEnPost` | GET puis POST sur `/acces-refuse` → 403 avec « Accès refusé » | CA-3 |

**Total :** 6 unitaires, 25 d'intégration, 6 d'architecture, aucun de bout en bout.

**Points d'application du skill :**
- US-01 n'exécute aucune transition : pas de test de transition interdite. Les tests 24 et 25 contrôlent les passages présents dans les données.
- Aucune ressource consultable n'appartient encore à une filière ou à une entreprise : le refus « bon rôle, autre filière ou entreprise » est sans objet ; seul le refus par rôle est testé.

## 4. Données de test

- **Tests 01 à 06 :** objets créés par chaque test, repository simulé.
- **Tests 07 à 12 :** chaque test crée ses comptes avec un mot de passe **aléatoire**, haché par l'encodeur réel. Aucun mot de passe n'est écrit dans le code.
- **Tests 13 à 16 :** comptes de démonstration chargés par le `UserDetailsService`, sans mot de passe.
- **Tests 17 à 28 :** jeu de démonstration chargé au démarrage. Les écritures sont annulées, et aucun test ne dépend de l'ordre.

**Ligne du README lue par le test 20** (format stable, une ligne dédiée) :

```
Mot de passe de démonstration (fictif) : `…`
```

## 5. Tests de bout en bout

Sans objet pour cette story.

## 6. Ce qui n'est pas testé automatiquement

- La navigation au clavier et la présentation (ENF-04) : vérification manuelle.
- Le démarrage en une commande (ENF-03), la persistance après redémarrage et la réinitialisation de `data/` : vérification manuelle, car les tests utilisent H2 en mémoire.
- La couverture d'au moins 60 % sur `domaine` et `application` (ENF-02) : mesurée par JaCoCo avec `verify`, et non par un test.
