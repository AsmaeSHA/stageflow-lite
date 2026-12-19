# StageFlow Lite

Application web de publication d'offres de stage et de suivi des candidatures, conforme à `besoin.md` (non modifié).

Pile : Java 21, Spring Boot 3.5, Spring Security, Spring Data JPA, Thymeleaf (rendu côté serveur), H2 en mémoire
(PostgreSQL facultatif).

## Lancer l'application (une seule commande)

Prérequis : JDK 21 et Maven 3.9+.

```bash
mvn spring-boot:run
```

L'application démarre sur <http://localhost:8080> avec ses données de démonstration fictives (base H2 en mémoire,
recréée à chaque démarrage).

> Si Maven échoue sur un certificat TLS sous Windows, définir
> `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT`.

### PostgreSQL (facultatif)

```bash
DB_URL=jdbc:postgresql://localhost:5432/stageflow DB_USER=... DB_PASSWORD=... \
  mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Les identifiants de base viennent de l'environnement : aucun secret n'est dans le dépôt.

## Lancer les tests

```bash
mvn verify
```

Cette commande exécute les 56 tests, génère le rapport de couverture JaCoCo (`target/site/jacoco/index.html`) et
échoue si la couverture de lignes de la logique métier (paquets `service` et `domain`) est inférieure à 60 %
(ENF-02). Constat actuel : environ 97 %.

| Type | Classes | Contenu |
|---|---|---|
| Unitaires | `DomaineTest`, `CandidatureServiceTest` (Mockito), `StatistiqueServiceTest` | statuts, transitions, règles de candidature, taux de placement |
| Intégration | `WorkflowIntegrationTest`, `SecuriteWebTest` | services sur base H2, historisation, recherche, cloisonnement des droits par HTTP (MockMvc) |
| Bout en bout | `ParcoursCompletE2ETest` | serveur réel sur port aléatoire, sessions, CSRF, parcours étudiant, tuteur et responsable |

### SonarQube

Le rapport JaCoCo XML est déjà configuré : `mvn verify sonar:sonar -Dsonar.host.url=... -Dsonar.token=...`.
La quality gate du cours n'est pas accessible depuis ce dépôt et n'a donc pas pu être exécutée ici.

## Comptes de démonstration

Mot de passe de tous les comptes : `StageFlow2026!` (fictif, réservé à la démonstration ; le dépôt ne contient que
des empreintes BCrypt, dans `src/main/resources/demo-utilisateurs.csv`).

| Rôle | Identifiant | Filière / entreprise |
|---|---|---|
| Étudiant | `etu.info1` (Amina Benali) | Informatique |
| Étudiant | `etu.info2` (Lucas Martin) | Informatique |
| Étudiant | `etu.gest1` (Sofia Moreau) | Gestion |
| Étudiant | `etu.gest2` (Karim Haddad) | Gestion |
| Tuteur | `tut.technova` (Claire Dubois) | entreprise TechNova |
| Tuteur | `tut.gestia` (Marc Lefèvre) | entreprise Gestia Conseil |
| Responsable | `resp.info` (Nadia Roussel) | Informatique |
| Responsable | `resp.gestion` (Paul Girard) | Gestion |

Données initiales : des offres publiées dans les deux filières, une offre soumise (« Support applicatif »,
à publier ou refuser avec `resp.info`), une offre en brouillon, et une candidature d'Amina en cours d'étude.

## Fonctionnement

- `/etudiant/**`, `/tuteur/**`, `/responsable/**` : espaces par rôle. Les droits sont contrôlés côté serveur à
  chaque requête (règles d'URL Spring Security, puis contrôle d'appartenance dans les services). Un accès hors
  périmètre renvoie une page « Accès refusé » (HTTP 403) ; une ressource inexistante, HTTP 404.
- Mots de passe hachés en BCrypt, protection CSRF active, sessions par cookie `HttpOnly`.
- Interface en français, navigation au clavier : lien d'évitement, libellés associés aux champs, focus visible,
  tableaux avec légendes et en-têtes.

## Interprétations retenues (points ambigus de `besoin.md`)

1. **Refus d'une offre (EF-04 / RG-01)** : le refus fait passer *soumise → brouillon*, seule exception au cycle
   linéaire, explicitement prévue par EF-04. Le motif est conservé et affiché au tuteur ; il est aussi tracé dans
   l'historique. Le motif est obligatoire.
2. **Modification d'une offre (EF-03)** : possible uniquement tant qu'elle est en brouillon (y compris après un
   refus).
3. **Visibilité pour le responsable** : il voit les offres de sa filière soumises, publiées ou pourvues, pas les
   brouillons (qui sont encore en préparation chez le tuteur). Le tableau de bord compte tous les statuts.
4. **Candidatures « actives »** : *soumise*, *en étude* et *retenue*. Retirée, refusée et acceptée ne comptent pas
   dans la limite de 5.
5. **Candidatures de l'étudiant** : une candidature retirée ne permet pas de recandidater à la même offre (une
   seule candidature par offre, tous statuts confondus). Un étudiant ayant accepté un stage ne peut plus
   candidater.
6. **Statut d'une candidature** : le cycle est soumise → en étude → retenue ou refusée ; l'étudiant fait passer
   retenue → acceptée ; le retrait est possible en soumise ou en étude (« tant qu'elle n'est pas retenue »).
7. **Acceptation (EF-08)** : l'offre devient « pourvue » quand le nombre de postes attribués atteint le nombre de
   postes. Le tuteur peut retenir plus de candidats que de postes ; l'acceptation est refusée si plus aucun poste
   n'est libre. Les candidatures retirées automatiquement sont historisées comme les autres.
8. **Taux de placement (EF-10)** : étudiants de la filière ayant une candidature acceptée / étudiants de la
   filière, en pourcentage à une décimale. « Nombre de candidatures » = candidatures reçues par les offres de la
   filière, tous statuts confondus.
9. **Historique (RG-02)** : consultable sur les pages de détail d'offre et de candidature, avec le créateur
   (création : ancien statut vide).
10. **Recherche (EF-05)** : mot-clé sur titre et description, lieu en sous-chaîne, sans tenir compte de la casse ;
    les deux critères se cumulent.
11. **Comptes** : pas d'inscription ni de gestion de comptes (hors périmètre, §7) ; un seul rôle par compte.
12. **Mot de passe de démonstration** : `besoin.md` interdit tout mot de passe en clair dans le dépôt, mais
    demande des identifiants documentés ici. Le code ne contient que des hachés BCrypt ; ce README liste le mot de
    passe fictif des comptes de démonstration, à changer en dehors d'une démo.
13. **Base de données** : H2 en mémoire (`create-drop`) ; les données sont donc perdues à l'arrêt.
