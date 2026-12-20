# Bilan — US-07 : Accepter ou retirer une candidature

- Statut : Terminée
- Pilote : AS   Validatrice : CH
- Exigences couvertes : EF-02, EF-08, EF-09, RG-01, RG-02

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 9 | 9 | 9 | 0 |
| Intégration (MockMvc, sécurité) | 25 | 25 | 25 | 0 |
| Bout en bout (Playwright) | 2 | 2 | 2 | 0 |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔, CA-4 ✔, CA-5 ✔ (CA-2 et CA-3 par les tests automatisés seulement).
Tests de tout le projet : 323 exécutions réussies sur 323. Couverture JaCoCo `domaine` + `application` : 100 % des lignes, 98,1 % des branches.
Navigation au clavier (ENF-04), vérifiée à la main par AS, au clavier seul : connexion, « Mes candidatures », « Consulter » sur C3, « Accepter ».

## SonarQube — nouveau code (PR #12)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 100 % | 0,0 % |

1121 lignes nouvelles : 180 de Java principal, 941 de tests.

## Écarts avec le plan
- `StatutCandidature.estRetirable()` ajouté, pour que la page et le domaine appliquent la même règle.
- `CandidatureDeposee` a `id` en plus d'`idOffre` ; `idOffre`, d'abord remplacé, a été rétabli (un test d'US-05 ne compilait plus).
- Le service reste `ServiceCandidature`, alors qu'`architecture.md` écrit `CandidatureService`.
- `clean` ajouté à la commande de la sous-étape 4.
- `JAVA_HOME` pointait sur le JDK 17 : JDK 21 et `PLAYWRIGHT_BROWSERS_PATH` définis commande par commande.

## Contrôle humain
- Décisions sur ce sprint (hors bilan) : 3 VALIDÉ, 4 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 1 À REPRENDRE (comptées dans la conversation ; recopiées dans la PR #12 par CH).
- Défauts interceptés par le binôme : caractère invisible dans le nom du T-US07-24 (plan de tests) ; ce même test interdisait tout bouton sur la page, dont « Se déconnecter » (À REPRENDRE).

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| Environ 32 min (19:40 à 20:12 environ ; session réelle : 30 min 23 s avant le bilan) | 21 jusqu'à la demande de bilan | non mesuré |

Compteurs Claude Code (`/usage`) : session 0 % → 17 % (fenêtre de 5 h ouverte à 19:40) ; semaine 45 % → 48 % ; coût estimé 2,38 $ ; temps de calcul de l'agent 7 min 7 s. Ces pourcentages incluent aussi l'usage du chat Claude.

## Pour la suite
- US-06 : `Candidature` n'a pas de verrou de version ; un traitement par le tuteur pendant un retrait ou une acceptation pourrait écraser le changement.
- US-06 : les tests forcent les statuts « retenue » et « en étude » avec `ReflectionTestUtils`.
- Limite de T-US07-20 : il prouve qu'un seul étudiant obtient le dernier poste, pas lequel des deux garde-fous a agi.
- `validations.md` : lignes de l'US-07 à ajouter.
