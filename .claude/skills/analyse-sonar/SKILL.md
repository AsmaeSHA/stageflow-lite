---
name: analyse-sonar
description: Étape 5 d'un sprint de StageFlow Lite (approche B) — lancer l'analyse SonarQube Cloud du nouveau code de la story (pull request de la branche us-xx), lire la quality gate et résumer les mesures, avec la double validation. À utiliser quand tous les tests de la story passent. Sert aussi à mesurer les exécutions de l'approche A sans modifier leur code.
---

# Analyse SonarQube Cloud (étape 5 du sprint)

## Paramètres du projet

| Paramètre | Valeur |
|---|---|
| Serveur | https://sonarcloud.io |
| Organisation | `asmaesha` |
| Projet de l'approche B | `AsmaeSHA_stageflow-lite` |
| Quality gate | celle du projet (Sonar way, sauf indication contraire dans projet.md) |
| Jeton | variable d'environnement `SONAR_TOKEN` (lue automatiquement par le scanner) |

## Règles à respecter (en plus d'AGENTS.md)

- Aucune commande lancée avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- **Le jeton n'est jamais affiché, copié, écrit dans un fichier ni passé en clair sur la ligne de commande.** Pour vérifier qu'il existe, n'affiche que « défini » ou « absent ».
- Tu ne modifies aucun fichier à cette étape. Si la quality gate échoue, tu proposes un plan de correction : la correction se fait ensuite avec le skill `tests-puis-code`, sans jamais modifier un test pour qu'il passe.
- Tu ne marques aucun problème Sonar comme « faux positif » ou « accepté » : seul le binôme peut le décider, et la décision est notée dans validations.md.

## Pourquoi on analyse la pull request

L'offre gratuite de SonarQube Cloud analyse la branche `main` et les pull requests. La pull request `us-xx` → `main` contient exactement le **nouveau code** de la story : la quality gate du sprint porte donc sur elle.

## Étape 1 — Vérifications (sans rien modifier)

1. Tous les tests de la story passent (sous-étape 4 du skill `tests-puis-code` acceptée).
2. La branche courante est `us-xx`, poussée sur GitHub, et une pull request `us-xx` → `main` existe. Demande son numéro au binôme si tu ne peux pas le trouver.
3. `SONAR_TOKEN` est défini :
   - PowerShell : `if ($env:SONAR_TOKEN) { "défini" } else { "absent" }`
   - Bash : `[ -n "$SONAR_TOKEN" ] && echo défini || echo absent`
   S'il est absent, arrête-toi et demande au binôme de le définir (jamais dans le dépôt).
4. Le `pom.xml` contient le plugin JaCoCo (rapport XML) ; sinon, utilise la forme « sans modifier le pom » de l'annexe.

## Étape 2 — Plan (dans la conversation)

Annonce les commandes exactes que tu vas lancer, puis attends `VALIDÉ`.

Commande (Windows : `mvnw.cmd`, sinon `./mvnw`) :

```
mvnw.cmd clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:sonar ^
  -Dsonar.host.url=https://sonarcloud.io ^
  -Dsonar.organization=asmaesha ^
  -Dsonar.projectKey=AsmaeSHA_stageflow-lite ^
  -Dsonar.pullrequest.key=<numéro de la PR> ^
  -Dsonar.pullrequest.branch=us-xx ^
  -Dsonar.pullrequest.base=main ^
  -Dsonar.qualitygate.wait=true
```

(Sous Bash, remplace `^` par `\`.) `sonar.qualitygate.wait=true` fait attendre le résultat de la quality gate et fait échouer la commande si elle n'est pas respectée.

## Étape 3 — Exécution et lecture des résultats

1. Lance la commande validée.
2. Lis les mesures du nouveau code avec l'API (le jeton est passé par la variable, jamais en clair) :
   - Quality gate :
     `https://sonarcloud.io/api/qualitygates/project_status?projectKey=AsmaeSHA_stageflow-lite&pullRequest=<n>`
   - Mesures :
     `https://sonarcloud.io/api/measures/component?component=AsmaeSHA_stageflow-lite&pullRequest=<n>&metricKeys=new_bugs,new_vulnerabilities,new_security_hotspots,new_code_smells,new_coverage,new_duplicated_lines_density,new_lines`
   - Problèmes ouverts :
     `https://sonarcloud.io/api/issues/search?componentKeys=AsmaeSHA_stageflow-lite&pullRequest=<n>&resolved=false`
   Exemple d'appel : `curl -s -u "$SONAR_TOKEN:" "<url>"` (PowerShell : `curl.exe -s -u "${env:SONAR_TOKEN}:" "<url>"`).
   Si l'API n'est pas joignable, donne le lien de la PR sur SonarQube Cloud et demande au binôme de relever les valeurs.

## Étape 4 — Arrêt et résumé

Résume, sans rien modifier :

| Mesure (nouveau code) | Valeur | Condition de la quality gate | OK ? |
|---|---|---|---|
| Quality gate | Passed / Failed | | |
| Bugs | | | |
| Vulnérabilités | | | |
| Security hotspots à revoir | | | |
| Code smells | | | |
| Couverture | % | | |
| Duplication | % | | |
| Lignes de nouveau code | | | |

Puis :
- la liste des problèmes ouverts (fichier, ligne, règle, gravité), du plus grave au moins grave ;
- si la quality gate échoue : un **plan de correction** (quels fichiers de code, quelle correction), sans le réaliser ;
- le lien de la PR sur SonarQube Cloud.

Attends `ACCEPTÉ` ou `À REPRENDRE :`. Les mesures du tableau sont reprises dans le bilan (skill `bilan-sprint`).

Une story n'est terminée que si la quality gate passe sur le nouveau code (définition de « terminé » de projet.md).

## Annexe — Mesurer une exécution de l'approche A (dimanche)

Le code de l'approche A ne doit jamais être modifié, même le `pom.xml`. JaCoCo et le scanner sont donc passés en ligne de commande, sur le tag de l'exécution :

```
git checkout oneshot/run-XX
mvnw.cmd clean org.jacoco:jacoco-maven-plugin:prepare-agent verify org.jacoco:jacoco-maven-plugin:report ^
  org.sonarsource.scanner.maven:sonar-maven-plugin:sonar ^
  -Dsonar.host.url=https://sonarcloud.io ^
  -Dsonar.organization=asmaesha ^
  -Dsonar.projectKey=<clé du projet A-XX>
```

- Si les tests de l'exécution A échouent, ajoute `-Dmaven.test.failure.ignore=true` pour obtenir quand même l'analyse, et note-le.
- Si le projet A n'utilise pas Maven ou ne compile pas, ne corrige rien : note « analyse impossible » et la cause dans la grille.
- Ici, ce sont les mesures **globales** (bugs, vulnérabilités, code smells, couverture, duplication) qui comptent, pas celles du nouveau code.
