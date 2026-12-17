---
name: redaction-document
description: Rédiger ou corriger un document de référence de l'approche B de StageFlow Lite (projet.md, specification.md, donnees.md, architecture.md) avec la double validation. À utiliser quand on demande de rédiger, compléter ou reprendre l'un de ces quatre documents.
---

# Rédaction d'un document de référence (approche B)

Tu rédiges UN seul document à la fois, parmi : `projet.md`, `specification.md`, `donnees.md`, `architecture.md`.
Le modèle de chaque document est dans le dossier `modeles/` de ce skill : suis-le exactement.

## Règles à respecter (en plus d'AGENTS.md)

- Double validation obligatoire : tu ne crées ni ne modifies AUCUN fichier avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- `besoin.md` est la seule source du besoin. Ne le modifie jamais. N'invente aucune fonctionnalité ; rien de ce qui est dans « Hors périmètre » (section 7).
- Les documents sont courts (quelques pages au total) et écrits pour être exploités par un agent : tableaux, listes, identifiants stables (US-xx, CA-n, EF-xx, RG-xx).
- Tu n'écris pas de code et tu ne crées pas le projet Maven : ce sera fait pendant les sprints.
- Tu ne fais aucun commit. À la fin, propose seulement le message : `[agent] <document> : <résumé>`.

## Ordre et dépendances

| Document | Prérequis acceptés | Modèle |
|---|---|---|
| projet.md | besoin.md | modeles/projet.md |
| specification.md | besoin.md, projet.md | modeles/specification.md |
| donnees.md | besoin.md, specification.md | modeles/donnees.md |
| architecture.md | besoin.md, specification.md, donnees.md | modeles/architecture.md |

Si un prérequis manque, arrête-toi et signale-le. En cas de contradiction entre documents, applique l'ordre de priorité d'AGENTS.md et signale-la au lieu de la trancher seul.

## Déroulé

### Étape 1 — Lecture
Lis `AGENTS.md`, `besoin.md`, les prérequis du tableau et le modèle du document demandé.

### Étape 2 — Plan (dans la conversation, aucun fichier)
Propose un plan court :
1. Le document visé et ses sections (celles du modèle).
2. Le contenu prévu pour chaque section, en quelques lignes (par ex. pour specification.md : la liste des US avec leurs EF ; pour donnees.md : la liste des entités).
3. Les choix que tu fais et pourquoi.
4. Les ambiguïtés de besoin.md qui concernent ce document, sous forme de questions numérotées Q-n pour le client. Propose pour chacune une interprétation par défaut.

Puis arrête-toi et attends `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`. Tout autre message est une discussion : tu ne génères rien.

### Étape 3 — Rédaction
Rédige exactement ce qui a été validé, dans le format du modèle. Les réponses du client aux questions Q-n sont consignées dans la section « Réponses du client » de `projet.md` (jamais dans besoin.md).

### Étape 4 — Auto-vérification
Avant de rendre la main, vérifie la checklist du modèle (en fin de chaque fichier de `modeles/`) et corrige ce qui manque.

### Étape 5 — Arrêt et résumé
Arrête-toi et résume :
- le fichier produit et ses sections ;
- la checklist, case par case (OK / à vérifier) ;
- les points que le binôme doit relire en priorité ;
- le message de commit proposé.

Attends `ACCEPTÉ` ou `À REPRENDRE :`. Si `À REPRENDRE :`, propose un plan de correction et recommence à l'étape 2.
