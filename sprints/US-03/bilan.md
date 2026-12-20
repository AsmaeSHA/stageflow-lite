# Bilan — US-03 : Publier ou refuser une offre soumise

- Statut : Terminée
- Pilote : AS   Validatrice : IK
- Exigences couvertes : EF-02, EF-04, RG-01, RG-02

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 6 | 6 | 6 | 0 |
| Intégration (MockMvc, sécurité) | 21 | 21 | 21 | 0 |
| Bout en bout (Playwright) | 0 | 0 | — | — |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Tests de tout le projet : 88 exécutions réussies sur 88 (certains tests sont paramétrés). Couverture JaCoCo `domaine` + `application` : 96,7 % des lignes.
Navigation au clavier (ENF-04), vérifiée à la main par AS sur le détail d'O2 (Tab jusqu'au champ motif puis aux boutons).

## SonarQube — nouveau code (PR #8)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 99,0 % | 0,0 % |

## Écarts avec le plan
- `FormulaireRefus` convertit les `CRLF` en un caractère avant le contrôle des 500 (T-US03-19).
- Limite de 500 écrite dans `Offre` et dans `FormulaireRefus`, pour que `web` ne dépende pas d'une entité.
- Méthode `OffreAValider.estSoumise()` ajoutée pour la vue.

## Contrôle humain
- Décisions sur ce sprint (hors bilan) : 3 VALIDÉ, 3 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 0 À REPRENDRE (`validations.md`, complété par la conversation).
- Défauts interceptés par le binôme : aucun résultat à reprendre. Précisions à la validation : routes explicites (`java:S3752`), 404 local au contrôleur, aucun setter sur `HistoriqueStatut`.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| Environ 47 min (15:09 à 15:56 environ) | 20 à la rédaction (19 jusqu'à la demande de bilan) | non mesuré |

Compteurs Claude Code (`/usage`) : session 9 % → 24 % ; semaine 35 % → 37 % ; coût estimé 2,05 $ ; temps de calcul de l'agent 5 min 56 s. `claude-haiku-5-5` apparaît aussi (0,0001 $, tâche de fond de Claude Code, négligeable).

## Pour la suite
- Violation `web` → `Offre` (`FormulaireRefus`) trouvée par l'agent après l'essai réel et corrigée ; ArchUnit ne l'avait pas détectée. Ajouter une règle R7 dans un sprint futur.
- US-02 : la branche fusionnée en second réconcilie `Offre`, `HistoriqueStatut`, `OffreRepository` et `RegleMetierException`.
- O2 est la seule offre soumise de démonstration : réinitialiser `data/` pour rejouer publication puis refus.
