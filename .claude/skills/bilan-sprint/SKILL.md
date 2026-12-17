---
name: bilan-sprint
description: Étape 6 (dernière) d'un sprint de StageFlow Lite (approche B) — rédiger le bilan d'une demi-page sprints/US-xx/bilan.md (tests, mesures SonarQube du nouveau code, écarts avec le plan, contrôle humain, temps passé), avec la double validation. À utiliser après l'acceptation de l'analyse SonarQube de la story, ou quand une story dépasse 3 heures et doit être livrée en l'état.
---

# Bilan d'un sprint (étape 6)

Le bilan tient en une demi-page. Il sert au rapport final (grille de l'annexe E) et à la soutenance.

## Règles à respecter (en plus d'AGENTS.md)

- Aucun fichier créé ni modifié avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- **N'invente aucun chiffre.** Chaque valeur vient d'une source : résultat des tests, résumé de l'analyse SonarQube, `validations.md`, `AI_LOG.md`, ou une réponse du binôme. Si une valeur manque, demande-la ; sinon écris « non mesuré ».
- Tu ne modifies que `sprints/US-xx/bilan.md`. Tu ne fais aucun commit ; propose seulement le message : `[agent] US-xx : bilan`.

## Étape 1 — Collecte (lecture seule)

Lis :
- `sprints/US-xx/plan.md` et `sprints/US-xx/plan-tests.md` ;
- le dernier résultat de l'exécution des tests (skill `tests-puis-code`, sous-étape 4) ;
- le résumé de l'analyse SonarQube (skill `analyse-sonar`) ;
- les lignes de `validations.md` qui concernent US-xx ;
- les lignes d'`AI_LOG.md` qui concernent US-xx.

Puis demande au binôme ce qui manque, en une seule question groupée, par exemple :
« Heure de début et de fin du sprint ? Nombre de messages envoyés à l'agent ? Requêtes consommées (compteur avant / après) ? Pilote et validatrice ? »

## Étape 2 — Plan (dans la conversation)

Présente les valeurs que tu vas reporter, section par section, avec leur source, et signale celles qui manquent. Attends `VALIDÉ`.

## Étape 3 — Rédaction de sprints/US-xx/bilan.md

Utilise exactement ce modèle :

```markdown
# Bilan — US-xx : <titre>

- Statut : Terminée | Livrée en l'état (dépassement des 3 heures)
- Pilote : <initiales>   Validatrice : <initiales>
- Exigences couvertes : EF-xx, RG-xx

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | | | | |
| Intégration (MockMvc, sécurité) | | | | |
| Bout en bout (Playwright) | | | | |
| Architecture (ArchUnit) | | | | |

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔ (ou ✘ avec la raison).
Tests de tout le projet : <n> réussis sur <n>.

## SonarQube — nouveau code (PR #<n>)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|

## Écarts avec le plan
- <ce qui a été fait différemment de plan.md, ajouté ou retiré, et pourquoi> (ou « Aucun »)

## Contrôle humain
- Décisions sur ce sprint : <n> VALIDÉ, <n> VALIDÉ AVEC MODIFICATIONS, <n> ACCEPTÉ, <n> À REPRENDRE
- Défauts interceptés par le binôme : <liste courte, tirée de validations.md>

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|

## Pour la suite
- <dette, point à surveiller, dépendance pour une story suivante> (ou « Rien »)
```

Si la story est livrée en l'état (plus de 3 heures), ajoute une section « Ce qui n'est pas terminé » : ce qui manque, les tests en échec ou non écrits, et la raison de l'écart.

## Étape 4 — Vérification de la définition de « terminé »

Compare avec la définition de « terminé » de `projet.md` et indique, case par case :
- [ ] chaque étape du sprint a été validée puis acceptée (validations.md) ;
- [ ] les tests de la story et la règle ArchUnit passent ;
- [ ] la quality gate SonarQube passe sur le nouveau code ;
- [ ] le bilan est rédigé.

## Étape 5 — Arrêt et résumé

Arrête-toi et résume : le fichier écrit, les valeurs « non mesuré », la vérification de la définition de « terminé », et le message de commit proposé. Attends `ACCEPTÉ` ou `À REPRENDRE :`.

Après `ACCEPTÉ`, rappelle au binôme les dernières actions, sans les faire toi-même :
1. noter la ligne d'acceptation dans validations.md ;
2. compléter AI_LOG.md ;
3. fusionner la pull request us-xx dans main.

## Checklist

- [ ] Toutes les valeurs ont une source ; aucune n'est inventée
- [ ] Les mesures SonarQube sont celles du nouveau code (PR) de la story
- [ ] Les écarts avec le plan sont expliqués
- [ ] Le contrôle humain (VALIDÉ / À REPRENDRE, défauts interceptés) est chiffré
- [ ] Le bilan tient en une demi-page environ
