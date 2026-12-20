# Plan d'implémentation — US-08 : Tableau de bord du responsable de filière
> Validé le 20/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant que responsable de filière, je veux consulter un tableau de bord de ma filière afin de suivre les offres, les candidatures et le placement.
Couvre EF-02 et EF-10. Elle ne dépend que d'US-01, qui est terminée. Elle est en lecture seule : aucun statut ne change, donc RG-01 et RG-02 ne s'appliquent pas.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise (classe, méthode, vue) | Couche |
|---|---|---|
| CA-1 : nombre d'offres par statut et nombre de candidatures sur ces offres | `ServiceTableauDeBord.consulter` utilise `OffreRepository.compterParStatut(idFiliere)` et `CandidatureRepository.compterParStatutPourFiliere(idFiliere)`. Le résultat est un record `TableauDeBord` (total et ventilation par statut). La vue `responsable/tableau-de-bord.html` l'affiche. | persistance, application, vues |
| CA-2 : taux de placement = étudiants distincts ayant accepté / étudiants de la filière, 0 % sans étudiant | `UtilisateurRepository.countByFiliereIdAndRole` pour le dénominateur. `CandidatureRepository.compterEtudiantsAyantAccepte(idFiliere)` pour le numérateur : étudiants distincts de la filière ayant au moins une candidature ACCEPTEE, quelle que soit la filière ciblée par l'offre. `TableauDeBord.tauxPlacement()` renvoie 0 si le dénominateur est 0. | persistance, application |
| CA-3 : tableau de bord d'une autre filière refusé ; étudiant et tuteur refusés | Rôle RESPONSABLE exigé par la règle `/responsable/**` existante de `SecurityConfig`. `ServiceTableauDeBord` compare la filière demandée à celle du responsable connecté et lève `AccessDeniedException` (page 403 existante). | config (inchangée), application |

## 3. Périmètre
- **Inclus :**
  - le tableau de bord en lecture seule, calculé à chaque affichage (Q-20) ;
  - l'URL `/responsable/filieres/{idFiliere}/tableau-de-bord` ;
  - la redirection depuis `/responsable/tableau-de-bord` vers la filière du responsable connecté ;
  - un lien depuis l'accueil du responsable.
- **Exclu :**
  - toute modification de données, graphiques, export et cache ;
  - la liste détaillée des offres ou des candidatures ;
  - les tableaux de bord pour les autres rôles.

## 4. Fichiers concernés, par couche
| Fichier | Créer / Modifier | Contenu prévu |
|---|---|---|
| `persistance/OffreRepository.java` | Modifier | `compterParStatut(idFiliere)` : JPQL `group by o.statut`, paires (statut, nombre) |
| `persistance/CandidatureRepository.java` | Modifier | `compterParStatutPourFiliere(idFiliere)` : candidatures dont l'offre cible la filière, groupées par statut. `compterEtudiantsAyantAccepte(idFiliere)` : `count(distinct etudiant)` avec statut ACCEPTEE, pour les étudiants appartenant à la filière (filière de l'offre sans importance). |
| `persistance/UtilisateurRepository.java` | Modifier | `countByFiliereIdAndRole(idFiliere, Role)` |
| `application/TableauDeBord.java` | Créer | Record de types simples (nombres, `String`, énumérations du domaine `StatutOffre` et `StatutCandidature`), aucune entité : code et nom de la filière, offres par statut (4 statuts, 0 si absent), candidatures par statut (6 statuts) et leur total, nombre d'étudiants, nombre d'étudiants placés, `tauxPlacement()` |
| `application/ServiceTableauDeBord.java` | Créer | `@Transactional(readOnly = true)`. `consulter(idFiliere, identifiant)` charge le responsable, vérifie que la filière demandée est la sienne, agrège les comptages. `idFiliereDe(identifiant)` sert à la redirection. |
| `application/FiliereIntrouvableException.java` | Créer | Aucune exception équivalente n'existe sur `main` (vérifié : seules `OffreIntrouvableException`, `CandidatureIntrouvableException` et `RegleMetierException` existent). Identifiant inexistant → 404. |
| `web/TableauDeBordController.java` | Créer | `@GetMapping` uniquement (pas de `@RequestMapping`, Sonar java:S3752). `GET /responsable/filieres/{idFiliere}/tableau-de-bord` et `GET /responsable/tableau-de-bord` (redirection). 404 géré dans le contrôleur par `@ExceptionHandler`, sans `@ControllerAdvice`. Aucune entité du domaine importée dans `web`. |
| `templates/responsable/tableau-de-bord.html` | Créer | Tableaux « Offres par statut » et « Candidatures par statut » (avec total), nombre d'étudiants, étudiants placés, taux avec une décimale (« 33,3 % »). Sans JavaScript, utilisable au clavier (ENF-04). |
| `templates/responsable/accueil.html` | Modifier | Ajout du lien « Tableau de bord » |

Domaine et configuration ne changent pas. Les dépendances de couches respectent architecture.md : `web` → `application` → domaine et persistance.

## 5. Règles métier
- Aucune transition de statut.
- Une candidature est comptée « sur les offres de la filière » si `offre.filiereCiblee` est cette filière.
- Taux de placement (donnees.md, Q-11) : numérateur = étudiants distincts de la filière ayant au moins une candidature ACCEPTEE, quelle que soit la filière ciblée par l'offre ; dénominateur = étudiants de la filière ; 0 % sans étudiant. Le taux est calculé en décimal et arrondi à une décimale à l'affichage seulement.
- La règle « 0 % si aucun étudiant » est portée par `TableauDeBord.tauxPlacement()` (couche application, testable sans Spring).

## 6. Contrôle des droits (EF-02, ENF-01)
| Qui | Résultat | Où c'est vérifié |
|---|---|---|
| Responsable, sa filière | Autorisé | — |
| Responsable, une autre filière | Refusé : 403 avec la page « accès refusé », rien d'affiché | `ServiceTableauDeBord` (application) |
| Étudiant ou tuteur | Refusé : 403 | `SecurityConfig` : `/responsable/**` → `hasRole(RESPONSABLE)` |
| Non connecté | Redirigé vers la connexion | `SecurityConfig` |

L'utilisateur courant vient de la session, jamais d'un paramètre. Le contrôle ne repose pas sur la vue.

## 7. Historique (RG-02)
Sans objet : la story ne change aucun statut.

## 8. Données de démonstration
Aucun ajout ni modification. Valeurs attendues pour la vérification manuelle :
- **GI** (connexion `resp.gi`) :
  - offres : 1 brouillon, 1 soumise, 6 publiées, 1 pourvue ;
  - candidatures sur ses offres : 8 (C1 à C6, C8 et C9) ;
  - étudiants : 3, dont 1 placé (etu.gi1), soit un taux de 33,3 %.
- **GIND** (connexion `resp.gind`) :
  - offres : 1 publiée ;
  - candidatures : 1 (C7) ;
  - étudiants : 1, aucun placé, soit un taux de 0 %.
- Le cas « filière sans étudiant → 0 % » sera testé automatiquement avec une filière créée par le test.

**Essai réel en fin de sprint :**
- `resp.gi` voit les valeurs ci-dessus (taux 33,3 %) ;
- `resp.gind` voit 0 % ;
- `resp.gind` reçoit un 403 sur le tableau de bord de GI ;
- `etu.gi1` et `tuteur.atlas` reçoivent un 403.

## 9. Dépendances Maven nouvelles
Aucune.

## 10. Points ouverts
- Points tranchés à la validation : URL avec redirection, total et ventilation des candidatures, taux à une décimale.
- **Risque de délai :** la story est de taille modeste et tient dans les 3 heures. En cas de dépassement, repli prévu : retrait de la redirection `/responsable/tableau-de-bord` et de la ventilation des candidatures par statut (il resterait le total). Le repli serait noté dans le bilan.
