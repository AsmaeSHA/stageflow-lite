# Plan d'implémentation — US-09 : Date limite de candidature
> Validé le 22/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant que tuteur entreprise, je veux saisir une date limite de candidature sur mon offre afin de ne plus recevoir de candidatures après cette date.
Couvre DC-01 (qui complète EF-03, EF-05 et EF-06) et EF-02. Elle dépend d'US-01, US-02, US-04 et US-05, qui sont terminées.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise (classe, méthode, vue) | Couche |
|---|---|---|
| CA-1 : saisie de la date | `Offre.fixerDateLimite` (brouillon seulement), `OffreService.creer` et `modifier`, champ date du formulaire, affichage sur le détail du tuteur | domaine, application, web, vues |
| CA-2 : consultation | filtre de `OffreRepository.rechercherPubliees` ; `ServiceCandidature.consulter` lève `DateLimiteDepasseeException`, affichée sur la page 403 | persistance, application, web |
| CA-3 : candidature | `ServiceCandidature.candidater` fait le même contrôle avant tout enregistrement | application |
| CA-4 : jour même, offre sans date | `Offre.dateLimiteDepassee(jour)` est vrai seulement si `jour` est après la date limite | domaine |

## 3. Périmètre
- **Inclus :** saisie, affichage au tuteur, filtrage de la liste et de la recherche, refus du détail et de la candidature, données de démonstration.
- **Exclu :** affichage de la date à l'étudiant ou au responsable, prolongation d'une offre publiée, changement de statut à l'expiration, tableau de bord.

## 4. Fichiers concernés, par couche
Chemins sous `src/main/java/ma/ensa/stageflow` ou `src/main/resources`.

| Fichier | Créer / Modifier | Contenu prévu |
|---|---|---|
| `domaine/Offre.java` | Modifier | champ `LocalDate dateLimiteCandidature`, `fixerDateLimite`, `dateLimiteDepassee` |
| `persistance/OffreRepository.java` | Modifier | `rechercherPubliees` reçoit `aujourdhui` : date vide ou postérieure ou égale |
| `application/SaisieOffre.java` | Créer | record des champs saisis, date comprise |
| `application/DateLimiteDepasseeException.java` | Créer | sous-classe d'`AccessDeniedException`, message « La date limite de candidature est dépassée » |
| `application/OffreService.java` | Modifier | `creer` et `modifier` acceptent `SaisieOffre`. Les anciennes signatures (gardées pour les tests existants) appellent les nouvelles avec une date vide, sans dupliquer la logique |
| `application/OffreVue.java` | Modifier | ajout de la date |
| `application/ServiceCandidature.java` | Modifier | `Clock` injecté ; liste, détail et candidature utilisent ce même `Clock` |
| `web/OffreForm.java` | Modifier | champ `LocalDate` facultatif |
| `web/OffreController.java` | Modifier | transmet `SaisieOffre` au service |
| `web/CandidatureController.java` | Modifier | `@ExceptionHandler` limité à `DateLimiteDepasseeException` (jamais `AccessDeniedException` en général) : statut 403, vue `acces-refuse` avec le message |
| `templates/tuteur/offre-form.html` | Modifier | champ `type="date"`, erreur en français |
| `templates/tuteur/offre-detail.html` | Modifier | affichage de la date |
| `templates/acces-refuse.html` | Modifier | affiche le message s'il existe |
| `config/HorlogeConfig.java` | Créer | bean `Clock` (fuseau du serveur) |
| `donnees-demo.sql` | Modifier | dates d'O2, O9 et O10 |

## 5. Règles métier
- Aucune nouvelle transition de statut.
- La règle « date limite dépassée » est dans le domaine ; le service lui donne la date du jour, lue sur `Clock`.
- La filière et le statut sont vérifiés avant la date : un étudiant d'une autre filière reçoit le refus habituel et n'apprend rien sur la date.
- Les tests de date figent le `Clock` (`Clock.fixed`) et fixent leurs propres dates, sans s'appuyer sur celles d'O9 et O10.

## 6. Contrôle des droits (EF-02, ENF-01)
- **Saisie :** tuteur de l'entreprise, sur un brouillon ; contrôles existants d'`OffreService` et du domaine.
- **Consultation et candidature :** vérifiées dans `ServiceCandidature` à chaque requête. Après la date, l'accès direct et l'envoi donnent un 403 avec « La date limite de candidature est dépassée ».
- **Candidatures déjà déposées :** inchangées (Q-24).

## 7. Historique (RG-02)
Sans objet : l'expiration ne change aucun statut ; les historisations existantes restent telles quelles.

## 8. Données de démonstration
- O2 : 15/12/2026. O9 : `CURRENT_DATE` + 30 jours. O10 : `CURRENT_DATE`.
- Supprimer la base locale `data/` avant la vérification manuelle.

## 9. Dépendances Maven nouvelles
Aucune.

## 10. Points ouverts
- La date n'est pas affichée à l'étudiant (décidé à la validation).
- Un étudiant qui envoie le formulaire après la date arrive sur la page 403 et perd sa lettre : accepté, à noter dans le bilan.
- Les anciennes signatures de `creer` et `modifier` ne servent qu'aux tests existants. Appelée ainsi, `modifier` vide la date limite.
- Pas de nouveau test de bout en bout : US-09 n'est pas l'un des deux parcours principaux.
- Le périmètre devrait tenir dans les 3 heures.
