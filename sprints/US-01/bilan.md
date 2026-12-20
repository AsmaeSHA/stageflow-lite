# Bilan — US-01 : Connexion, rôles et données de démonstration

- Statut : Terminée
- Pilote : AS   Validatrice : IK
- Exigences couvertes : EF-01, EF-02 (contrôle par rôle seulement). Aucune RG rattachée ; les données de démonstration respectent RG-01 à RG-03.

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 6 | 6 | 6 | 0 |
| Intégration (MockMvc, sécurité) | 25 | 25 | 25 | 0 |
| Bout en bout (Playwright) | 0 | 0 | — | — |
| Architecture (ArchUnit) | 6 | 6 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Tests de tout le projet : 52 exécutions réussies sur 52 (certains tests sont paramétrés). Couverture JaCoCo `domaine` + `application` à l'étape 4 : 89,2 % des lignes.
Navigation au clavier (ENF-04), vérifiée par AS : connexion possible au clavier seul.

## SonarQube — nouveau code (PR #7)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 92,3 % | 0,0 % |

Première analyse en échec : une vulnérabilité mineure (`java:S3752`), corrigée.

## Écarts avec le plan
- Socle Maven créé dès l'écriture des tests, pour pouvoir les lancer.
- `/acces-refuse` ouverte sans connexion et limitée à GET et POST.
- Redirection de `/` ajoutée (classe `Accueils`, tests 35 et 36), après un À REPRENDRE.
- Test 37 ajouté avec la correction SonarQube ; `.sonar/` ajouté au `.gitignore`.
- Tests 13 à 16 sans `@WithUserDetails`.
- 3 échecs réseau avant la première analyse SonarQube.

## Contrôle humain
- Décisions sur ce sprint (hors bilan) : 5 VALIDÉ, 3 VALIDÉ AVEC MODIFICATIONS, 7 ACCEPTÉ, 1 À REPRENDRE (`validations.md`, complété par la conversation pour les décisions non encore notées).
- Défauts ou risques relevés par le binôme : chemin JDK à ne pas versionner, conflits d'`id` après les données de démo, 403 après un POST refusé, page d'erreur sur `/`, PR #5 fusionnée par erreur puis annulée.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| 2 h 19 min (12:23 à 14:45 environ) | 23 à la rédaction (22 jusqu'à la demande de bilan) | non mesuré |

Compteurs Claude Code (`/usage`) : semaine 28 % → 34 % ; session 32 % à 12:25, puis fenêtre réinitialisée à 14:40 (non comparable) ; coût estimé 3,04 $ ; temps de calcul de l'agent 13 min 16 s.

## Pour la suite
- Contrôle d'appartenance (filière, entreprise, propriétaire) à ajouter à partir d'US-02.
- Réinitialiser `data/` si le schéma change (voir README).
- Spring Boot 3.5 n'a plus de support libre.
