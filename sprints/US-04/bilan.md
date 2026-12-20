# Bilan — US-04 : Consulter et rechercher les offres de sa filière

- Statut : Terminée
- Pilote : HA   Validatrice : IK
- Exigences couvertes : EF-02, EF-05 (aucune règle de gestion propre ; aucune transition de statut, donc RG-01 et RG-02 sans objet)

## Tests
| Type | Prévus (plan-tests) | Écrits | Réussis | Échoués |
|---|---|---|---|---|
| Unitaires | 0 | 0 | — | — |
| Intégration (MockMvc, sécurité) | 37 | 37 | 41 exécutions | 0 |
| Bout en bout (Playwright) | 0 | 0 | — | — |
| Architecture (ArchUnit) | 6 existants, aucun nouveau | 0 | 6 | 0 |

Les 37 tests d'intégration donnent 41 exécutions, car T-US04-30, 33 et 34 sont paramétrés.

Critères d'acceptation couverts : CA-1 ✔, CA-2 ✔, CA-3 ✔.
Tests de tout le projet : 272 réussis sur 273. Le seul échec est `CandidaterE2ETest` (US-05) : le navigateur Playwright n'est pas installé sur ce poste, échec d'environnement déjà connu. Couverture JaCoCo `domaine` + `application` : 98,8 % des lignes (321 sur 325).
Vérification à la main : `CandidaterE2ETest` n'étant pas exécutable ici, la recherche et le parcours « candidater » ont été essayés dans l'application. `etu.gi1` est refusé parce qu'il a déjà un stage accepté (Q-10), et la candidature d'`etu.gi2` est bien créée. La navigation au clavier (ENF-04) n'a pas été relevée pour ce sprint.

## SonarQube — nouveau code (PR #11)
| Quality gate | Bugs | Vulnérabilités | Hotspots | Code smells | Couverture | Duplication |
|---|---|---|---|---|---|---|
| Passed | 0 | 0 | 0 | 0 | 100,0 % | 0,0 % |

518 lignes de nouveau code. Aucun problème ouvert.

## Écarts avec le plan
- Code : attribut de modèle `recherche` ajouté au contrôleur pour choisir entre les deux messages « aucune offre », sans l'avoir nommé dans `plan.md`.
- `style.css` non modifié : le « si besoin » du plan ne s'est pas présenté.
- `findByFiliereCibleeIdAndStatutOrderById` conservée, car `ServiceValidationOffre` (US-03) l'utilise toujours.
- Analyse Sonar lancée avec `-Dmaven.test.failure.ignore=true`, validé avec le plan, pour que l'échec Playwright n'empêche pas l'envoi. La couverture envoyée exclut donc ce parcours.
- `./mvnw` sous bash ne peut pas télécharger Maven faute de réseau : toutes les commandes sont passées par `.\mvnw.cmd`.

## Contrôle humain
- Décisions sur ce sprint : 2 VALIDÉ, 5 VALIDÉ AVEC MODIFICATIONS (dont le plan du bilan), 6 ACCEPTÉ (hors bilan), 0 À REPRENDRE. Elles viennent de la conversation, `validations.md` ne contenant pas encore de ligne US-04.
- Défauts interceptés par le binôme :
  - noms de méthodes de test avec accent et un espace de largeur nulle dans le plan de tests, corrigés avant l'écriture ;
  - `listerOffres(identifiant)` à conserver, avec ses tests d'US-05 intacts ;
  - quatre interprétations de recherche (titre et description, casse sans accents, troncature, chaîne contiguë) tranchées et notées dans le plan ;
  - un `VALIDÉ` mal formé (`cVALIDÉ`) traité comme une discussion et renvoyé ;
  - tentative d'installation de Playwright évitée (échec d'environnement connu) et exécution limitée à un seul `verify`.

## Temps et coût
| Durée | Messages à l'agent | Requêtes consommées |
|---|---|---|
| Environ 50 min (18:43 à 19:35) | environ 20 (approximatif, dont le « cVALIDÉ » mal formé) | 46 avant le bilan |

Compteurs Claude Code (`/usage`) : session 54 % → 74 % ; semaine 17 % → 20 % ; coût estimé 1,96 $ ; durée API 7 min 32 s. Le pourcentage de session inclut aussi l'usage d'un assistant conversationnel hors Claude Code.

## Pour la suite
- Relancer `CandidaterE2ETest` sur un poste où le navigateur Playwright est installé : ce parcours passe par la liste d'offres que cette story modifie.
- Recherche sensible aux accents (« kenitra » ne trouve pas « Kénitra ») : interprétation retenue, à revoir si le client la refuse.
- Mot-clé cherché seulement dans le titre et la description, pas dans le nom de l'entreprise.
- `offres.html`, `CandidatureController` et `ServiceCandidature` sont partagés avec US-05 : la branche fusionnée en second réconcilie ces fichiers.
