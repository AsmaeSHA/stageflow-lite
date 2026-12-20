# Plan d'implémentation — US-04 : Consulter et rechercher les offres de sa filière
> Validé le 20/12/2026, avec modifications. Sources : specification.md, donnees.md, architecture.md.

## 1. Rappel de la story
En tant qu'étudiant, je veux consulter les offres publiées de ma filière et les rechercher par mot-clé et par lieu afin de trouver un stage qui me convient.

Exigences : EF-02, EF-05. Aucune règle de gestion propre à cette story. Elle dépend seulement d'US-01, qui est terminée.

US-05 est déjà dans la branche. Elle a posé la route `GET /etudiant/offres`, le gabarit `etudiant/offres.html`, le détail d'une offre et son contrôle d'accès. US-04 les complète et n'en crée pas de seconde version.

## 2. Critères d'acceptation → réponse du plan
| Critère | Ce qui le réalise | Couche |
|---|---|---|
| CA-1 : seulement les offres publiées de sa filière | `OffreRepository.rechercherPubliees`, qui filtre toujours sur la filière de l'étudiant et sur `PUBLIEE`, quels que soient les critères ; `ServiceCandidature.listerOffres` | persistance, application |
| CA-2 : mot-clé et/ou lieu | `rechercherPubliees(idFiliere, motCle, lieu)` ; `listerOffres(identifiant, motCle, lieu)` normalise les critères ; `CandidatureController.offres` lit `?motCle=&lieu=` ; formulaire GET dans `offres.html` | persistance, application, web, vue |
| CA-2 : sans critère, tout est affiché | critère absent ou blanc ignoré ; `listerOffres(identifiant)` délègue à `listerOffres(identifiant, null, null)` | application |
| CA-3 : détail d'une autre filière ou non publiée | déjà réalisé par `ServiceCandidature.offreOuverte` (403) et `OffreIntrouvableException` (404) ; US-04 ajoute des tests de lecture dédiés, sans nouveau code | application |

## 3. Périmètre
**Inclus :**
- la recherche par mot-clé et par lieu sur la liste des offres ;
- le formulaire de recherche, la conservation des critères après la recherche, le message « Aucune offre ne correspond à votre recherche » ;
- le lieu affiché dans chaque ligne de la liste.

**Exclu :**
- tri, pagination, filtres par durée ou par entreprise (hors besoin.md) ;
- US-06 à US-08 ;
- toute modification de la candidature (US-05) ;
- test de bout en bout Playwright (`architecture.md` n'en prévoit que pour « candidater » et « accepter »).

## 4. Fichiers concernés
Les chemins Java partent de `src/main/java/ma/ensa/stageflow/`, les gabarits et le style de `src/main/resources/`.

| Fichier | Action | Contenu prévu |
|---|---|---|
| `persistance/OffreRepository.java` | Modifier | `rechercherPubliees(idFiliere, motCle, lieu)`, requête `@Query` JPQL paramétrée, triée par id |
| `application/ServiceCandidature.java` | Modifier | `listerOffres(identifiant, motCle, lieu)` : normalisation, troncature, échappement de `%`, `_` et `\`, appel de la requête. `listerOffres(identifiant)` est conservée et délègue à `listerOffres(identifiant, null, null)` |
| `web/CandidatureController.java` | Modifier | `offres(...)` accepte `@RequestParam(required = false) motCle` et `lieu`, et les remet dans le modèle |
| `templates/etudiant/offres.html` | Modifier | formulaire `GET` (mot-clé, lieu, « Rechercher », « Réinitialiser »), lieu dans chaque ligne, deux messages vides distincts (aucune offre ouverte / aucun résultat) |
| `static/css/style.css` | Modifier si besoin | mise en forme du formulaire |

Réutilisés tels quels : `OffreOuverte`, `ServiceCandidature.consulter` et `offreOuverte`, `SecurityConfig`. Aucun fichier du `domaine` n'est touché. **Aucun test existant n'est modifié.**

## 5. Règles métier
Aucune transition de statut.

- **Invariant de lecture :** les offres renvoyées sont toujours `PUBLIEE` et de la filière de l'étudiant. La requête l'impose ; les critères ne font que restreindre.
- **Sécurité de la requête :** requête paramétrée, aucune concaténation. `%`, `_` et `\` saisis sont échappés pour être cherchés littéralement.
- **Critère vide :** un critère absent ou blanc, après `trim`, est ignoré.
- **Mot-clé et lieu ensemble :** les deux doivent correspondre (ET).
- **Où :** requête dans `persistance`, normalisation dans `application`. Le contrôleur ne fait que transmettre.

**Interprétations retenues** (validées avec le plan, à reporter dans le bilan) :
- **Mot-clé** : cherché dans le titre et la description seulement, pas dans le nom de l'entreprise.
- **Accents** : recherche insensible à la casse mais pas aux accents (« kenitra » ne trouve pas « Kénitra »).
- **Critères trop longs** : tronqués silencieusement à 150 caractères (mot-clé) et 100 (lieu), comme les champs de l'offre (Q-16).
- **Mot-clé en plusieurs mots** : une seule chaîne contiguë, sans découpage en mots.

## 6. Contrôle des droits (EF-02, ENF-01)
| Qui | Résultat | Vérifié dans |
|---|---|---|
| Visiteur | redirection vers la connexion | `SecurityConfig` |
| Tuteur ou responsable | 403 avec la page de refus | `SecurityConfig` (`/etudiant/**`) |
| Étudiant, liste | uniquement sa filière, prise dans la session ; `motCle` et `lieu` ne sont que des filtres | `ServiceCandidature` |
| Étudiant, détail d'une offre d'une autre filière ou non publiée | 403 (Q-18) | `ServiceCandidature.offreOuverte` (existant) |
| Étudiant, détail d'une offre inexistante | 404 | `OffreIntrouvableException` (existant) |

Une offre d'une autre filière ou non publiée n'apparaît jamais dans les résultats, même si un critère la vise exactement.

## 7. Historique (RG-02)
Sans objet : la story ne crée ni ne change aucun statut.

## 8. Données de démonstration
Aucun changement. Offres existantes utiles à la main :
- **GI, publiées** (`etu.gi1`, `etu.gi2`) : O3 « API de gestion de stock » (Casablanca), O4 « Tableau de suivi de production » (Tanger), O7 « Portail de réservation de salles » (Rabat), O8 « Supervision de capteurs » (Tanger), O9 « Outil de gestion des tickets » (Casablanca), O10 « Tableau de bord qualité » (Kénitra).
- **Doivent rester cachées pour GI :** O1 (brouillon), O2 (soumise), O5 (pourvue, Tanger, « Automatisation des tests »), O6 (publiée, filière GIND, Kénitra).
- **Essais :**
  - lieu « tanger » → O4 et O8, pas O5 ;
  - mot-clé « tableau » → O4 et O10 ;
  - mot-clé « tableau » et lieu « Kénitra » → O10 seul ;
  - lieu « Kénitra » avec `etu.gind1` → O6 ;
  - mot-clé « tests » avec un étudiant GI → aucun résultat (O5 est pourvue).

## 9. Dépendances Maven nouvelles
Aucune.

## 10. Points ouverts
- Les choix sur le champ du mot-clé, les accents, la troncature et les mots multiples sont tranchés (voir §5).
- Les tests de CA-3 (détail) sont de nouveaux tests de lecture propres à US-04, sans toucher aux tests existants d'US-05.
- Fichiers partagés avec US-05 (`CandidatureController`, `ServiceCandidature`, `offres.html`) : US-05 est déjà fusionnée dans la branche, donc risque de conflit faible.
- Durée estimée de 1 h à 1 h 30, sous les 3 heures. Si besoin, on retirerait « Réinitialiser » et la mise en forme CSS.
