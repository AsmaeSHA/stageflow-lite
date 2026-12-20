# Plan d'implémentation — US-03 : Publier ou refuser une offre soumise
> Validé le 20/12/2026. Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant que responsable de filière, je veux publier ou refuser une offre soumise de ma filière afin de contrôler ce qui est proposé aux étudiants.
Exigences : EF-02, EF-04. Règles : RG-01, RG-02. Dépend d'US-01 seulement, qui est terminée.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1 : publier | `Offre.publier()`, `ServiceValidationOffre.publier`, bouton « Publier » | domaine, application, web, vue |
| CA-2 : refuser avec motif | `Offre.refuser()`, `ServiceValidationOffre.refuser` (motif historisé), formulaire de refus | domaine, application, web, vue |
| CA-2 : refus sans motif | `FormulaireRefus` (`@NotBlank`, 500 caractères au plus) et contrôle dans le domaine ; message affiché, l'offre reste SOUMISE | web, domaine |
| CA-3 : autre filière | contrôle d'appartenance dans le service → 403, en lecture comme en action | application |
| CA-3 : offre non soumise | contrôle de transition dans `Offre` → message, aucune modification | domaine |
| CA-3 : étudiant ou tuteur | règle existante `/responsable/**` de `SecurityConfig` → 403 | config |

## 3. Périmètre
**Inclus :**
- la liste des offres SOUMISE de la filière du responsable ;
- le détail d'une offre de sa filière (une offre non soumise est consultable en lecture seule, sans boutons d'action) ;
- la publication et le refus avec motif ;
- un lien depuis l'accueil du responsable.

**Exclu :** la création, la modification et la soumission d'offres, ainsi que l'affichage du motif au tuteur (US-02) ; la consultation par l'étudiant (US-04) ; le tableau de bord (US-08) ; les notifications.

## 4. Fichiers concernés
Les chemins Java partent de `src/main/java/ma/ensa/stageflow/`.

| Fichier | Action | Contenu prévu |
|---|---|---|
| `domaine/Offre.java` | Modifier | `publier()`, `refuser(motif)` |
| `domaine/RegleMetierException.java` | Créer | transition interdite, motif absent ou trop long |
| `domaine/HistoriqueStatut.java` | Modifier | constructeur d'une entrée (motif compris) |
| `persistance/OffreRepository.java` | Modifier | offres d'une filière par statut |
| `application/ServiceValidationOffre.java` | Créer | lister, consulter, publier, refuser |
| `application/OffreAValider.java` | Créer | record en lecture seule transmis aux vues |
| `application/OffreIntrouvableException.java` | Créer | identifiant inexistant → 404 |
| `web/ValidationOffreController.java` | Créer | les quatre routes ci-dessous |
| `web/FormulaireRefus.java` | Créer | champ `motif` validé |
| `src/main/resources/templates/responsable/offres.html` | Créer | liste, message de confirmation, liste vide |
| `src/main/resources/templates/responsable/offre.html` | Créer | détail ; bouton « Publier » et formulaire de refus si l'offre est SOUMISE |
| `src/main/resources/templates/responsable/accueil.html` | Modifier | lien « Offres à valider » |
| `src/main/resources/static/css/style.css` | Modifier si besoin | liste et messages |

Routes :
- `GET /responsable/offres`
- `GET /responsable/offres/{id}`
- `POST /responsable/offres/{id}/publication`
- `POST /responsable/offres/{id}/refus`

## 5. Règles métier
- **SOUMISE → PUBLIEE** et **SOUMISE → BROUILLON** (avec motif) sont les seuls passages de cette story, vérifiés dans `Offre`.
- **Motif :** non vide, 500 caractères au plus.
- **Filière :** vérifiée dans le service, avant le statut.
- **Deux actions simultanées sur la même offre :** le verrou `version` rejette la seconde, et un message est affiché.

## 6. Contrôle des droits
| Qui | Résultat | Vérifié dans |
|---|---|---|
| Visiteur non connecté | redirection vers la connexion | `SecurityConfig` |
| Étudiant ou tuteur | 403, page « Accès refusé » | `SecurityConfig` |
| Responsable d'une autre filière | 403, en lecture comme en action | `ServiceValidationOffre` (`AccessDeniedException`) |
| Responsable de la filière, offre non SOUMISE | lecture seule ; une action est refusée avec un message, rien ne change | `Offre` |

L'utilisateur vient de la session. Le service relit sa filière en base. La protection CSRF reste active.

## 7. Historique
Chaque publication ou refus ajoute une entrée `HistoriqueStatut`, écrite par `ServiceValidationOffre` dans la même transaction : ancien et nouveau statut, auteur, date et heure, et motif pour un refus. Un échec n'écrit rien.

## 8. Données de démonstration
Aucun changement. O2 (GI, SOUMISE) permet de tester avec `resp.gi`, et `resp.gind` sert à vérifier le 403. O2 est la seule offre soumise : pour essayer la publication puis le refus à la main, il faut arrêter l'application et supprimer `data/` entre les deux.

## 9. Dépendances Maven nouvelles
Aucune.

## 10. Points ouverts
Tranchés à la validation du plan :
1. **Records pour les vues :** `OffreAValider` est placé dans `application`.
2. **Offre non soumise de sa filière :** détail en lecture seule, sans boutons d'action. Une offre d'une autre filière reste en 403.
3. **Conflits avec US-02 :** `RegleMetierException` est créée dans `domaine` sous ce nom exact ; Hasnae la réutilisera. La branche fusionnée en second réconciliera `Offre`, `HistoriqueStatut`, `OffreRepository` et cette exception.
4. **Durée :** risque de dépasser 3 heures jugé faible.
