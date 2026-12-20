# Bilan — US-08 : Tableau de bord du responsable de filière

- Statut : Terminée
- Pilote : HA   Validatrice : CH
- Exigences couvertes : EF-02, EF-10 (RG-01 et RG-02 sans objet : story en lecture seule)

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 4 | 4 | 4 | 0 |
| Intégration (MockMvc, sécurité) | 22 | 22 | 22 | 0 |
| Bout en bout (Playwright) | 0 (sans objet pour cette story) | 0 | 0 | 0 |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Les 22 tests d'intégration font 23 exécutions (T-US08-23 est paramétré).
Tests de tout le projet : 400 réussis sur 400. Couverture JaCoCo : `application` 99,6 % des lignes (98,0 % des instructions), `domaine` 100 % des lignes ; couverture des branches : non mesuré.
Essai réel sur base en mémoire et port libre : resp.gi voit 33,3 % ; resp.gind voit 0,0 % ; resp.gind, etu.gi1 et tuteur.atlas reçoivent un 403 sur la filière 1.

## SonarQube — nouveau code (PR #14)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 100 % | 0,0 % |

660 lignes de nouveau code.

## Écarts avec le plan
- Contrôle du rôle RESPONSABLE dans `ServiceTableauDeBord`, validé avec le plan de tests ; `plan.md` n'a pas été modifié.
- Les tests T-US08-09 à T-US08-11 insèrent leurs candidatures ACCEPTEE par `JdbcTemplate` : le domaine interdit de construire ces états (Q-10).
- L'essai réel s'est fait par requêtes HTTP ; le contrôle visuel et au clavier (ENF-04) reste manuel et n'a pas été fait par l'agent.

## Contrôle humain
- Décisions sur ce sprint : 1 VALIDÉ, 5 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 0 À REPRENDRE (hors acceptation du bilan lui-même)
- Défauts interceptés par le binôme (tirés de la conversation ; lignes de validations.md à ajouter par l'équipe) :
  - numérateur du taux : les étudiants de la filière comptent quelle que soit la filière de l'offre acceptée ;
  - vérifier qu'aucune exception équivalente n'existe avant de créer `FiliereIntrouvableException` ;
  - nom de méthode de test contenant une apostrophe, renommé `neProposeAucuneRouteDEcriture` ;
  - T-US08-09 construit un état impossible (Q-10), à préciser dans son scénario ;
  - format du taux avec une espace ordinaire (« 33,3 % ») ;
  - commande Sonar sur une seule ligne, sans `^`.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| 25 min (21:04 → 21:29) | 20 | 58 (coût estimé 2,52 $ ; session 22 % → 34 %, semaine 24 % → 26 %, usage du chat hors Claude Code inclus) |

## Pour la suite
- Contrôle visuel et au clavier de la page du tableau de bord, à faire à la main.
- Les insertions SQL de T-US08-09 à T-US08-11 dépendent des noms de colonnes de la table `candidature`.
- US-08 est la dernière story de l'ordre des sprints : aucune story suivante n'en dépend.
