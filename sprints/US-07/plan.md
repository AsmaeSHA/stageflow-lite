# Plan d'implémentation — US-07 : Accepter ou retirer une candidature
> Validé le 20/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant qu'étudiant, je veux accepter une candidature retenue ou retirer une candidature afin de conclure mon stage ou de renoncer à une offre.
Couvre EF-02, EF-08, EF-09, RG-01 et RG-02. Elle ne dépend que d'US-01, qui est terminée.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise (classe, méthode, vue) | Couche |
|---|---|---|
| CA-1 : accepter, retirer les autres candidatures actives, attribuer un poste, historiser | `Candidature.accepter()`, `Candidature.retirerAutomatiquement()`, `Offre.attribuerPoste()`, `ServiceCandidature.accepter` | domaine, application |
| CA-2 : dernier poste → « pourvue », sinon « publiée » | `Offre.attribuerPoste()` passe à POURVUE si tous les postes sont attribués ; le service historise ce passage | domaine, application |
| CA-3 : plus de poste → refus, la candidature reste « retenue » | `Offre.attribuerPoste()` lève `RegleMetierException`, la transaction est annulée et le message s'affiche | domaine, web |
| CA-4 : retrait depuis « soumise » ou « en étude » seulement | `Candidature.retirer()`, `ServiceCandidature.retirer` | domaine, application |
| CA-5 : candidature d'un autre étudiant refusée | contrôle de propriété commun à la consultation, l'acceptation et le retrait ; page de détail | application, vues |

CA-2 et CA-3 sont couverts par les tests automatisés seulement (voir section 8).

## 3. Périmètre
- **Inclus :** consultation d'une de ses candidatures, acceptation, retrait.
- **Exclu :** traitement par le tuteur (US-06), tableau de bord (US-08), notifications, annulation d'une acceptation.

## 4. Fichiers concernés, par couche
| Fichier | Créer / Modifier | Contenu prévu |
|---|---|---|
| `domaine/Candidature.java` | Modifier | `accepter()`, `retirer()`, `retirerAutomatiquement()` |
| `domaine/Offre.java` | Modifier | `attribuerPoste()` |
| `application/ServiceCandidature.java` | Modifier | `consulterCandidature`, `accepter`, `retirer` |
| `application/CandidatureDeposee.java` | Modifier | ajout de `id`, de la lettre et des indicateurs « acceptable » et « retirable » |
| `application/CandidatureIntrouvableException.java` | Créer | identifiant inexistant → 404 |
| `web/CandidatureController.java` | Modifier | `GET /etudiant/candidatures/{id}`, `POST /etudiant/candidatures/{id}/acceptation`, `POST /etudiant/candidatures/{id}/retrait`, messages |
| `templates/etudiant/candidatures.html` | Modifier | un lien « Consulter » par ligne, aucun bouton d'action (T-US05-24 reste valable sans modification) |
| `templates/etudiant/candidature.html` | Créer | détail, messages, boutons selon le statut, avertissement que l'acceptation retire les autres candidatures |

Persistance et configuration : inchangées.

## 5. Règles métier
- **Accepter :** RETENUE → ACCEPTEE, seulement s'il reste un poste sur l'offre.
- **Retrait manuel :** SOUMISE ou EN_ETUDE → RETIREE.
- **Retrait automatique :** SOUMISE, EN_ETUDE ou RETENUE → RETIREE.
- **Offre :** PUBLIEE → POURVUE quand `postesAttribues = nombrePostes`.
- Les transitions et les invariants sont vérifiés dans le domaine ; tout autre passage est refusé.
- L'acceptation est une seule transaction, entièrement appliquée ou annulée.
- `accepter` et `retirer` verrouillent d'abord l'étudiant (`findAvecVerrouByIdentifiant`, déjà utilisé par `candidater`).
- Deux acceptations simultanées du dernier poste : `Offre.version` fait échouer la seconde, avec un message (Q-19).
- Le service garde son nom actuel, `ServiceCandidature` (`architecture.md` écrit `CandidatureService` : écart à noter dans le bilan).

## 6. Contrôle des droits (EF-02, ENF-01)
- Seul l'étudiant propriétaire peut consulter, accepter ou retirer. `ServiceCandidature` le vérifie à partir de l'utilisateur de la session.
- Un autre étudiant reçoit un 403 avec la page de refus.
- Tuteurs et responsables sont déjà refusés sur `/etudiant/**` par `SecurityConfig`.
- Un visiteur non connecté est redirigé vers la connexion.

## 7. Historique (RG-02)
`ServiceCandidature` écrit, avec l'étudiant comme auteur et dans la même transaction :
- l'acceptation ;
- chaque retrait, manuel ou automatique, avec son ancien statut ;
- le passage de l'offre à POURVUE, le cas échéant.

## 8. Données de démonstration
Aucune modification (ni des données, ni de `donnees.md`).
- **CA-1 (à la main) :** `etu.gi2` accepte C3 (offre O3), ce qui retire C4, C8 et C9. O3 reste publiée, car il lui reste un poste.
- **CA-4 (à la main) :** `etu.gi2` peut retirer C4, C8 ou C9.
- **CA-2 et CA-3 :** les données de démonstration ne permettent pas de les jouer à la main ; ils sont couverts par les tests automatisés seulement.

## 9. Dépendances Maven nouvelles
Aucune.

## Test de bout en bout
Le test Playwright « accepter un stage » (classe `*E2ETest`) est obligatoire (`architecture.md`). Il réutilise l'installation de Chromium existante (`PLAYWRIGHT_BROWSERS_PATH`). Il sera détaillé dans le plan de tests.

## 10. Points ouverts
- **Pour US-06 et le bilan :** `Candidature` n'a pas de verrou de version. Un traitement par le tuteur au même moment qu'un retrait ou qu'une acceptation pourrait écraser le changement. Rien n'est modifié dans cette story.
- **Pour le bilan :** écart de nom `ServiceCandidature` / `CandidatureService` avec `architecture.md`.
- **Durée :** le plan tient dans les 3 heures, test de bout en bout compris.
