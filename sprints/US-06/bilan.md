# Bilan — US-06 : Traiter les candidatures reçues

- Statut : Terminée
- Pilote : HA   Validatrice : CH
- Exigences couvertes : EF-02, EF-07, RG-02

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 7 | 7 | 7 | 0 |
| Intégration (MockMvc, sécurité) | 27 | 27 | 27 | 0 |
| Bout en bout (Playwright) | 0 (sans objet) | 0 | 0 | 0 |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Les 34 tests de la story donnent 50 exécutions réussies (19 unitaires, 31 d'intégration), car certains tests sont paramétrés.
Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Tests de tout le projet : 373 exécutions réussies sur 373. Couverture JaCoCo `domaine` + `application` : 98,8 % des instructions (domaine 100 %, application 98,1 %).
Essai réel sur l'application (base en mémoire, port 8089) : `tuteur.atlas` met C8 en étude puis la retient, avec confirmation et historique à chaque étape ; `tuteur.rif` reçoit un 403 sur C8, en lecture comme sur les trois actions, sans rien voir de C8. Essai complémentaire : `tuteur.rif` retient C4 (SOUMISE) et reçoit le message de refus, sans changement de statut. Navigation au clavier (ENF-04) : non vérifiée à la main sur cette story.

## SonarQube — nouveau code (PR #13)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 98,5 % | 0,0 % |

Lignes de nouveau code : 2121. Ce chiffre inclut la fusion d'`origin/main` (US-07) dans `us-06`, et pas seulement le code d'US-06.

## Écarts avec le plan
- Libellés de statut avec majuscule (« Retirée ») dans les vues du tuteur, alors que `CandidatureDeposee` les écrit en minuscules pour l'étudiant.
- Historique trié par date puis par identifiant, alors que `plan.md` ne précisait que la date.
- Libellés de l'historique calculés dans `CandidatureRecue.EntreeHistorique` (`libelleAncien()` et `libelleNouveau()`), pour que la vue n'appelle pas de méthode statique.
- Essai complémentaire sur C4 (`tuteur.rif` retient une candidature SOUMISE), ajouté à l'essai réel prévu.
- Pas de gestion de `OptimisticLockingFailureException` dans le contrôleur, car `Candidature` n'a pas de `version`.
- `origin/main` (US-07) fusionné dans `us-06` avant le plan de tests, pour réutiliser `CandidatureIntrouvableException`.
- Pas de lien depuis le détail d'une offre vers ses candidatures (le plan le disait « éventuel »).
- Sous bash, `./mvnw` ne télécharge pas Maven (`wget`) : toutes les commandes Maven sont passées par PowerShell (`.\mvnw.cmd`).
- Analyse Sonar lancée avec `-Dsonar.scanner.skipJreProvisioning=true` et `-Djavax.net.ssl.trustStoreType=Windows-ROOT` (contournement TLS de l'antivirus), sans modifier aucun fichier.

## Contrôle humain
- Décisions sur ce sprint (hors bilan) : 2 VALIDÉ, 4 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 0 À REPRENDRE (décomptées dans la conversation ; `validations.md` n'a pas encore les lignes d'US-06).
- Défauts interceptés par le binôme :
  - plan de tests : la liste de `tuteur.atlas` devait contenir C2 (RETIREE) ; noms de méthodes en ASCII ; une coquille ;
  - étape 3a : `CandidatureRecue` et son sous-record ne contiennent que des types simples, sans entité du domaine, et les tests web n'en importent aucune ;
  - plan d'implémentation : vérifier la présence de `CandidatureIntrouvableException` sur `main` avant d'en créer une ; noter le risque de concurrence ; exiger un essai réel.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| 32 min (20:26 à 20:58, heure d'écriture du bilan) | 19 + bilan | 66 (compteur « Prompt cache (main) » de `/usage`) |

Compteurs Claude Code (`/usage`) : session 1 % → 20 % ; semaine 21 % → 24 % ; coût estimé 2,88 $. Ces pourcentages incluent aussi l'usage du chat Claude hors Claude Code.

## Pour la suite
- Pas de verrou de version sur `Candidature` : si un tuteur change le statut pendant qu'un étudiant retire ou accepte (US-07), la dernière écriture peut écraser l'autre.
- T-US06-07 et T-US06-18 s'appuient sur la réflexion (`ReflectionTestUtils`), sans constructeur de production.
- La règle « aucune entité du domaine dans `web` » n'a pas de test ArchUnit (pas de règle R7) : elle est vérifiée à la relecture.
- Navigation au clavier (ENF-04) des nouvelles vues du tuteur à vérifier à la main.
- Sous bash, `./mvnw` ne télécharge pas Maven : utiliser PowerShell.
