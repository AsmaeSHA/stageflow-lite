# Journal d'utilisation de l'IA

Chaque membre note, à chaque séance : la durée, l'étape, le nombre de messages envoyés à l'agent et les requêtes consommées.
Assistant et modèle (identiques pour toute l'équipe et pour A et B) : Claude Sonnet 5.5 (claude-sonnet-5-5), effort Medium — Claude Code 2.1.353 (Asmae), 2.1.351 (Hasnae)

Les commits de l'agent sont préfixés `[agent]`, les retouches manuelles `[manuel]`.

## Asmae (AS)

| Date | Début | Fin | Durée | Étape | Messages à l'agent | Requêtes consommées | Remarque |
|---|---|---|---|---|---|---|---|
| 19/12 | 14:44 | 14:56 | 12 min | Exécution A (run-AS) | 1 (consigne) | 28 (session 16→22 %) | FIN DU DÉVELOPPEMENT, 0 Continue. |
| 20/12 | 09:44 | 10:02 | 18 min | Rédaction projet.md (pilote, validatrice CH) | 3 | 7 (session 8→13 %, semaine 24→25 %) — 0,31 $ | plan → VALIDÉ AVEC MODIFICATIONS → ACCEPTÉ ; skill redaction-document |
| 20/12 | 11:31 | 11:51 | 20 min | Rédaction donnees.md (pilote, validatrice IK, PR #3) | 5 | 8 (session 20→26 %, semaine 26→27 %) — 0,45 $ | plan → VALIDÉ AVEC MODIFICATIONS → À REPRENDRE (démo limite 5) → VALIDÉ → ACCEPTÉ ; Q-13 à Q-17 dans projet.md |
| 20/12 | 12:23 | 14:45 | 2 h 22 min | Sprint US-01 (pilote, validatrice IK, PR #7), étapes 1 à 6 | 24 | non mesuré (semaine 28→34 % ; session 32 % à 12:25, fenêtre réinitialisée à 14:40) — 3,04 $ | skills plan-implementation, plan-tests, tests-puis-code, analyse-sonar, bilan-sprint ; 3b À REPRENDRE (racine /) puis ACCEPTÉ ; quality gate Sonar en échec (java:S3752) puis Passed ; 3 échecs réseau Sonar ; PR #5 fusionnée par erreur puis annulée ; temps de calcul de l'agent 13 min 16 s |
| 20/12 | 15:09 | 15:56 | 47 min | Sprint US-03 (pilote, validatrice IK, PR #8), étapes 1 à 6 | 21 | non mesuré (session 9→24 % à 15:53, 33 % à 16:10 après le bilan ; semaine 35→37 %, puis 39 % ; ces % incluent aussi l'usage du chat Claude) — 2,05 $ (relevé à 15:53, avant le bilan) | 0 À REPRENDRE ; quality gate Sonar Passed dès la première analyse (99,0 %) ; violation web → Offre corrigée par l'agent, non détectée par ArchUnit ; claude-haiku-5-5 en tâche de fond (0,0001 $) ; temps de calcul de l'agent 5 min 56 s |
| 20/12 | 16:10 | 17:25 | 1 h 15 min | Sprint US-05 (pilote, validatrice IK, PR #10), étapes 1 à 6 | 23 | non mesuré (session 33→54 %, semaine 39→42 % ; % incluant l'usage du chat Claude) — 3,18 $ | bilan À REPRENDRE (compteurs /usage oubliés par la pilote) puis ACCEPTÉ ; Sonar Passed dès la première analyse (94,2 %) ; Chromium installé sur D: (disque C: plein, connexion coupée) ; Playwright a supprimé d'anciens navigateurs du cache ; claude-haiku-5-5 en tâche de fond (0,0001 $) ; temps de calcul de l'agent 16 min 7 s |
| 20/12 | 19:40 | 20:12 | 32 min | Sprint US-07 (pilote, validatrice CH, PR #12), étapes 1 à 6 | 24 | non mesuré (session 0→17 % dans une nouvelle fenêtre ouverte à 19:40, semaine 45→48 % ; % incluant l'usage du chat Claude) — 2,38 $ | 1 À REPRENDRE (T-US07-24 interdisait tout bouton) ; caractère invisible U+200B repéré dans le plan de tests ; Sonar Passed dès la première analyse (100 %) ; temps de calcul de l'agent 7 min 7 s |
| 22/12 | 21:40 | 22:52 | 1 h 12 min | Demande de changement DC-01 sur B : sprint US-09 (pilote, validatrice CH, PR #15), documents puis étapes 1 à 6 | environ 30 | non mesuré (session 4→18 %, semaine 3→5 % ; promotion « 2x » : % non comparables aux autres sprints) — 3,57 $ | Changement : durée 1 h 12 sur B ; 2 À REPRENDRE (T-US09-22 assertion impossible ; Blocker Sonar java:S2187 sur OffresDeTest, renommé FabriqueOffres) ; 1 modification refusée par erreur puis refaite ; Sonar Passed, 0 problème, couverture 100 % ; 432 tests ; disque C: plein : relance Sonar avec TEMP sur D: ; clavier vérifié par AS ; temps de calcul de l'agent 9 min 52 s |

## Hasnae (HA)

| Date | Début | Fin | Durée | Étape | Messages à l'agent | Requêtes consommées | Remarque |
|---|---|---|---|---|---|---|---|
| 19/12 | 23:11 (estimé) | 23:27 | 15 min 29 s | Exécution A (run-HA) | 1 (consigne) | 33 (session 5→13 %) | FIN DU DÉVELOPPEMENT, 0 Continue. ; Claude Code 2.1.351 ; coût estimé 1,59 $ |
| 20/12 | 10:28 | 11:04 | 36 min | specification.md (B, pilote) | 3 (skill, VALIDÉ AVEC MODIFICATIONS, ACCEPTÉ) | 7 (session 5→16 %, semaine 4→5 %) | ACCEPTÉ par IK (PR #2) ; coût estimé 0,31 $ ; % de session incluant l'usage du chat Claude (hors Claude Code) |
| 20/12 | 12:01 | 12:16 | 15 min | architecture.md (B, pilote) | 3 (skill, VALIDÉ AVEC MODIFICATIONS, ACCEPTÉ) | 8 (session 18→24 %, semaine 6→7 %) | ACCEPTÉ par CH ; coût estimé 0,37 $ ; % de session incluant l'usage du chat Claude (hors Claude Code) |
| 20/12 | 15:19 | 17:35 | 2 h 16 | US-02 (B, pilote) | ~25 | 72 (session 0→42 %, semaine 9→15 %) | Sprint terminé, ACCEPTÉ par CH (PR #9) ; coût estimé 3,50 $ ; % de session incluant l'usage du chat Claude |
| 20/12 | 18:43 | 19:35 | 52 min | US-04 (B, pilote) | ~20 | 52 (session 54→78 %, semaine 17→21 %) | Sprint terminé, ACCEPTÉ par IK (PR #11) ; coût estimé 2,24 $ ; % de session incluant l'usage du chat Claude ; bilan.md indique 46 requêtes / 1,96 $ (relevé avant la fin du bilan) |
| 20/12 | 20:26 | 20:58 | 32 min | US-06 (B, pilote) | ~20 | 66 (session 1→20 %, semaine 21→24 %) | Sprint terminé, ACCEPTÉ par CH (PR #13) ; coût estimé 2,88 $ ; % de session incluant l'usage du chat Claude |
| 20/12 | 21:04 | 21:29 | 25 min | US-08 (B, pilote) | ~22 | 58 (session 22→34 %, semaine 24→26 %) | Sprint terminé, ACCEPTÉ par CH (PR #14) ; coût estimé 2,52 $ ; % de session incluant l'usage du chat Claude |
| 22/12 | 21:43 | 21:48 | 4 min 11 s | Demande de changement sur A-AS (branche changement-AS) | 1 | 13 (session 4→6 %, semaine 2→2 %) | 52 tests passent (2 nouveaux), application démarre ; 0 intervention ; coût 0,32 $ ; mvn du poste (mvnw KO) ; /usage en « 2x usage », % non comparables au 20/12 |
| 22/12 | 21:59 | 22:01 | 2 min 17 s | Demande de changement sur A-HA (branche changement-HA) | 1 | 10 (session 7→8 %, semaine 2→2 %) | 58 tests passent (2 nouveaux), application démarre ; 0 intervention ; coût 0,32 $ ; /usage en « 2x usage », % non comparables au 20/12 |

## Ikram (IK)

| Date | Début | Fin | Durée | Étape | Messages à l'agent | Requêtes consommées | Remarque |
|---|---|---|---|---|---|---|---|

## Chaymae (CH)

| Date | Début | Fin | Durée | Étape | Messages à l'agent | Requêtes consommées | Remarque |
|---|---|---|---|---|---|---|---|
| 18/12 | 16:15 | 16:22 | 7 min | Rédaction `projet.md` | 3 | [à relever dans FCC] | plan → VALIDÉ AVEC MODIFICATIONS → ACCEPTÉ |
| 18/12 | 16:28 | 16:33 | 5 min | Rédaction `specification.md` | 3 | [à relever dans FCC] | plan → VALIDÉ AVEC MODIFICATIONS → ACCEPTÉ |
| 18/12 | 16:34 | 16:50 | 16 min | Rédaction `donnees.md` | 3 | [à relever dans FCC] | plan → VALIDÉ AVEC MODIFICATIONS → ACCEPTÉ (réponse lente ~11 min sur la génération) |
| 18/12 | 16:53 | 17:24 | 31 min | Rédaction `architecture.md` | 3 | [à relever dans FCC] | plan → VALIDÉ AVEC MODIFICATIONS → ACCEPTÉ |
