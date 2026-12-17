---
name: tests-puis-code
description: Étapes 3 et 4 d'un sprint de StageFlow Lite (approche B) — écrire d'abord les tests du plan de tests validé, puis le code qui les fait passer, puis exécuter les tests, chaque sous-étape avec la double validation. À utiliser après l'acceptation du plan de tests d'une user story.
---

# Tests, puis code, puis exécution des tests (étapes 3 et 4 du sprint)

Cette étape se fait en TROIS sous-étapes, dans cet ordre, chacune avec sa double validation :

    3a. Écrire les tests  →  3b. Écrire le code  →  4. Exécuter tous les tests

Tu ne passes jamais à la sous-étape suivante sans `ACCEPTÉ`.

## Règles à respecter (en plus d'AGENTS.md)

- Aucun fichier créé ni modifié avant un message qui commence par `VALIDÉ` ou `VALIDÉ AVEC MODIFICATIONS :`.
- Tu réalises UNIQUEMENT ce qui est dans `sprints/US-xx/plan.md` et `sprints/US-xx/plan-tests.md`. Rien pour les autres stories.
- **Ne modifie jamais un test existant pour le faire passer.** Si un test te paraît faux, arrête-toi, explique pourquoi, et propose une correction : elle ne sera appliquée qu'après un plan validé.
- Aucune dépendance Maven qui n'est pas annoncée dans le plan validé.
- Tu ne fais aucun commit. Tu proposes le message à la fin de chaque sous-étape.

## Conventions de code (Spring Boot)

- Respecte les couches et règles de dépendance d'`architecture.md` : un contrôleur n'appelle que des services ; seuls les services utilisent les repositories ; les règles métier sont dans le domaine ou les services.
- Injection par constructeur (pas de `@Autowired` sur les champs).
- `@Transactional` sur les méthodes de service qui modifient des données.
- Droits vérifiés côté serveur à chaque requête : rôle (configuration Spring Security ou annotations) ET appartenance (filière, entreprise, propriétaire) dans le service.
- Chaque changement de statut passe par une seule méthode qui contrôle la transition (RG-01) et crée l'entrée d'historique (RG-02).
- Règle métier violée → exception métier explicite → message clair en français dans la vue.
- Formulaires validés avec Bean Validation ; protection CSRF active.
- Vues Thymeleaf en français, utilisables au clavier : chaque champ a un `<label>`, les boutons sont de vrais `<button>`, pas d'action accessible seulement à la souris (ENF-04).
- Mots de passe hachés BCrypt ; aucun mot de passe en clair ni secret dans un fichier versionné.
- Pas de code mort, pas de duplication, pas de `System.out.println` : penser à la quality gate SonarQube.

## 3a — Écrire les tests

1. **Plan (conversation)** : la liste des classes de test à créer ou compléter, avec les identifiants `T-USxx-nn` de `plan-tests.md` qu'elles contiennent, et les utilitaires de test éventuels. Attends `VALIDÉ`.
2. **Génération** : écris les tests, exactement ceux de `plan-tests.md`. Chaque méthode porte en commentaire son identifiant et le critère auquel elle est reliée, par exemple `// T-US05-03 — CA-2`.
3. **Exécution** : lance les tests avec la commande de `projet.md`. Il est normal qu'ils échouent ou ne compilent pas, puisque le code n'existe pas encore : c'est la preuve que les tests sont écrits en premier.
4. **Arrêt et résumé** : les fichiers créés, le nombre de tests par type, le résultat de l'exécution (échecs attendus), le message de commit proposé `[agent] US-xx : tests`. Attends `ACCEPTÉ` ou `À REPRENDRE :`.

## 3b — Écrire le code

1. **Plan (conversation)** : les fichiers de `plan.md` à créer ou modifier, dans l'ordre domaine → persistance → application → web → vues → configuration, et les tests que chacun doit faire passer. Attends `VALIDÉ`.
2. **Génération** : écris le code pour faire passer les tests, et rien de plus. Pendant ce travail, tu peux lancer les tests autant que nécessaire, mais **tu ne touches à aucun fichier de test**.
3. **Arrêt et résumé** : les fichiers créés ou modifiés (par couche), les tests qui passent et ceux qui échouent encore, les écarts avec `plan.md`, le message de commit proposé `[agent] US-xx : code`. Attends `ACCEPTÉ` ou `À REPRENDRE :`.

Si un test reste en échec, ne le contourne pas : explique la cause et propose un plan de correction du code.

## 4 — Exécuter tous les tests

1. **Plan (conversation)** : les commandes que tu vas lancer (celles de `projet.md` : tous les tests, la couverture JaCoCo, le test ArchUnit). Attends `VALIDÉ`.
2. **Exécution** : lance TOUS les tests du projet, pas seulement ceux de la story, pour vérifier qu'aucune story précédente n'est cassée.
3. **Arrêt et résumé** :
   | Type | Nombre | Réussis | Échoués |
   - le résultat de la règle ArchUnit ;
   - la couverture de la logique métier (domaine + application) ;
   - pour chaque échec : le test, la cause probable, la correction proposée (du code, jamais du test).
   Attends `ACCEPTÉ` ou `À REPRENDRE :`.

L'étape suivante du sprint est l'analyse SonarQube (skill `analyse-sonar`).

## Checklist (avant chaque résumé)

- [ ] Les tests ont été écrits et exécutés AVANT le code
- [ ] Aucun test existant n'a été modifié pour passer
- [ ] Chaque test porte son identifiant T-USxx-nn et son critère
- [ ] Le code respecte les couches ; la règle ArchUnit passe
- [ ] Droits vérifiés côté serveur ; transitions contrôlées et historisées
- [ ] Aucune dépendance non annoncée, aucun secret, aucun mot de passe en clair
- [ ] Interface en français, utilisable au clavier
- [ ] Tous les tests du projet passent (sous-étape 4)
