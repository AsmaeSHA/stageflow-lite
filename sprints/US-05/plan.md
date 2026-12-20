# Plan d'implémentation — US-05 : Candidater à une offre
> Validé le 20/12/2026, avec modifications. Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant qu'étudiant, je veux candidater à une offre publiée de ma filière avec une lettre de motivation afin de postuler à un stage.

Exigences : EF-02, EF-06. Règle : RG-03. Elle dépend seulement d'US-01, qui est terminée.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1 : candidature « soumise » | `Candidature.soumettre(...)`, `ServiceCandidature.candidater`, formulaire sur le détail de l'offre | domaine, application, web, vue |
| CA-2 : déjà candidaté, ou 5 actives | contrôles dans `Candidature.soumettre`, `StatutCandidature.estActive()`, message sur la page de l'offre | domaine, web |
| CA-3 : offre non publiée ou autre filière | contrôle dans le service → 403 ; même règle revérifiée dans le domaine | application, domaine |
| CA-3 : tuteur ou responsable | règle existante `/etudiant/**` → 403 | config |
| CA-4 : stage déjà accepté | contrôle dans `Candidature.soumettre`, avec message | domaine |

## 3. Périmètre
**Inclus :**
- une liste minimale des offres publiées de la filière (titres et liens, sans recherche ni filtre) ;
- le détail d'une offre avec le formulaire de candidature ;
- une liste en lecture seule « Mes candidatures », où l'on arrive après l'envoi (déroulé d'`architecture.md`) ;
- les liens depuis l'accueil étudiant ;
- le test de bout en bout Playwright « candidater » (obligatoire, `architecture.md`).

**Exclu :** recherche par mot-clé et lieu (US-04), traitement par le tuteur (US-06), acceptation et retrait (US-07), tableau de bord (US-08).

L'US-04 complétera la liste des offres avec la recherche, sur la même route (`GET /etudiant/offres`) et le même gabarit (`etudiant/offres.html`), sans en créer une deuxième. L'US-07 ajoutera les actions à « Mes candidatures ».

## 4. Fichiers concernés
Les chemins Java partent de `src/main/java/ma/ensa/stageflow/`, les gabarits et le style de `src/main/resources/`.

| Fichier | Action | Contenu prévu |
|---|---|---|
| `domaine/StatutCandidature.java` | Modifier | `estActive()` |
| `domaine/Candidature.java` | Modifier | `soumettre(etudiant, offre, lettre, candidaturesExistantes)` |
| `persistance/CandidatureRepository.java` | Modifier | candidatures d'un étudiant |
| `persistance/UtilisateurRepository.java` | Modifier | lecture verrouillée de l'étudiant (voir §5) |
| `application/ServiceCandidature.java` | Créer | offres ouvertes, consulter, candidater, mes candidatures |
| `application/OffreOuverte.java`, `application/CandidatureDeposee.java` | Créer | records en lecture seule pour les vues |
| `web/CandidatureController.java` | Créer | routes ci-dessous |
| `web/FormulaireCandidature.java` | Créer | `@NotBlank`, 4000 caractères au plus, CRLF compté pour un |
| `templates/etudiant/offres.html`, `offre.html`, `candidatures.html` | Créer | liste, détail avec formulaire, mes candidatures |
| `templates/etudiant/accueil.html` | Modifier | deux liens |
| `static/css/style.css` | Modifier si besoin | mise en forme |

Routes :
- `GET /etudiant/offres`
- `GET /etudiant/offres/{id}`
- `POST /etudiant/offres/{id}/candidature`
- `GET /etudiant/candidatures`

`OffreRepository`, `OffreIntrouvableException`, `RegleMetierException` et le constructeur d'`HistoriqueStatut` sont réutilisés tels quels.

## 5. Règles métier
- **Seul passage :** (création) → SOUMISE.
- **Dans le domaine :** rôle étudiant, offre PUBLIEE de sa filière, lettre valide, puis, dans cet ordre : aucun stage accepté, pas de candidature sur cette offre, moins de 5 candidatures actives.
- **Envois simultanés :** le service verrouille la ligne de l'étudiant le temps de la transaction. Deux envois en parallèle ne peuvent donc pas dépasser la limite de 5 ni créer un doublon.

## 6. Contrôle des droits
| Qui | Résultat | Vérifié dans |
|---|---|---|
| Visiteur | redirection vers la connexion | `SecurityConfig` |
| Tuteur ou responsable | 403 | `SecurityConfig` |
| Étudiant, offre d'une autre filière, non publiée ou devenue pourvue | 403, en lecture comme à l'envoi (Q-18) | `ServiceCandidature` |
| Étudiant, offre inexistante | 404 | `ServiceCandidature` |

L'étudiant vient toujours de la session, et « Mes candidatures » ne contient que les siennes. La protection CSRF reste active.

## 7. Historique (RG-02)
`ServiceCandidature` ajoute, dans la même transaction, une entrée CANDIDATURE : ancien statut vide → SOUMISE, auteur l'étudiant. Un refus n'écrit rien.

## 8. Données de démonstration
Aucun changement :
- **CA-1 puis limite de 5 :** `etu.gi2` candidate à O9, puis à O10.
- **Doublon :** `etu.gi2` sur O3.
- **Stage accepté :** `etu.gi1` sur O4.
- **Autre filière :** `etu.gi1` sur O6.

## 9. Dépendances Maven nouvelles
Aucune (Playwright est déjà déclaré dans `pom.xml`).

## 10. Points ouverts
Tranchés à la validation du plan :
1. **Liste des offres :** gardée, minimale ; l'US-04 la complétera sur la même route et le même gabarit.
2. **« Mes candidatures » :** gardée, en lecture seule.
3. **Offre non publiée, d'une autre filière ou devenue pourvue :** 403 (Q-18), en lecture comme à l'envoi.
4. **Test de bout en bout « candidater » :** obligatoire. L'installation du navigateur sera précisée dans le plan de tests, sans aucun binaire de navigateur versionné. Le repli (retirer « Mes candidatures » et rediriger vers la page de l'offre) n'est autorisé qu'en cas de dépassement réel des 3 heures, et devra être noté dans le bilan.
5. **Conflits avec l'US-02 et l'US-04 :** la branche fusionnée en second réconciliera.
