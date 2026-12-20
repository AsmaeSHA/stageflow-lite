# Plan d'implémentation — US-01 : Connexion, rôles et données de démonstration
> Validé le 20/12/2026 (avec modifications). Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story

« En tant qu'utilisateur (étudiant, tuteur ou responsable de filière), je veux me connecter avec mon identifiant et mon mot de passe afin d'accéder uniquement à ce qui concerne mon rôle. »

- Exigences : EF-01, EF-02.
- Règles : aucune RG n'est rattachée à la story. Les données de démonstration doivent toutefois respecter RG-01 à RG-03.
- Dépendance : aucune. `src/` n'existe pas encore.

## 2. Critères d'acceptation → réponse du plan

| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1, connexion réussie | `ServiceUtilisateurDetails`, `SecurityConfig` (formulaire, BCrypt, redirection vers l'accueil du rôle) | application, config |
| CA-1, mot de passe incorrect | Retour à `/connexion?erreur` avec un message, sans ouvrir de session authentifiée | config, vues |
| CA-2, données | `donnees-demo.sql` et `ChargeurDonneesDemo` | config |
| CA-3, non connecté | `anyRequest().authenticated()`, redirection vers `/connexion` | config |
| CA-3, mauvais rôle | `hasRole` par famille d'URL, réponse 403 avec la page « Accès refusé » | config, web |

## 3. Périmètre

**Inclus :**
- le socle technique ;
- la connexion et la déconnexion ;
- un accueil par rôle, avec le nom affiché et sans fonctionnalité ;
- les 6 entités et leurs repositories ;
- les données de démonstration ;
- les règles ArchUnit R1 à R6 ;
- le README.

**Exclu :**
- les transitions de statut et les règles de candidature ;
- les écrans d'offres, de candidatures et le tableau de bord ;
- l'inscription et la gestion des comptes ;
- les tests Playwright (US-05 et US-07) ;
- PostgreSQL.

## 4. Fichiers concernés

Les chemins Java sont relatifs à `src/main/java/ma/ensa/stageflow/`. Sauf mention, les fichiers sont à créer.

| Couche | Fichiers | Contenu |
|---|---|---|
| Socle | `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Java 21, dépendances de `projet.md`, wrapper |
| Socle | `StageflowApplication.java` | Classe principale |
| domaine | `Role`, `StatutOffre`, `StatutCandidature`, `TypeObjet` | Énumérations |
| domaine | `Filiere`, `Entreprise`, `Utilisateur`, `Offre`, `Candidature`, `HistoriqueStatut` | Entités JPA avec contraintes, `@Version` sur `Offre`, unicité (étudiant, offre), aucun setter de statut |
| persistance | Un repository par entité (6) | `findByIdentifiant` ; le reste hérité |
| application | `ServiceUtilisateurDetails`, `UtilisateurConnecte` | `UserDetailsService` ; identité, rôle et nom affiché |
| web | `ConnexionController`, `AccueilController` | Connexion, accueils, accès refusé |
| vues | `templates/` : `connexion.html`, `etudiant/accueil.html`, `tuteur/accueil.html`, `responsable/accueil.html`, `acces-refuse.html`, `error.html` ; `static/css/style.css` | Interface en français, utilisable au clavier |
| config | `SecurityConfig`, `ChargeurDonneesDemo` | Sécurité et chargement initial |
| configuration | `src/main/resources/application.properties`, `donnees-demo.sql` | H2 fichier, `ddl-auto=update`, pas de console H2 ; données avec empreintes BCrypt seulement |
| tests (étape 3) | `src/test/java/.../ArchitectureTest.java`, `src/test/resources/application.properties` | R1 à R6 ; H2 en mémoire |
| documents (modifier) | `README.md`, `projet.md` | Lancement, comptes, réinitialisation ; versions figées |

**Versions figées :**

| Élément | Version |
|---|---|
| Spring Boot | 3.5.16 |
| ArchUnit | 1.5.1 |
| Playwright | 1.66.1 |
| JaCoCo | 0.8.16 |
| `sonar-maven-plugin` | 5.9.0.7382 |
| Maven (via le wrapper) | 3.9.16 |
| Maven Wrapper | 3.3.4 |

**Modification de `projet.md` :** uniquement dans la section « Pile technique et versions » : les versions ci-dessus et une remarque sur la fin du support libre de Spring Boot 3.5 (date à vérifier avant de l'écrire).

## 5. Règles métier

- US-01 n'exécute **aucune transition**. Les méthodes de transition viendront avec leurs stories.
- Le domaine vérifie la cohérence entre rôle, filière et entreprise à la construction d'un `Utilisateur`.
- Les données de démonstration passent par un script SQL. Cela évite d'ajouter au domaine un constructeur permettant d'imposer n'importe quel statut.
- En contrepartie, ce script contourne les contrôles du domaine. Des tests d'intégration vérifieront donc sa cohérence (statuts, limite de 5, postes attribués, historiques).

## 6. Contrôle des droits (EF-02, ENF-01)

| URL | Accès |
|---|---|
| `/connexion`, `/css/**` | tous |
| `/etudiant/**` | ETUDIANT |
| `/tuteur/**` | TUTEUR |
| `/responsable/**` | RESPONSABLE |
| tout le reste | authentifié |

- La vérification se fait côté serveur, dans `SecurityConfig`.
- La racine `/` redirige un visiteur vers `/connexion` et un utilisateur connecté vers l'accueil de son rôle.
- Un visiteur non connecté est redirigé vers la connexion. Un mauvais rôle reçoit un 403 avec un message explicite.
- La protection CSRF reste active. La session technique créée pour le jeton CSRF est acceptée.
- Le contrôle d'appartenance ne s'applique pas encore : US-01 n'affiche aucune offre ni candidature.

## 7. Historique (RG-02)

Aucun changement de statut n'a lieu à l'exécution, donc aucune classe n'écrit d'historique. Le script insère l'historique complet des 10 offres et des 9 candidatures.

## 8. Données de démonstration et réinitialisation

Le contenu est exactement celui de `donnees.md` : 2 filières, 2 entreprises, 8 comptes, O1 à O10, C1 à C9 et leurs historiques.

**Chargement :** `ChargeurDonneesDemo` exécute le script, dans une transaction, **seulement si la table des utilisateurs est vide**. Les essais survivent ainsi à un redémarrage, sans doublons.

**Réinitialisation** (application arrêtée, depuis la racine du projet), à documenter dans le README :

```powershell
Remove-Item -Recurse -Force .\data -ErrorAction SilentlyContinue
.\mvnw.cmd spring-boot:run
```

Sous bash : `rm -rf data && ./mvnw spring-boot:run`.

- La commande efface toute la base locale, y compris les essais. `data/` est déjà ignoré par Git.
- C'est aussi le recours si une story suivante change le schéma, car `ddl-auto=update` ne gère pas toutes les évolutions.
- Les tests utilisent H2 en mémoire et ne touchent pas à ce dossier.

## 9. Dépendances Maven nouvelles

Aucune au-delà de `projet.md`, mais toutes sont introduites ici :

| Dépendance | Raison |
|---|---|
| starters `web`, `thymeleaf` | Contrôleurs et vues |
| starter `security` | Connexion, rôles, BCrypt |
| starters `data-jpa`, `validation` | Persistance et contraintes |
| `h2` | Base de données |
| starter `test`, `spring-security-test` | Tests |
| `archunit-junit5` | Règles d'architecture |
| `playwright` (portée test) | Tests de bout en bout ultérieurs |
| `jacoco-maven-plugin` | Couverture |
| `sonar-maven-plugin` | Analyse qualité |

## 10. Points tranchés à la validation

1. **JDK.** `JAVA_HOME` peut être fixé sur un JDK 21 pour les commandes de l'agent. Aucun chemin absolu du poste dans le README ni dans un fichier versionné : le README indique seulement que `JAVA_HOME` doit pointer vers un JDK 21.
2. **CA-1.** La session technique du jeton CSRF est acceptée : « aucune session n'est ouverte » signifie aucune session authentifiée.
3. **`projet.md`.** Versions figées inscrites uniquement dans la section « Pile technique et versions ».
4. **Spring Boot 3.5.16** est conservé, avec une remarque sur la fin de son support libre dans `projet.md`.
5. **Durée.** En cas de dépassement des 3 heures, retirer d'abord la mise en forme CSS.
