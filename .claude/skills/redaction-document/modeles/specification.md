# Modèle — specification.md

6 à 8 user stories. Chaque exigence EF-01 à EF-10 est couverte par au moins une story ; chaque règle RG-01 à RG-03 aussi.

```markdown
# StageFlow Lite — spécification

## US-01 — <titre court>
- Priorité : Must | Should | Could
- Exigences couvertes : EF-xx, EF-yy ; règles : RG-xx
- Dépend de : <US-xx ou aucune>

En tant que <rôle>, je veux <action> afin de <bénéfice>.

Critères d'acceptation :
- CA-1 : Étant donné <contexte>
  Quand <action>
  Alors <résultat observable>
- CA-2 : ...
- CA-3 (droits d'accès ou cas limite) : ...

## US-02 — ...

## Matrice de couverture
| Exigence / règle | User story(s) |
|---|---|
| EF-01 | |
| EF-02 | |
| EF-03 | |
| EF-04 | |
| EF-05 | |
| EF-06 | |
| EF-07 | |
| EF-08 | |
| EF-09 | |
| EF-10 | |
| RG-01 | |
| RG-02 | |
| RG-03 | |

## Ordre des sprints
| Ordre | Story | Raison |
|---|---|---|
```

## Règles d'écriture
- 2 ou 3 critères par story, chacun vérifiable par un test (un résultat observable, pas une intention).
- Au moins un critère de droit d'accès (refus) dans chaque story qui touche des données d'un autre utilisateur (EF-02).
- Les cas limites chiffrés de besoin.md apparaissent explicitement (1 candidature par offre, 5 candidatures actives maximum, offre pourvue quand tous les postes sont attribués, motif obligatoire en cas de refus).
- Les changements de statut historisés (RG-02) sont mentionnés dans les stories qui changent un statut.
- Pas d'écran ni de technique dans les critères : seulement ce que l'utilisateur fait et constate.
- La première story du sprint 1 inclut la connexion, les rôles et les comptes de démonstration (EF-01), car toutes les autres en dépendent.

## Checklist
- [ ] Entre 6 et 8 user stories, au format « En tant que… je veux… afin de… »
- [ ] Chaque story : priorité, EF couvertes, dépendances, 2-3 critères Étant donné / Quand / Alors
- [ ] Matrice : chaque EF et chaque RG a au moins une story
- [ ] Ordre des sprints cohérent avec les dépendances
- [ ] Rien d'inventé, rien de hors périmètre
