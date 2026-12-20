# Bilan — US-02 : Créer, modifier et soumettre une offre

- Statut : Terminée
- Pilote : HA   Validatrice : CH
- Exigences couvertes : EF-02, EF-03 ; règles RG-01 (seule transition réalisée : BROUILLON → SOUMISE) et RG-02

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 7 | 7 | 34 | 0 |
| Intégration (MockMvc, sécurité) | 27 | 27 | 52 | 0 |
| Bout en bout (Playwright) | 0 | 0 | — | — |
| Architecture (ArchUnit) | 1 (existant) | 0 nouveau | 6 | 0 |

« Prévus » et « Écrits » comptent des identifiants de test (T-US02-01 à 35) ; « Réussis » compte les exécutions, car plusieurs tests sont paramétrés. Les tests d'US-02 et d'ArchUnit représentent 92 exécutions (34 + 18 + 34 + 6).

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Tests de tout le projet : 174 réussis sur 174, après la fusion d'US-03. Couverture JaCoCo `domaine` + `application` à l'étape 4 (avant fusion) : 98,0 % des instructions, 98,5 % des lignes.
Navigation au clavier (ENF-04) : non vérifiée à la main dans ce sprint ; formulaires avec `<label>` et vrais `<button>`.

## SonarQube — nouveau code (PR #9)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 95,7 % | 0,0 % |

Aucun problème ouvert. La PR #9 compte 2 075 lignes de nouveau code, car elle inclut le code d'US-03 fusionné : les mesures ne sont pas propres à US-02.

## Écarts avec le plan
- Pas de classe `GestionErreurs` : le 404 et les messages métier sont gérés dans `OffreController`, comme US-03.
- `FiliereVue` ajoutée ; page de création à l'URL `/tuteur/offres/nouvelle`.
- `OffreService` exige aussi le rôle TUTEUR, en plus du contrôle par URL.
- T-US02-23 corrigé après un premier échec de 4 cas : le test ajoutait le champ testé au lieu de le remplacer (correction autorisée par la validatrice, code inchangé).
- `RegleMetierException`, `OffreIntrouvableException` et le constructeur de `HistoriqueStatut` repris à l'identique d'US-03 ; conflits de fusion (`OffreRepository`, `style.css`) résolus dans le commit `[manuel]`.
- Environnement : certificat TLS de l'antivirus, droit « Execute Analysis » du jeton Sonar, JRE du scanner (`skipJreProvisioning`) ; une relance de l'analyse a aussi été interrompue par un filtre de sortie de l'agent.

## Contrôle humain
- Décisions sur ce sprint (d'après la conversation, `validations.md` n'avait pas encore de ligne US-02) : 2 VALIDÉ, 4 VALIDÉ AVEC MODIFICATIONS, 6 ACCEPTÉ, 3 À REPRENDRE.
- Défauts interceptés par le binôme :
  - noms d'exceptions en double avec US-03 (`TransitionInterditeException` et `AccesInterditException` remplacées par `RegleMetierException` et `AccessDeniedException`) ;
  - `GestionErreurs` ne devait pas attraper `AccessDeniedException` (403 de Spring Security) ;
  - codes HTTP fixés (200 pour une règle métier, 404 pour une offre introuvable) ;
  - diagnostic du blocage SonarQube (JRE du scanner sans le certificat du poste) ;
  - conflits de fusion avec US-03 résolus et vérifiés par 174 tests.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| 2 h 16 min (15:19 à 17:35, environ) | environ 25 (dont 3 messages techniques pour débloquer l'analyse SonarQube) | 72 |

Compteurs Claude Code (`/usage`) : session 0 % → 42 % (inclut aussi l'usage d'un assistant conversationnel hors Claude Code) ; semaine 9 % → 15 % ; coût estimé 3,50 $ ; durée API 12 min 20 s.

## Pour la suite
- Les mesures Sonar de la PR #9 incluent US-03 : ne pas compter ses lignes deux fois.
- Dernier motif de refus (Q-13) testé sur O1 seulement.
- Contrôle d'appartenance par entreprise en place ; contrôle par filière et par propriétaire à poursuivre pour US-04 à US-07.
- `MAVEN_OPTS` et `skipJreProvisioning` ne valent que pour ce poste ; ils ne sont pas versionnés.
