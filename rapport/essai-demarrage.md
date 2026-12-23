# Essai « démarrage en une commande »

Hasnae (HA), 23/12/2026. Clones neufs placés sur les tags, commande du README de chaque version, puis connexion avec un compte de démo.

| Version | Tag | Commande | Résultat | Démarrage | Données de démo |
|---|---|---|---|---|---|
| A1 = A-AS | oneshot/run-AS | `.\mvnw.cmd spring-boot:run` (wrapper fourni) | oui | 5,9 s | présentes (connexion lea.martin OK) |
| A2 = A-HA | oneshot/run-HA | `mvn spring-boot:run` (pas de wrapper) | oui, avec réserve : Maven 3.9+ doit être installé | 7,2 s | présentes (connexion etu.info1 OK) |
| B | methode/v1.0 | `.\mvnw.cmd spring-boot:run` (wrapper fourni) | oui | 5,1 s | présentes (connexion etu.gi1 OK) ; base H2 fichier dans data/ |

**Réserve commune :** le poste n'est pas « propre » : JDK 21 installé, `MAVEN_OPTS=-Djavax.net.ssl.trustStoreType=Windows-ROOT` (antivirus AVG) et dépendances déjà en cache dans `~/.m2`. Sur un poste neuf, le premier lancement télécharge les dépendances.