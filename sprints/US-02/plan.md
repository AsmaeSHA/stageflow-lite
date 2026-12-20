# Plan d'implémentation — US-02 : Créer, modifier et soumettre une offre
> Validé le 20/12/2026 (avec modifications). Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story

« En tant que tuteur entreprise, je veux créer, modifier et soumettre une offre afin de la faire valider par le responsable de la filière ciblée. »

- Exigences : EF-02, EF-03.
- Règles : RG-01 (seule transition réalisée : BROUILLON → SOUMISE), RG-02 (création et soumission historisées).
- Dépendance : US-01, terminée. Elle fournit les entités, les repositories, la sécurité par rôle, les comptes et les offres de démonstration.

## 2. Critères d'acceptation → réponse du plan

| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1, création | `Offre.creer(...)` fixe le statut BROUILLON, `postesAttribues` à 0 et l'entreprise du tuteur. `OffreService.creer` enregistre l'offre et l'entrée d'historique (ancien statut vide → BROUILLON). `OffreController` (POST `/tuteur/offres`) et `OffreForm` (Bean Validation) | domaine, application, web |
| CA-1, modification | `Offre.modifier(...)`, refusée hors BROUILLON par `RegleMetierException`. `OffreService.modifier`. Formulaire `/tuteur/offres/{id}/modifier` | domaine, application, web, vues |
| CA-2, soumission | `Offre.soumettre()` (BROUILLON → SOUMISE). `OffreService.soumettre` ajoute l'historique (auteur, date, BROUILLON → SOUMISE). Une offre soumise n'est plus modifiable : `modifier` lève `RegleMetierException` | domaine, application |
| CA-3, autre entreprise | `OffreService` compare l'entreprise de l'offre à celle du tuteur connecté sur chaque lecture, modification et soumission, et lève `org.springframework.security.access.AccessDeniedException`. La page « Accès refusé » d'US-01 (403) s'affiche | application, config (existant) |
| CA-3, offre hors brouillon | `Offre.modifier` et `Offre.soumettre` lèvent `RegleMetierException`. `GestionErreurs` affiche un message en français, sans rien modifier | domaine, web |
| Offre inexistante | `OffreIntrouvableException` (application), traduite en message par `GestionErreurs` | application, web |

## 3. Périmètre

**Inclus :**
- la liste des offres de l'entreprise du tuteur ;
- le détail d'une offre, avec son statut ;
- la création, la modification d'un brouillon et la soumission ;
- l'historique de création et de soumission ;
- le dernier motif de refus en lecture seule (Q-13), pour les offres de démonstration comme O1.

**Exclu :**
- publier ou refuser (US-03) ;
- la consultation par les étudiants (US-04) ;
- le passage à POURVUE (US-07) ;
- la suppression d'une offre ;
- l'affichage de l'historique complet ;
- Playwright : US-02 n'est pas un des deux parcours E2E.

## 4. Fichiers concernés, par couche

Les chemins Java sont relatifs à `src/main/java/ma/ensa/stageflow/`.

| Fichier | Créer / Modifier | Contenu prévu |
|---|---|---|
| `domaine/Offre.java` | Modifier (ajouts seulement) | Fabrique statique `creer(titre, description, filiereCiblee, dureeSemaines, lieu, nombrePostes, entreprise)` qui vérifie les contraintes de `donnees.md` (non vide, longueurs, entiers ≥ 1) ; statut BROUILLON, `postesAttribues` à 0. Méthodes `modifier(...)` (6 champs saisis) et `soumettre()` qui vérifient le statut. Aucun setter. Le code existant n'est ni renommé, ni déplacé, ni réordonné (US-03 modifie aussi ce fichier) |
| `domaine/RegleMetierException.java` | Créer si absente | Exception métier (`RuntimeException` avec message), nom et package identiques à ceux d'US-03. Contenu minimal pour limiter les conflits de fusion |
| `domaine/HistoriqueStatut.java` | Modifier (ajout seulement) | Constructeur public `HistoriqueStatut(TypeObjet, Long, String ancien, String nouveau, Utilisateur auteur, Instant, String motif)`, ajouté sans toucher au code existant |
| `persistance/OffreRepository.java` | Modifier (ajout seulement) | `findByEntrepriseOrderByIdDesc(Entreprise)` |
| `persistance/HistoriqueStatutRepository.java` | Modifier (ajout seulement) | Requête du dernier motif de refus d'une offre (`findFirstByObjetTypeAndObjetIdAndMotifIsNotNullOrderByDateHeureDesc`) |
| `application/OffreService.java` | Créer | `@Transactional`, une méthode par cas d'utilisation : `lister`, `consulter`, `creer`, `modifier`, `soumettre`, `filieresDisponibles`. Utilisateur courant relu en base à partir de l'identifiant de session. Contrôle d'appartenance. Écriture de l'historique |
| `application/OffreVue.java` | Créer | Enregistrement en lecture seule (id, titre, description, filière, durée, lieu, postes, statut, dernier motif), pour ne pas passer d'entités à `web` (`open-in-view=false`) |
| `application/OffreIntrouvableException.java` | Créer si absente | Offre inexistante ; nom et package identiques à ceux d'US-03 |
| `web/OffreController.java` | Créer | `/tuteur/offres` (liste, création), `/tuteur/offres/{id}`, `/tuteur/offres/{id}/modifier`, `/tuteur/offres/{id}/soumettre` (POST) |
| `web/OffreForm.java` | Créer | Bean Validation : titre ≤ 150, description ≤ 4000, lieu ≤ 100, durée et postes ≥ 1, filière obligatoire |
| `web/GestionErreurs.java` | Créer | `@ControllerAdvice` qui n'attrape que `RegleMetierException` et `OffreIntrouvableException`. Ni `AccessDeniedException` ni `Exception` : le 403 de Spring Security reste intact |
| `templates/tuteur/offres.html`, `offre-detail.html`, `offre-form.html` | Créer | Liste, détail avec bouton « Soumettre » visible seulement pour un brouillon, formulaire de création et de modification. Interface en français, utilisable au clavier |
| `templates/tuteur/accueil.html` | Modifier | Lien vers « Mes offres » |
| `static/css/style.css` | Modifier | Styles du tableau et des formulaires (à retirer en premier si le temps manque) |
| `config/SecurityConfig.java` | Aucune modification | `/tuteur/**` est déjà réservé au rôle TUTEUR |

**Parallélisme avec US-03 :** pour `Offre`, `HistoriqueStatut` et `OffreRepository`, US-02 n'ajoute que ce dont elle a besoin. Elle ne renomme, ne déplace et ne réordonne rien. `RegleMetierException` et `OffreIntrouvableException` gardent exactement le nom et le package prévus pour US-03.

## 5. Règles métier

- **Transition réalisée :** BROUILLON → SOUMISE uniquement. Toute autre transition est absente de cette story.
- **Où les règles sont vérifiées :**
  - Le domaine (`Offre`) vérifie les transitions, la modification réservée au brouillon et les contraintes des champs, et lève `RegleMetierException`.
  - Le service vérifie que l'offre appartient à l'entreprise du tuteur.
- **Invariants conservés :**
  - `postesAttribues` vaut 0 à la création.
  - L'entreprise n'est pas modifiable après création.
  - La filière ciblée doit exister.
  - Seuls les 6 champs saisis sont modifiables.

## 6. Contrôle des droits (EF-02, ENF-01)

| Qui | Droit |
|---|---|
| Tuteur | Crée, consulte, modifie et soumet les offres de son entreprise |
| Étudiant ou responsable | Refusé par `SecurityConfig` sur `/tuteur/**` : 403 avec la page « Accès refusé » |
| Non connecté | Redirigé vers `/connexion` |
| Tuteur d'une autre entreprise | `OffreService` lève `AccessDeniedException` : 403 avec la page « Accès refusé » d'US-01, sans rien afficher de l'offre (Q-18) |

L'utilisateur vient de la session (`@AuthenticationPrincipal`), jamais d'un champ de formulaire. L'entreprise de l'offre créée est celle du tuteur.

## 7. Historique (RG-02)

- **Création :** entrée vide → BROUILLON, auteur : le tuteur.
- **Soumission :** entrée BROUILLON → SOUMISE, auteur : le tuteur, date et heure du changement.
- **Modification d'un brouillon :** aucun changement de statut, donc pas d'entrée.
- **Classe d'écriture :** `OffreService`, dans la même transaction que le changement.

## 8. Données de démonstration

Aucune modification. O1 (brouillon déjà refusé une fois) permet de tester la modification et la soumission avec `tuteur.atlas`. O2 à O10 permettent de tester les refus (offre non brouillon ou d'une autre entreprise).
Test manuel : `tuteur.atlas` soumet O1 ; `tuteur.rif` tente d'ouvrir O1 et obtient un 403.

## 9. Dépendances Maven nouvelles

Aucune.

## 10. Points tranchés à la validation

1. `OffreVue` est dans `application`, pour ne pas passer d'entités à `web`.
2. `filieresDisponibles()` est dans `OffreService`.
3. Pas de bouton « Enregistrer et soumettre » : création et soumission restent deux actions.
4. Seuls les 6 champs saisis sont modifiables.
5. Exceptions : `RegleMetierException` (domaine) et `OffreIntrouvableException` (application), communes avec US-03 ; `AccessDeniedException` de Spring Security pour l'appartenance ; aucune `TransitionInterditeException` ni `AccesInterditException`.
6. **Durée.** Estimée à environ 2 h 30. En cas de dépassement des 3 heures, retirer d'abord le CSS, puis l'affichage du dernier motif de refus.
