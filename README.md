# StageFlow Lite

Projet « Prompt unique ou méthode ? » — ENSA Khouribga.
Équipe : Asmae (AS), Hasnae (HA), Ikram (IK), Chaymae (CH).

## Organisation du dépôt

| Élément | Rôle |
|---|---|
| `besoin.md` | Expression du besoin du client (jamais modifiée) |
| `AGENTS.md`, `CLAUDE.md` | Règles de l'agent pour l'approche B |
| `.claude/skills/` | Skills de l'agent pour chaque étape de l'approche B |
| `projet.md`, `specification.md`, `donnees.md`, `architecture.md` | Documents de référence de l'approche B |
| `recette.md` | Cahier de recette (gelé : tag `recette/v1`) |
| `validations.md` | Journal de la double validation |
| `AI_LOG.md` | Journal d'utilisation de l'IA |
| `oneshot/` | Fiches des exécutions de l'approche A |
| `sprints/US-xx/` | Plan, plan de tests et bilan de chaque sprint |
| `rapport/` | Rapport comparatif |

## Branches et tags

- `oneshot-AS`, `oneshot-HA`, `oneshot-IK`, `oneshot-CH` : exécutions de l'approche A (tags `oneshot/run-XX`).
- `main` : approche B (tag `methode/v1.0`).
- `us-xx` : une branche par sprint, fusionnée après `ACCEPTÉ`.

## Lancer l'application et les tests

Prérequis : un JDK 21, avec la variable d'environnement `JAVA_HOME` qui pointe vers lui. Maven n'a pas à être installé.

Les commandes sont pour PowerShell ; sous bash, remplacer `.\mvnw.cmd` par `./mvnw`.

| Action | Commande |
|---|---|
| Lancer l'application (avec données de démo) | `.\mvnw.cmd spring-boot:run` |
| Lancer les tests | `.\mvnw.cmd test` |
| Tests et couverture (`target/site/jacoco`) | `.\mvnw.cmd verify` |

L'application est ensuite disponible sur <http://localhost:8080/connexion>.

### Comptes de démonstration (fictifs)

| Identifiant | Rôle | Filière ou entreprise |
|---|---|---|
| `etu.gi1`, `etu.gi2`, `etu.gi3` | Étudiant | GI |
| `etu.gind1` | Étudiant | GIND |
| `resp.gi` | Responsable de filière | GI |
| `resp.gind` | Responsable de filière | GIND |
| `tuteur.atlas` | Tuteur | Atlas Logiciel |
| `tuteur.rif` | Tuteur | Rif Industrie |

Les 8 comptes partagent le même mot de passe, fictif et réservé à la démonstration.

Mot de passe de démonstration (fictif) : `Demo-StageFlow-2026`

### Réinitialiser les données de démonstration

La base est enregistrée dans le dossier `data/` et conservée d'un lancement à l'autre. Pour repartir de données neuves, arrêter l'application puis, depuis la racine du projet :

```powershell
Remove-Item -Recurse -Force .\data -ErrorAction SilentlyContinue
.\mvnw.cmd spring-boot:run
```

Sous bash : `rm -rf data && ./mvnw spring-boot:run`. **Tout le contenu de la base locale est effacé**, y compris vos essais. Les tests utilisent une base en mémoire et ne touchent pas à ce dossier.
