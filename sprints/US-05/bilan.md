# Bilan — US-05 : Candidater à une offre

- Statut : Terminée
- Pilote : AS   Validatrice : IK
- Exigences couvertes : EF-02, EF-06, RG-02, RG-03

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 12 | 12 | 12 | 0 |
| Intégration (MockMvc, sécurité) | 25 | 25 | 25 | 0 |
| Bout en bout (Playwright) | 2 | 2 | 2 | 0 |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔, CA-4 ✔.
Tests de tout le projet : 147 exécutions réussies sur 147 (certains tests sont paramétrés). Couverture JaCoCo `domaine` + `application` : 96,9 % des lignes.
Navigation au clavier (ENF-04), vérifiée à la main par AS, au clavier seul : connexion, liste des offres, offre, lettre, envoi.

## SonarQube — nouveau code (PR #10)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 94,2 % | 0,0 % |

## Écarts avec le plan
- Code : aucun écart avec `plan.md` ; le repli (retirer « Mes candidatures ») n'a pas été utilisé.
- Chromium installé au début de la 3b et non en 3a (connexion coupée, disque système plein), sur un autre disque via `PLAYWRIGHT_BROWSERS_PATH` ; phrase ajoutée au README sur cette variable.
- Sur ce disque presque plein, il a aussi fallu déplacer le dossier temporaire de l'installation ; le README ne le dit pas encore.
- Playwright a supprimé du cache du poste d'anciens navigateurs (`chromium-1169`, sa version headless, `ffmpeg-1011`), sans lien avec le projet.
- `clean` ajouté à la commande de la sous-étape 4.

## Contrôle humain
- Décisions sur ce sprint (hors bilan) : 3 VALIDÉ, 3 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 0 À REPRENDRE (`validations.md`, complété par la conversation).
- Défauts interceptés par le binôme : aucun résultat à reprendre. Précisions à la validation : Chromium au lieu d'Edge, routes explicites (`java:S3752`), 404 local au contrôleur, aucune entité du domaine dans `web`, essai sur l'application réelle.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| Environ 1 h 15 (16:10 à 17:25 environ ; session réelle : 1 h 14 min 39 s) | 20 à la rédaction (19 jusqu'à la demande de bilan) | non mesuré |

Compteurs Claude Code (`/usage`) : session 33 % → 54 % ; semaine 39 % → 42 % ; coût estimé 3,18 $ ; temps de calcul de l'agent 16 min 7 s. `claude-haiku-5-5` apparaît aussi (0,0001 $, tâche de fond de Claude Code, négligeable). Ces pourcentages incluent aussi l'usage du chat Claude.

## Pour la suite
- Limite de T-US05-20 (envois simultanés) : il prouve que la limite de 5 tient avec le verrou, mais sans le verrou il pourrait passer par chance.
- US-07 : T-US05-24 exige qu'aucun bouton ne figure sur « Mes candidatures » ; ajouter les actions le fera échouer, et ce test ne pourra être modifié qu'avec un plan validé.
- US-07 : les libellés « refusée », « acceptée » et « retirée » ne sont pas testés.
- US-04 : réutiliser `GET /etudiant/offres` et `etudiant/offres.html`.
- US-02 et US-04 : la branche fusionnée en second réconcilie les fichiers partagés.
