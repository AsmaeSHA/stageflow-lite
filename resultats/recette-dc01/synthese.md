# Synthèse de recette — StageFlow Lite

| Version | Commit | Exécutés | PASS | FAIL | SKIP | Autres échecs | Taux de réussite | Droits d’accès | Durée |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|
| A-AS | a4617dd | 24/24 | 23 | 1 | 0 | 0 | 95.8 % | 3/3 | 120 s |
| A-HA | acb900f | 24/24 | 23 | 1 | 0 | 0 | 95.8 % | 3/3 | 112 s |
| B | 6e25b27 | 24/24 | 24 | 0 | 0 | 0 | 100.0 % | 3/3 | 100 s |

Taux = PASS / 24. La durée exclut le démarrage du serveur.

## Détail par scénario

| Scénario | A-AS | A-HA | B | Différence |
|---|---|---|---|---|
| R-CH-01 — Saisie d'une date limite de candidature | PASS (2.9 s) | PASS (2.3 s) | PASS (2.4 s) |  |
| R-CH-02 — Offre expirée non visible | PASS (6.8 s) | PASS (6.5 s) | PASS (6.0 s) |  |
| R-CH-03 — Candidature refusée après la date limite | FAIL (5.4 s) | FAIL (5.1 s) | PASS (4.7 s) | **oui** |
| R-EF01-01 — Connexion des différents profils | PASS (6.0 s) | PASS (4.8 s) | PASS (4.1 s) |  |
| R-EF02-01 — Accès interdit aux candidatures d'un autre étudiant | PASS (4.9 s) | PASS (4.2 s) | PASS (4.2 s) |  |
| R-EF02-02 — Accès interdit aux offres d'une autre entreprise | PASS (3.0 s) | PASS (2.6 s) | PASS (2.4 s) |  |
| R-EF02-03 — Accès interdit aux offres d'une autre filière | PASS (3.6 s) | PASS (3.3 s) | PASS (2.8 s) |  |
| R-EF03-01 — Création d'une offre | PASS (1.7 s) | PASS (1.4 s) | PASS (1.5 s) |  |
| R-EF03-02 — Modification et soumission d'une offre | PASS (2.4 s) | PASS (2.8 s) | PASS (2.1 s) |  |
| R-EF04-01 — Publication d'une offre | PASS (2.8 s) | PASS (2.7 s) | PASS (2.8 s) |  |
| R-EF04-02 — Refus d'une offre | PASS (3.0 s) | PASS (2.8 s) | PASS (2.3 s) |  |
| R-EF05-01 — Consultation des offres publiées | PASS (7.0 s) | PASS (6.7 s) | PASS (5.7 s) |  |
| R-EF05-02 — Recherche d'offres par mot-clé et lieu | PASS (9.2 s) | PASS (7.9 s) | PASS (6.8 s) |  |
| R-EF06-01 — Déposer une candidature à une offre publiée | PASS (5.7 s) | PASS (3.8 s) | PASS (3.4 s) |  |
| R-EF06-02 — Refus d’une deuxième candidature à la même offre | PASS (4.1 s) | PASS (3.8 s) | PASS (3.3 s) |  |
| R-EF06-03 — Respect de la limite de cinq candidatures actives | PASS (10.6 s) | PASS (10.1 s) | PASS (7.6 s) |  |
| R-EF07-01 — Changement du statut d’une candidature | PASS (4.4 s) | PASS (4.6 s) | PASS (4.3 s) |  |
| R-EF07-02 — Refus d’une candidature | PASS (4.3 s) | PASS (4.5 s) | PASS (4.2 s) |  |
| R-EF08-01 — Acceptation d’une candidature retenue | PASS (4.7 s) | PASS (4.9 s) | PASS (4.8 s) |  |
| R-EF08-02 — Retrait automatique des autres candidatures actives | PASS (8.9 s) | PASS (9.1 s) | PASS (8.2 s) |  |
| R-EF08-03 — Passage d’une offre au statut « pourvue » | PASS (6.3 s) | PASS (6.5 s) | PASS (6.2 s) |  |
| R-EF09-01 — Retrait d’une candidature non retenue | PASS (4.0 s) | PASS (3.7 s) | PASS (3.5 s) |  |
| R-EF09-02 — Impossibilité de retirer une candidature retenue | PASS (4.6 s) | PASS (4.8 s) | PASS (4.6 s) |  |
| R-EF10-01 — Consultation des indicateurs du tableau de bord | PASS (4.2 s) | PASS (3.5 s) | PASS (2.5 s) |  |

## Anomalies

### A-AS — R-CH-03 : FAIL (phase : verification)

Nature : fonctionnalité DC-01.

```
Error: message après envoi du formulaire

expect(received).toMatch(expected)

Expected pattern: /La date limite de candidature[^\n]{0,60}est dépassée/
Received string:  "Aller au contenu
StageFlow Lite
Offres
```
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-3.png
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-2.png
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-1.png
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\attachments\journal-serveur-f51a8539e4b827f65feeb017f5c4b034c62ee3b9.log
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\error-context.md
- A-AS\2026-12-23T11-04-11-242Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\trace.zip

### A-HA — R-CH-03 : FAIL (phase : verification)

Nature : fonctionnalité DC-01.

```
Error: message après envoi du formulaire

expect(received).toMatch(expected)

Expected pattern: /La date limite de candidature[^\n]{0,60}est dépassée/
Received string:  "Aller au contenu
StageFlow Lite
Offres
```
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-2.png
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-3.png
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\test-failed-1.png
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\attachments\journal-serveur-26a1dbb5e1d344ad195aba03955b40420291f140.log
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\error-context.md
- A-HA\2026-12-23T11-23-36-415Z\preuves\dc01-R-CH-03-Candidature-refusée-après-la-date-limite\trace.zip
