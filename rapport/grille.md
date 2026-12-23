# 1. Grille de comparaison (annexe E)

Chaymae (CH), 23/12/2026. A1 = A-AS (tag `oneshot/run-AS`), A2 = A-HA (tag `oneshot/run-HA`), B = approche B (tag `methode/v1.0`, puis `main` après US-09).

| Ligne de la grille | A1 = A-AS | A2 = A-HA | B | Source |
|---|---|---|---|---|
| Scénarios réussis (sur 21) | 21/21 (100 %) | 21/21 (100 %) | 21/21 (100 %) | `resultats/premiere-recette/synthese.md` |
| dont droits d'accès | 3/3 | 3/3 | 3/3 | idem |
| Démarrage en une commande | oui (`mvnw.cmd spring-boot:run`, 5,9 s) | oui avec réserve : **Maven requis, pas de wrapper** (7,2 s) | oui (`mvnw.cmd spring-boot:run`, 5,1 s) | `rapport/essai-demarrage.md` |
| Bugs / vulnérabilités | 0 / 0 | 1 / 0 | 0 / 0 sur chaque PR | SonarCloud `asmaesha_stageflow-A-AS`, `asmaesha_stageflow-A-HA` ; `sprints/US-01…08/bilan.md` (PR #7 à #14) |
| Code smells / duplication | 0 / 0,0 % | 1 / 0,0 % | 0 / 0,0 % sur chaque PR | idem |
| Couverture | 90,4 % (424 lignes à couvrir) | 90,2 % (572 lignes à couvrir) | 92,3 % à 100 % selon la PR | idem |
| Tests automatisés | 50 (0 échec) | 56 (0 échec) | 400 (US-08), 432 (après US-09) | SonarCloud ; `sprints/US-08/bilan.md`, `sprints/US-09/bilan.md` |
| Couches séparées | partiel : 5 paquets (config, domain, repository, service, web), mais `web` → `repository` (`UtilisateurCourant`) | partiel : idem, `web` → `repository` (`UtilisateurCourant`, `TuteurController`) | oui : 5 couches, règles ArchUnit R1 à R6 au vert | revue des `import` des tags ; `architecture.md`, `ArchitectureTest` |
| Cycles entre paquets | 0 | 0 | 0 (R5 `sansCycle`) | idem |
| Heures de travail | 12 min | 15 min 29 s | ≈ 10 h 30 (documents + US-01 à US-08) | `oneshot/fiche-AS.md`, `oneshot/fiche-HA.md`, `AI_LOG.md` |
| Messages à l'agent | 1 | 1 | ≈ 193 | idem |
| Requêtes / coût | 28 / 1,28 $ | 33 / 1,59 $ | incomplet (HA : 263 ; AS : souvent non mesuré) / ≈ 23,2 $ | idem |
| Résultats mis À REPRENDRE (B) | — | — | 8 (+ 2 pendant l'US-09) | `validations.md` |
| Changement : durée | 4 min 11 s | 2 min 17 s | 1 h 12 min | `AI_LOG.md` (22/12) |
| Changement : scénarios R-CH réussis | 2/3 (R-CH-03 échoue) | 2/3 (R-CH-03 échoue) | 3/3 | `resultats/recette-dc01/synthese.md` |
| Changement : anciens scénarios cassés | 0/21 | 0/21 | 0/21 | idem |

## Notes sur la grille

1. **SonarQube pour A.** L'offre gratuite de SonarCloud n'analyse pas les branches d'un projet privé. A-AS et A-HA ont donc été analysés dans deux projets séparés (`asmaesha_stageflow-A-AS`, `asmaesha_stageflow-A-HA`), sur le code des tags, sans le modifier. Pour A-HA, le wrapper Maven de B a été copié dans le clone, sans commit.
2. **Sonar : périmètres différents.** Pour A, les mesures portent sur **tout le code** (onglet Overall Code). Pour B, elles portent sur le **nouveau code de chaque PR** (quality gate de chaque sprint). Les deux ne sont pas strictement comparables.
3. **Détail d'A-HA.** Bug MAJOR `java:S2677` (valeur de `readLine` ignorée, `config/DemoDataLoader.java:62`) ; code smell CRITICAL `java:S8989` (`rollbackFor` manquant, `DemoDataLoader.java:48`). L'écran SonarCloud affiche « Reliability 2 », car le code smell a aussi un impact sur la fiabilité.
4. **Thymeleaf non analysé.** Dans les trois versions, SonarCloud n'a analysé que le Java (`src/main/java`) : les failles XSS possibles dans les pages ne sont pas cherchées.
5. **Recette d'A.** La synthèse de recette indique le `pom.xml` d'A-AS et d'A-HA « modifié » pendant la recette.
6. **Heures de B.** Somme des séances de `AI_LOG.md` pour les documents refaits (projet, specification, donnees, architecture) et les sprints US-01 à US-08 : Asmae 5 h 34, Hasnae 4 h 56. Ne sont pas comptés : les documents faits avec FCC le 18/12 (59 min, retirés), le temps de validation, l'US-09 (comptée dans « Changement »).
7. **À REPRENDRE de B** (avant le changement) : documents FCC, `donnees.md` (limite de 5), US-01 (racine « / »), US-02 ×3 (dont 2 dus à l'environnement : TLS, permission Sonar), US-05 (bilan), US-07 (T-US07-24). Pendant l'US-09 : T-US09-22 et le Blocker Sonar `java:S2187`.
8. **Changement R-CH-03.** A-AS et A-HA refusent la candidature mais n'affichent pas le message « La date limite de candidature … est dépassée » demandé par le client.