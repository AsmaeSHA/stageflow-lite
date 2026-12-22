# Bilan — US-09 : Date limite de candidature

- Statut : Terminée
- Pilote : AS   Validatrice : CH
- Exigences couvertes : DC-01 (complète EF-03, EF-05, EF-06), EF-02 (RG-01 et RG-02 : aucun nouveau changement de statut)

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 4 | 4 | 4 | 0 |
| Intégration (MockMvc, sécurité) | 20 | 20 | 20 | 0 |
| Bout en bout (Playwright) | 0 (sans objet pour cette story) | 0 | 0 | 0 |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔, CA-4 ✔.
Les 24 tests d'US-09 font 32 exécutions (cas paramétrés).
Tests de tout le projet : 432 réussis sur 432, dont les 4 de bout en bout. Couverture JaCoCo de `domaine` et `application` : 99,8 % des lignes, 97,2 % des branches.
Essai réel par requêtes HTTP (port 8099, base neuve) : 14 contrôles sur 14.
Vérification au clavier (AS) : offre créée avec la date limite saisie au clavier, affichée 31/12/2026.

## SonarQube — nouveau code (PR #15)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 100 % | 0,0 % |

838 lignes de nouveau code.

## Écarts avec le plan
- `creer` et `modifier` : les anciennes et nouvelles signatures passent par des méthodes privées, au lieu que l'ancienne appelle la nouvelle (évite un appel interne `@Transactional`) ; `plan.md` n'a pas été modifié.
- Utilitaire de test `FabriqueOffres` ajouté, non prévu au plan de tests ; d'abord nommé `OffresDeTest`, renommé à cause de java:S2187.
- T-US09-22 corrigé après l'écriture du code : `model().attributeDoesNotExist` est impossible sur un refus transféré ; remplacé par la vérification qu'aucun `ModelAndView` n'est produit.
- Disque `C:` plein : une relance de Sonar a échoué au démarrage de Playwright, puis réussi avec `TEMP` sur `D:`.

## Contrôle humain
- Décisions sur ce sprint (hors bilan, comptées dans la conversation) : 5 VALIDÉ, 5 VALIDÉ AVEC MODIFICATIONS, 8 ACCEPTÉ, 2 À REPRENDRE.
- Défauts et exigences relevés par le binôme : texte de DC-01 mot pour mot ; horloge injectable et commune ; page 403 existante ; gestionnaire limité à l'exception de date ; `HorlogeFigee` isolée ; pas d'appel interne `@Transactional` ; tests de bout en bout réellement exécutés ; vérification de remplacement exigée pour T-US09-22 ; Blocker Sonar à corriger.
- Incident : une modification refusée par erreur à l'étape documents, puis refaite.
- `validations.md` et `AI_LOG.md` : les lignes d'US-09 seront ajoutées sur `main` par la validatrice (CH) et la pilote (AS) après la fusion de la PR #15.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| Environ 1 h 12 min (21:40 à 22:52) | environ 30 | non mesuré |

Compteurs `/usage` : session 4 % → 18 % ; semaine 3 % → 5 % ; coût estimé 3,57 $ ; temps de calcul de l'agent 9 min 52 s. La promotion « 2x » rend ces pourcentages non comparables à ceux des autres sprints.

## Pour la suite
- Une candidature envoyée après la date donne la page 403 et la lettre est perdue (accepté).
- Supprimer `data/` pour charger les dates de démonstration ; O10 n'est ouverte que le jour du chargement.
- Les anciennes signatures de `creer` et `modifier` ne servent qu'aux tests existants ; `modifier` ainsi appelée vide la date.
- Libérer de la place sur `C:`.
