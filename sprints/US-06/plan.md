# Plan d'implémentation — US-06 : Traiter les candidatures reçues
> Validé le 20/12/2026. Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant que tuteur entreprise, je veux faire avancer les candidatures reçues sur mes offres afin de retenir ou refuser les candidats.
Exigences : EF-02, EF-07. Règle : RG-02. Dépend d'US-01 seulement, qui est terminée.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1 : SOUMISE → EN_ETUDE → RETENUE, historisé | `Candidature.mettreEnEtude()` et `retenir()` ; `ServiceTraitementCandidature.mettreEnEtude/retenir`, qui écrit l'`HistoriqueStatut` ; boutons « Mettre en étude » et « Retenir » | domaine, application, web, vue |
| CA-2 : EN_ETUDE → REFUSEE, historisé | `Candidature.refuser()` ; `ServiceTraitementCandidature.refuser` ; bouton « Refuser » | domaine, application, web, vue |
| CA-2 : passage non prévu (ex. SOUMISE → RETENUE) refusé avec message | contrôle de transition dans `Candidature` → `RegleMetierException`, convertie en message par le contrôleur ; rien n'est modifié | domaine, web |
| CA-3 : candidature d'une autre entreprise, en lecture ou en action | contrôle d'appartenance dans le service (`AccessDeniedException` → 403) | application |
| CA-3 : étudiant ou responsable | règle existante `/tuteur/**` de `SecurityConfig` → 403 | config |

## 3. Périmètre
**Inclus :**
- la liste des candidatures reçues par les offres de l'entreprise du tuteur ;
- le détail d'une candidature (candidat, offre, lettre, statut, historique) ;
- les trois actions « mettre en étude », « retenir » et « refuser » ;
- un lien depuis l'accueil du tuteur.

**Exclu :** l'acceptation et le retrait par l'étudiant, le passage de l'offre à « pourvue » et le retrait automatique des autres candidatures (US-07) ; le tableau de bord (US-08) ; les notifications ; un motif de refus de candidature (absent de donnees.md).

## 4. Fichiers concernés
Les chemins Java partent de `src/main/java/ma/ensa/stageflow/`.

| Fichier | Action | Contenu prévu |
|---|---|---|
| `domaine/Candidature.java` | Modifier | `mettreEnEtude()`, `retenir()`, `refuser()`, avec un contrôle de transition commun levant `RegleMetierException` |
| `persistance/CandidatureRepository.java` | Modifier | `findByOffreEntrepriseIdOrderById(Long idEntreprise)` |
| `persistance/HistoriqueStatutRepository.java` | Modifier | historique d'un objet : `findByObjetTypeAndObjetIdOrderByDateHeure` |
| `application/ServiceTraitementCandidature.java` | Créer | `lister`, `consulter`, `mettreEnEtude`, `retenir`, `refuser` ; contrôle d'entreprise, transition, historique, `@Transactional` |
| `application/CandidatureRecue.java` | Créer | record lecture seule pour les vues (id, nom du candidat, titre de l'offre, lettre, statut, actions possibles, historique) ; la couche web n'importe aucune entité du domaine |
| `application/CandidatureIntrouvableException.java` | Réutiliser | existe déjà sur `origin/main` (US-07) ; elle n'est pas encore sur la branche `us-06` (voir §10) ; jamais recréée en double |
| `web/TraitementCandidatureController.java` | Créer | les cinq routes ci-dessous, `@GetMapping` et `@PostMapping` uniquement (pas de `@RequestMapping`, Sonar java:S3752) ; 404 géré dans le contrôleur (`@ExceptionHandler`), sans `@ControllerAdvice` |
| `templates/tuteur/candidatures.html` | Créer | liste, message de confirmation, liste vide |
| `templates/tuteur/candidature.html` | Créer | détail, historique et boutons selon le statut |
| `templates/tuteur/accueil.html` | Modifier | lien « Candidatures reçues » |
| `static/css/style.css` | Modifier si besoin | styles de la liste |

Routes :
- `GET /tuteur/candidatures`
- `GET /tuteur/candidatures/{id}`
- `POST /tuteur/candidatures/{id}/etude`
- `POST /tuteur/candidatures/{id}/retenue`
- `POST /tuteur/candidatures/{id}/refus`

## 5. Règles métier
Passages permis dans cette story (donnees.md), vérifiés dans `Candidature` : SOUMISE → EN_ETUDE, EN_ETUDE → RETENUE, EN_ETUDE → REFUSEE. Tout autre passage est refusé avec un message (ex. SOUMISE → RETENUE, SOUMISE → REFUSEE, sortie d'un état final).
- **Offre POURVUE :** le tuteur peut encore traiter ses candidatures (Q-17) ; aucun contrôle sur le statut de l'offre.
- **Retenues au-delà des postes :** permis (Q-9) ; aucune limite.
- **Entreprise :** vérifiée dans le service, avant la transition.
- **Concurrence (risque connu, pas de verrou) :** `Candidature` n'a pas de `version` et donnees.md reste inchangé. Si un tuteur change le statut pendant qu'un étudiant retire ou accepte (US-07), la dernière écriture peut écraser l'autre. Ce risque sera repris dans le bilan.

## 6. Contrôle des droits (EF-02, ENF-01)
| Qui | Résultat | Vérifié dans |
|---|---|---|
| Visiteur non connecté | redirection vers la connexion | `SecurityConfig` |
| Étudiant ou responsable | 403, page « Accès refusé » | `SecurityConfig` (`/tuteur/**`) |
| Tuteur d'une autre entreprise | 403, en lecture comme en action | `ServiceTraitementCandidature` (`AccessDeniedException`) |
| Tuteur de la bonne entreprise, transition non permise | message d'erreur, rien ne change | `Candidature` |

L'utilisateur vient de la session ; le service relit son entreprise en base. CSRF reste actif. Masquer un bouton n'a aucun rôle de sécurité.

## 7. Historique (RG-02)
Chaque changement de statut (SOUMISE → EN_ETUDE, EN_ETUDE → RETENUE, EN_ETUDE → REFUSEE) ajoute une entrée `HistoriqueStatut` (objetType CANDIDATURE, ancien et nouveau statut, tuteur comme auteur, date et heure, motif vide), écrite par `ServiceTraitementCandidature` dans la même transaction. Un échec n'écrit rien.

## 8. Données de démonstration
Aucune modification.
- **tuteur.atlas :** C8 SOUMISE (O7), C5 EN_ETUDE et C3 RETENUE (O3), C2 RETIREE (O3).
- **tuteur.rif :** C4 SOUMISE (O4), C9 EN_ETUDE (O8), C7 SOUMISE (O6), C6 REFUSEE (O4), C1 ACCEPTEE (O5).

**Essai réel en fin de sprint :** tuteur.atlas met C8 en étude puis la retient ; tuteur.rif reçoit un 403 sur C8.

## 9. Dépendances Maven nouvelles
Aucune.

## 10. Points ouverts
1. **Concurrence :** acceptée sans verrou (voir §5), à reprendre dans le bilan.
2. **Détail :** affiche la lettre, le nom affiché du candidat et l'historique. Les statuts finaux (et RETENUE) sont consultables sans bouton.
3. **Exception 404 :** `CandidatureIntrouvableException` est sur `origin/main` mais pas sur `us-06`. Avant l'étape de code, il faudra intégrer `origin/main` dans la branche (décision du binôme), car US-07 modifie aussi `Candidature`, `StatutCandidature` et `CandidatureRepository` : risque de conflit de fusion.
4. **Risque de durée :** le plan tient en 3 heures. Sinon, on retire l'historique du détail et la requête associée.
