---
name: plan-implementation
description: Étape 1 d'un sprint de StageFlow Lite (approche B) — proposer puis enregistrer le plan d'implémentation d'une seule user story US-xx, avec la double validation. À utiliser au début de chaque sprint, quand on demande le plan d'une story.
---

# Plan d'implémentation d'une user story (étape 1 du sprint)

Tu prépares le plan d'UNE seule user story. Tu n'écris ni test ni code à cette étape.

## Règles à respecter (en plus d'AGENTS.md)

- Aucun fichier créé ni modifié avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- Un sprint = une story = 3 heures au plus. Ne prévois rien pour les stories suivantes.
- Le plan respecte les couches et les règles de dépendance d'`architecture.md`, et les entités, statuts et invariants de `donnees.md`.
- Toute dépendance Maven nouvelle est annoncée et justifiée dans le plan. Sans annonce validée, elle est interdite.
- Tu ne fais aucun commit. À la fin, propose seulement le message : `[agent] US-xx : plan d'implémentation`.

## Étape 1 — Vérifications et lecture

1. Vérifie que `projet.md`, `specification.md`, `donnees.md` et `architecture.md` existent. Sinon, arrête-toi et signale-le.
2. Dans `specification.md`, lis UNIQUEMENT la story demandée et celles dont elle dépend.
3. Lis les sections utiles de `donnees.md` (entités, cycles de vie, invariants, historique) et d'`architecture.md` (couches, sécurité, déroulé, stratégie de test).
4. Regarde le code existant (`src/`) pour réutiliser ce qui existe déjà au lieu de le dupliquer. Si des stories dont elle dépend ne sont pas terminées, signale-le.

## Étape 2 — Le plan (dans la conversation, aucun fichier)

Présente le plan avec exactement ces sections :

1. **Rappel de la story** : phrase « En tant que… », EF et RG couvertes.
2. **Critères d'acceptation → réponse du plan** :
   | Critère | Ce qui le réalise (classe, méthode, vue) | Couche |
3. **Périmètre** : inclus / exclu (stories suivantes, hors périmètre de besoin.md).
4. **Fichiers concernés, par couche** (dans l'ordre domaine → persistance → application → web → vues → configuration) :
   | Fichier | Créer / Modifier | Contenu prévu |
5. **Règles métier** : transitions de statut autorisées, invariants vérifiés, et où (domaine ou service).
6. **Contrôle des droits (EF-02, ENF-01)** : qui peut faire l'action, qui est refusé, où c'est vérifié côté serveur, ce que voit l'utilisateur refusé.
7. **Historique (RG-02)** : quels changements de statut sont historisés, et par quelle classe. « Sans objet » si la story ne change aucun statut.
8. **Données de démonstration** : ce qu'il faut ajouter ou modifier pour pouvoir tester la story à la main.
9. **Dépendances Maven nouvelles** : aucune, ou la liste avec la raison de chacune.
10. **Points ouverts** : questions, ambiguïtés, risques de dépasser 3 heures (et ce qu'on retirerait dans ce cas).

Puis arrête-toi et attends `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`. Tout autre message est une discussion : tu ne génères rien.

## Cas particulier : US-01 (premier sprint)

Le plan de la première story inclut aussi le socle technique, annoncé explicitement :
- le projet Maven avec le wrapper (`pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`) et toutes les dépendances listées dans `projet.md` ;
- la classe principale Spring Boot et `application.properties` (H2, sans secret) ;
- la configuration Spring Security (connexion par formulaire, mots de passe BCrypt) ;
- le chargement des données de démonstration de `donnees.md` ;
- la règle ArchUnit `ArchitectureTest` traduisant au moins une règle d'`architecture.md` ;
- la mise à jour de la section « Lancer l'application et les tests » du `README.md`, avec les comptes de démonstration.

## Étape 3 — Enregistrement du plan validé

Après `VALIDÉ` (en intégrant les modifications demandées), écris le plan dans `sprints/US-xx/plan.md`, avec en tête :

```markdown
# Plan d'implémentation — US-xx : <titre>
> Validé le <date> par <initiales si données>. Sources : specification.md, donnees.md, architecture.md.
```

puis les 10 sections ci-dessus. Ne modifie aucun autre fichier.

## Étape 4 — Arrêt et résumé

Vérifie la checklist, puis arrête-toi et résume :
- le fichier écrit ;
- la checklist case par case ;
- les points à relire en priorité ;
- le message de commit proposé.

Attends `ACCEPTÉ` ou `À REPRENDRE :`. Si `À REPRENDRE :`, propose un plan de correction et recommence à l'étape 2.

## Checklist

- [ ] Chaque critère d'acceptation de la story est relié à au moins un élément du plan
- [ ] Chaque fichier est rangé dans la bonne couche ; aucune règle de dépendance d'architecture.md n'est violée
- [ ] Les droits d'accès sont vérifiés côté serveur, dans une couche identifiée
- [ ] Les transitions de statut respectent donnees.md (RG-01) et sont historisées (RG-02)
- [ ] Aucune fonctionnalité d'une autre story ni hors périmètre
- [ ] Les dépendances nouvelles sont annoncées (ou « aucune »)
- [ ] Le plan tient en 3 heures, ou ce qu'on retirerait est indiqué
