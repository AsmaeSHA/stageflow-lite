---
name: plan-tests
description: Étape 2 d'un sprint de StageFlow Lite (approche B) — proposer puis enregistrer le plan de tests d'une user story US-xx, chaque test relié à un critère d'acceptation, avec la double validation. À utiliser après l'acceptation du plan d'implémentation de la story.
---

# Plan de tests d'une user story (étape 2 du sprint)

Tu prépares la liste des tests d'UNE story. Tu n'écris encore ni test ni code.

## Règles à respecter (en plus d'AGENTS.md)

- Aucun fichier créé ni modifié avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- Chaque test est relié à un critère d'acceptation (CA-n) de la story, ou à une règle (EF, RG, invariant de donnees.md, règle d'architecture.md).
- Tu ne fais aucun commit. À la fin, propose seulement le message : `[agent] US-xx : plan de tests`.

## Étape 1 — Vérifications et lecture

1. Vérifie que `sprints/US-xx/plan.md` existe (plan d'implémentation accepté). Sinon, arrête-toi et signale-le.
2. Lis la story dans `specification.md` (critères d'acceptation), `sprints/US-xx/plan.md`, la stratégie de test d'`architecture.md`, les invariants et cycles de vie de `donnees.md`, et les commandes de `projet.md`.
3. Regarde les tests existants (`src/test/`) pour réutiliser les utilitaires et ne pas dupliquer.

## Étape 2 — Le plan de tests (dans la conversation, aucun fichier)

Présente le plan avec exactement ces sections :

1. **Ce qu'il faut prouver**
   | # | Exigence | Source (CA-n, EF, RG, invariant) | Couche responsable |

2. **Stratégie par type de test**
   | Type | Ce qu'il vérifie | Outil | Base de données |
   |---|---|---|---|
   | Unitaire | Règles métier du domaine et des services (transitions, invariants) | JUnit 5 (+ Mockito si besoin) | Aucune |
   | Intégration | Contrôleurs, sécurité, droits d'accès, persistance | Spring Boot Test, MockMvc, Spring Security Test | H2 en mémoire, isolée par test |
   | Bout en bout | Uniquement les parcours « candidater » et « accepter un stage » | Playwright for Java | Application démarrée avec les données de démo |
   | Architecture | Règles de dépendance | ArchUnit | Aucune |

3. **Liste des tests**
   | ID | Type | Classe de test | Scénario (Étant donné / Quand / Alors) | Relié à |
   Identifiants : `T-USxx-nn`. Noms de méthodes lisibles, par exemple `refuseUneSecondeCandidatureALaMemeOffre`.

4. **Données de test** : ce que chaque test prépare lui-même (utilisateurs, filières, offres…). Les tests ne dépendent pas de l'ordre d'exécution.

5. **Tests de bout en bout** : seulement si la story contient le parcours « candidater » ou « accepter un stage ». Sinon, écris « Sans objet pour cette story ».

6. **Ce qui n'est pas testé automatiquement, et pourquoi** (vérification manuelle éventuelle).

### Ce que le plan doit obligatoirement contenir
- Au moins un test par critère d'acceptation (cas nominal).
- Pour chaque action protégée : un test d'**accès refusé** côté serveur (MockMvc), avec un utilisateur d'un autre rôle et un utilisateur du bon rôle mais d'une autre filière ou entreprise.
- Un test pour chaque **transition de statut interdite** touchée par la story (RG-01, cycle de la candidature).
- Un test pour chaque **invariant** touché (1 candidature par offre, 5 actives au plus, postes attribués ≤ nombre de postes, RG-03…).
- Un test vérifiant l'**historisation** (RG-02) si la story change un statut.
- La règle **ArchUnit** existante doit continuer à passer ; en ajouter une si la story crée un nouveau paquet.
- Une couverture visée d'au moins 60 % sur la logique métier (domaine et application) — ENF-02.

Puis arrête-toi et attends `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`. Tout autre message est une discussion : tu ne génères rien.

## Étape 3 — Enregistrement du plan validé

Après `VALIDÉ` (en intégrant les modifications demandées), écris `sprints/US-xx/plan-tests.md`, avec en tête :

```markdown
# Plan de tests — US-xx : <titre>
> Validé le <date>. Sources : specification.md (critères), sprints/US-xx/plan.md, architecture.md, donnees.md.
```

puis les 6 sections ci-dessus. Ne modifie aucun autre fichier.

## Étape 4 — Arrêt et résumé

Vérifie la checklist, puis arrête-toi et résume :
- le fichier écrit et le nombre de tests par type ;
- la checklist case par case ;
- les points à relire en priorité ;
- le message de commit proposé.

Attends `ACCEPTÉ` ou `À REPRENDRE :`. Si `À REPRENDRE :`, propose un plan de correction et recommence à l'étape 2.

## Checklist

- [ ] Chaque critère d'acceptation a au moins un test
- [ ] Chaque action protégée a au moins un test d'accès refusé (autre rôle, autre filière ou entreprise)
- [ ] Transitions interdites, invariants et historisation couverts quand la story les touche
- [ ] Playwright uniquement pour « candidater » et « accepter un stage »
- [ ] Chaque test a un identifiant, une classe, un scénario et un lien vers sa source
- [ ] Les tests sont indépendants (données préparées par chaque test, H2 isolée)
