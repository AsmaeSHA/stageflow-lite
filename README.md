# StageFlow Lite

Application web de publication des offres de stage et de suivi des candidatures, conforme à `besoin.md` (v1.0, non modifié).

Pile : Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA, Thymeleaf (rendu côté serveur), H2 en mémoire (PostgreSQL en option).

## Prérequis

- JDK 21 (`JAVA_HOME` doit pointer dessus)
- Aucun Maven à installer : le wrapper `mvnw` est fourni (Maven classique 3.9+ fonctionne aussi)

## Lancer l'application (une seule commande)

```bash
./mvnw spring-boot:run          # Windows : mvnw.cmd spring-boot:run
```

Puis ouvrir <http://localhost:8080>. Les données de démonstration fictives sont créées au démarrage (base H2 en mémoire : elles sont recréées à chaque lancement).

## Comptes de démonstration

Mot de passe de **tous** les comptes : `demo1234` (compte fictif, hashé en BCrypt en base ; modifiable via `stageflow.demo.password`).

| Rôle | Identifiant | Rattachement |
|---|---|---|
| Étudiant | `lea.martin`, `hugo.bernard`, `sara.benali` | filière Informatique |
| Étudiant | `nina.petit`, `yanis.roux` | filière Gestion |
| Tuteur entreprise | `tuteur.altea` | Altéa Numérique |
| Tuteur entreprise | `tuteur.boreal` | Boréal Conseil |
| Responsable de filière | `resp.info` | Informatique |
| Responsable de filière | `resp.gestion` | Gestion |

Données chargées : des offres à tous les statuts (brouillon, soumise, publiée, refusée → brouillon avec motif), des candidatures « soumise », « en étude » et « retenue » (celle de `sara.benali`, prête à être acceptée), et leur historique.

## Tests

```bash
./mvnw verify
```

Lance les 50 tests et le contrôle de couverture JaCoCo (rapport : `target/site/jacoco/index.html`).

- **Unitaires** : `StatutsTest`, `TableauDeBordTest` (règles de transition, calcul du taux).
- **Intégration** : `OffreServiceTest`, `CandidatureServiceTest` (règles de gestion, droits, historique, tableau de bord sur base H2) et `SecuriteWebTest` (MockMvc : cloisonnement par rôle et par propriétaire, CSRF, validation, messages d'erreur).
- **Bout en bout** : `ParcoursCompletE2ETest` démarre le vrai serveur et déroule par HTTP le parcours création → soumission → publication → candidature → traitement → acceptation → tableau de bord, ainsi que le refus avec motif et l'accès interdit.

Couverture de la logique métier (`com.stageflow.service`) : ≈ 93 % des lignes ; le build échoue sous 60 % (ENF-02). Pour SonarQube : `./mvnw verify sonar:sonar -Dsonar.host.url=<url> -Dsonar.token=<jeton>` (le jeton n'est jamais stocké dans le dépôt ; le rapport JaCoCo XML est déjà configuré). Je n'ai pas pu exécuter le quality gate du cours (serveur et règles non fournis) : voir « Limites ».

## PostgreSQL (facultatif)

```bash
DB_URL=jdbc:postgresql://localhost:5432/stageflow DB_USER=stageflow DB_PASSWORD=... \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

Les données de démonstration ne sont créées que si la base est vide.

## Organisation du code

`domain` (entités, statuts) · `repository` (Spring Data) · `service` (règles de gestion, droits, historique) · `web` (contrôleurs Thymeleaf) · `config` (sécurité, données de démo). Les droits sont vérifiés côté serveur à deux niveaux : par rôle sur les URL (`SecurityConfig`) et par propriété (entreprise, filière, étudiant) dans chaque service. Toute tentative hors périmètre renvoie une page 403 ; CSRF actif sur tous les formulaires.

## Interprétations retenues (points ambigus de `besoin.md`)

Le client n'ayant pu être interrogé, voici les choix faits :

1. **Modification d'une offre** : uniquement en brouillon (une offre soumise ou publiée est figée). Après refus, elle revient en brouillon avec le motif affiché et redevient modifiable.
2. **Visibilité pour le responsable** : il voit les offres de sa filière à partir de « soumise » ; les brouillons du tuteur ne lui sont pas visibles.
3. **Candidature « active »** : statuts soumise, en étude ou retenue. Les candidatures refusées, retirées ou acceptées ne comptent pas dans la limite de 5.
4. **Statuts de candidature** : soumise → en étude → retenue ou refusée (EF-07) ; l'étudiant fait passer retenue → **acceptée** (EF-08) ; **retirée** pour un retrait (EF-09, possible en soumise ou en étude uniquement) ou un retrait automatique.
5. **Étudiant déjà placé** : après acceptation d'un stage, il ne peut plus candidater.
6. **Pourvue** : l'offre passe à « pourvue » dès que postes attribués = nombre de postes. On ne peut plus retenir ni accepter au-delà du nombre de postes. Les candidatures restantes d'une offre pourvue ne sont pas modifiées automatiquement ; le tuteur ne peut plus les traiter.
7. **Traitement par le tuteur** : seulement tant que l'offre est « publiée ».
8. **Tableau de bord** : « nombre de candidatures » = toutes les candidatures déposées sur les offres de la filière, tous statuts confondus. Taux de placement = étudiants de la filière ayant une candidature acceptée / étudiants de la filière.
9. **Historique** (RG-02) : enregistre aussi la création (ancien statut vide), les retraits automatiques et le passage en « pourvue » ; l'acteur est l'utilisateur qui a déclenché l'action. Il est affiché sur les pages de détail des offres (tuteur, responsable) et de candidature (tuteur).
10. **Accès refusé** : une ressource existante mais hors périmètre donne 403 ; une ressource inexistante donne 404.
11. **Contraintes de saisie** : durée 1 à 52 semaines, 1 à 100 postes, lettre de motivation ≤ 4000 caractères.
12. **Recherche** (EF-05) : mot-clé dans le titre ou la description, lieu par sous-chaîne, sans tenir compte de la casse.

## Limites

- Quality gate SonarQube non exécuté (aucune instance fournie) ; le code suit les pratiques courantes (pas de secret, couverture élevée, pas de code mort connu).
- Accessibilité clavier : éléments natifs (liens, boutons, champs avec `label`), lien d'évitement, focus visible, `lang="fr"`. Pas d'audit avec lecteur d'écran.
- Pas de gestion des comptes (hors périmètre, section 7) : les comptes ne viennent que des données de démonstration.
