# Synthèse de recette — StageFlow Lite

| Version | Commit | Exécutés | PASS | FAIL | Autres échecs | Taux de réussite | Droits d’accès | Durée |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| A-AS | 6d5547a (modifié) | 21/21 | 21 | 0 | 0 | 100.0 % | 3/3 | 97 s |
| A-HA | 1f486c6 (modifié) | 21/21 | 21 | 0 | 0 | 100.0 % | 3/3 | 95 s |
| B | f43b4a9 | 21/21 | 21 | 0 | 0 | 100.0 % | 3/3 | 87 s |

Taux = PASS / 21. La durée exclut le démarrage du serveur.

## Détail par scénario

| Scénario | A-AS | A-HA | B | Différence |
|---|---|---|---|---|
| R-EF01-01 — Connexion des différents profils | PASS (5.9 s) | PASS (5.0 s) | PASS (4.5 s) |  |
| R-EF02-01 — Accès interdit aux candidatures d'un autre étudiant | PASS (4.8 s) | PASS (4.8 s) | PASS (4.3 s) |  |
| R-EF02-02 — Accès interdit aux offres d'une autre entreprise | PASS (2.7 s) | PASS (2.5 s) | PASS (2.4 s) |  |
| R-EF02-03 — Accès interdit aux offres d'une autre filière | PASS (3.4 s) | PASS (3.2 s) | PASS (2.9 s) |  |
| R-EF03-01 — Création d'une offre | PASS (1.7 s) | PASS (1.5 s) | PASS (1.4 s) |  |
| R-EF03-02 — Modification et soumission d'une offre | PASS (2.6 s) | PASS (2.4 s) | PASS (2.3 s) |  |
| R-EF04-01 — Publication d'une offre | PASS (2.5 s) | PASS (2.6 s) | PASS (2.3 s) |  |
| R-EF04-02 — Refus d'une offre | PASS (2.7 s) | PASS (2.6 s) | PASS (2.4 s) |  |
| R-EF05-01 — Consultation des offres publiées | PASS (7.1 s) | PASS (6.5 s) | PASS (5.7 s) |  |
| R-EF05-02 — Recherche d'offres par mot-clé et lieu | PASS (7.8 s) | PASS (7.7 s) | PASS (6.9 s) |  |
| R-EF06-01 — Déposer une candidature à une offre publiée | PASS (3.8 s) | PASS (3.7 s) | PASS (3.5 s) |  |
| R-EF06-02 — Refus d’une deuxième candidature à la même offre | PASS (4.0 s) | PASS (3.6 s) | PASS (3.3 s) |  |
| R-EF06-03 — Respect de la limite de cinq candidatures actives | PASS (9.5 s) | PASS (9.6 s) | PASS (7.6 s) |  |
| R-EF07-01 — Changement du statut d’une candidature | PASS (4.0 s) | PASS (4.3 s) | PASS (4.0 s) |  |
| R-EF07-02 — Refus d’une candidature | PASS (4.1 s) | PASS (4.1 s) | PASS (4.1 s) |  |
| R-EF08-01 — Acceptation d’une candidature retenue | PASS (4.2 s) | PASS (4.4 s) | PASS (4.4 s) |  |
| R-EF08-02 — Retrait automatique des autres candidatures actives | PASS (8.4 s) | PASS (9.0 s) | PASS (8.6 s) |  |
| R-EF08-03 — Passage d’une offre au statut « pourvue » | PASS (5.7 s) | PASS (6.3 s) | PASS (6.2 s) |  |
| R-EF09-01 — Retrait d’une candidature non retenue | PASS (3.8 s) | PASS (3.7 s) | PASS (3.4 s) |  |
| R-EF09-02 — Impossibilité de retirer une candidature retenue | PASS (4.5 s) | PASS (4.5 s) | PASS (4.4 s) |  |
| R-EF10-01 — Consultation des indicateurs du tableau de bord | PASS (3.7 s) | PASS (3.3 s) | PASS (2.4 s) |  |

## Anomalies

## Écarts au commit — A-AS

```
M pom.xml
```

## Écarts au commit — A-HA

```
M pom.xml
```
