# Plan de tests — US-04 : Consulter et rechercher les offres de sa filière
> Validé le 20/12/2026, avec modifications. Sources : specification.md (critères), sprints/US-04/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| E1 | La liste ne contient que les offres « publiées » de la filière de l'étudiant, jamais celles d'une autre filière, un brouillon, une soumise ou une pourvue | CA-1, EF-02 | persistance (requête), application |
| E2 | Un mot-clé ne garde que les offres dont le titre ou la description le contient ; un lieu, que celles dont le lieu le contient | CA-2, EF-05 | persistance, application |
| E3 | Mot-clé et lieu ensemble : les deux doivent correspondre | CA-2 | persistance |
| E4 | Sans critère (absent, vide ou blanc), toutes les offres publiées de la filière sont affichées | CA-2 | application, web |
| E5 | Les critères ne peuvent jamais élargir la liste au-delà de la filière et du statut | CA-1, EF-02 | persistance |
| E6 | Interprétations validées : casse ignorée, accents non ignorés, mot-clé en une seule chaîne contiguë, troncature à 150 (mot-clé) et 100 (lieu) | plan.md §5 | application |
| E7 | `%`, `_` et `\` saisis sont cherchés littéralement ; une chaîne d'injection ne provoque ni erreur ni fuite | plan.md §5, ENF-01 | application, persistance |
| E8 | `listerOffres(identifiant)` garde son comportement (délègue à `listerOffres(identifiant, null, null)`) | plan.md §4 | application |
| E9 | La recherche n'écrit rien (aucune candidature ni historique) | plan.md §7 | application |
| E10 | Formulaire : critères conservés après la recherche, lieu affiché, messages « aucun résultat » et « aucune offre ouverte » distincts, saisie réaffichée échappée (XSS) | CA-2 | web, vue |
| E11 | Accès à la liste : visiteur redirigé, tuteur et responsable en 403, filière prise dans la session et non dans un paramètre | EF-02, ENF-01 | config, application |
| E12 | Détail d'une offre d'une autre filière ou non publiée : refusé ; offre inexistante : 404 ; offre de sa filière publiée : accessible | CA-3 | application, web |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | **Aucun nouveau test.** US-04 ne modifie pas le domaine, et la normalisation des critères est dans un service qui interroge la base : elle est testée en intégration. | JUnit 5 | Aucune |
| Intégration (service + persistance) | Requête de recherche, normalisation, interprétations, lecture seule | JUnit 5, Spring Boot Test | H2 en mémoire, un test = une transaction annulée |
| Intégration (web + sécurité) | Rendu de la liste et du formulaire, droits par rôle, détail (CA-3) | MockMvc, Spring Security Test | H2 en mémoire, transaction annulée |
| Bout en bout | Sans objet (voir §5) | — | — |
| Architecture | Les règles R1 à R6 existantes doivent continuer à passer ; aucun nouveau paquet, donc aucune nouvelle règle | ArchUnit | Aucune |

Les tests de recherche utilisent les offres de démonstration (O3 à O10 pour GI, O6 pour GIND). Les cas qui demandent des données particulières les créent eux-mêmes dans leur transaction.

**Convention :** les noms de méthodes de test sont en ASCII uniquement, sans accent ni caractère invisible.

## 3. Liste des tests
Tous les tests sont de type intégration. Les chemins de classes partent de `src/test/java/ma/ensa/stageflow/`.

**3a. Service et persistance** — classe `application/ServiceRechercheOffresTest`

| ID | Scénario | Relié à |
|---|---|---|
| T-US04-01 | `listeSansCritereLesOffresPublieesDeLaFiliere` — Étant donné `etu.gi1` (et `etu.gind1`) / Quand `listerOffres(id, null, null)` / Alors 3, 4, 7, 8, 9, 10 (et 6 pour GIND) | CA-1, CA-2 |
| T-US04-02 | `lAncienneSignatureDelegueSansCritere` — Quand `listerOffres(id)` / Alors même résultat que `listerOffres(id, null, null)` | E8, plan §4 |
| T-US04-03 | `lesCriteresNeRevelentNiNonPublieesNiAutreFiliere` — Quand `etu.gi1` cherche « Refonte » (O1 brouillon), « Application mobile » (O2 soumise), « Automatisation » (O5 pourvue), « Optimisation » (O6 de GIND) / Alors liste vide pour chacun | CA-1, E5 |
| T-US04-04 | `chercheLeMotCleDansLeTitre` — mot-clé « stock » / Alors O3 seule | CA-2 |
| T-US04-05 | `chercheLeMotCleDansLaDescription` — « demandes » / Alors O9 (absent du titre) ; « indicateurs » / Alors O4 et O10 | CA-2 |
| T-US04-06 | `ignoreLaCasseDuMotCle` — « STOCK » et « stock » / Alors O3 | E6 |
| T-US04-07 | `chercheLeLieuParContenuSansCasse` — « tanger » / Alors O4 et O8 (pas O5 pourvue) ; « CASA » / Alors O3 et O9 | CA-2 |
| T-US04-08 | `combineMotCleEtLieu` — « tableau » seul / Alors O4 et O10 ; « tableau » + « Kénitra » / Alors O10 ; « tableau » + « Rabat » / Alors vide | CA-2 |
| T-US04-09 | `renvoieUneListeVideSansCorrespondance` — « zzz » / Alors vide, sans exception | CA-2 |
| T-US04-10 | `ignoreLesCriteresBlancsEtRogneLesEspaces` — `""`, `"   "` pour l'un ou l'autre / Alors liste complète ; `"  stock  "` / Alors O3 | CA-2, E4 |
| T-US04-11 | `neIgnorePasLesAccents` — « kenitra » / Alors vide ; « Kénitra » / Alors O10 | E6, interprétation validée |
| T-US04-12 | `traiteLeMotCleCommeUneChaineContigue` — « gestion de stock » / Alors O3 ; « stock gestion » / Alors vide | E6, interprétation validée |
| T-US04-13 | `tronqueLeMotCleACentCinquante` — offre GI publiée créée par le test, de titre 150 `a` ; mot-clé de 150 `a` + 50 `b` / Alors l'offre est trouvée sans erreur | E6 |
| T-US04-14 | `tronqueLeLieuACent` — même principe avec un lieu de 100 caractères et un critère de 150 | E6 |
| T-US04-15 | `chercheLitteralementPourcentSousLigneEtAntislash` — offre créée « Remise 100% bio » ; « % » / Alors cette offre seule ; « _ » et `\` / Alors vide (pas toutes les offres) | E7 |
| T-US04-16 | `neSeLaisseNiInjecterNiPlanter` — `' OR '1'='1` en mot-clé puis en lieu / Alors vide, sans exception | E7, ENF-01 |
| T-US04-17 | `nIsolePasQueLaFiliereDeLEtudiant` — « Kénitra » / Alors O10 pour `etu.gi1` et O6 pour `etu.gind1` | CA-1, EF-02 |
| T-US04-18 | `neRienEcrireEnRecherche` — comptes de candidatures et d'historique identiques avant et après plusieurs recherches | E9, plan §7 |
| T-US04-19 | `refuseUnCompteInconnu` — identifiant inconnu avec critères / Alors `AccessDeniedException` | EF-02 |

**3b. Web : rendu** — classe `web/RechercheOffresControllerTest` (étend `BaseCandidatureTest`, sans le modifier)

| ID | Scénario | Relié à |
|---|---|---|
| T-US04-20 | `afficheSeulementLesOffresPublieesDeSaFiliere` — `etu.gi1`, `GET /etudiant/offres` / Alors 200, les 6 titres présents, ceux de O1, O2, O5 et O6 absents | CA-1 |
| T-US04-21 | `filtreParMotCleEtRemplitLeChamp` — `?motCle=stock` / Alors O3 seule, champ mot-clé prérempli | CA-2 |
| T-US04-22 | `filtreParLieuEtRemplitLeChamp` — `?lieu=tanger` / Alors O4 et O8, champ lieu prérempli | CA-2 |
| T-US04-23 | `filtreParMotCleEtLieu` — `?motCle=tableau&lieu=Kénitra` / Alors O10 seule, deux champs préremplis | CA-2 |
| T-US04-24 | `affichePartoutSansCritereAvecParametresVides` — `?motCle=&lieu=` / Alors les 6 offres | CA-2, E4 |
| T-US04-25 | `annonceAucunResultat` — `?motCle=zzz` / Alors « Aucune offre ne correspond à votre recherche », sans « Aucune offre ouverte » | CA-2, E10 |
| T-US04-26 | `annonceQuAucuneOffreEstOuverte` — étudiant d'une filière sans offre publiée (créée par le test), sans critère / Alors « Aucune offre ouverte pour votre filière » | CA-1, E10 |
| T-US04-27 | `afficheLeLieuEtUnLienVersLeDetail` — Alors chaque ligne montre le lieu et un lien `/etudiant/offres/{id}` | CA-2, E10 |
| T-US04-28 | `echappeLaSaisieReaffichee` — `?motCle=<script>alert(1)</script>` / Alors la page contient `&lt;script&gt;` et aucune balise `<script>` issue de la saisie | E10, ENF-01 |

**3c. Web : droits d'accès** — classe `web/RechercheOffresAccesTest` (étend `BaseCandidatureTest`)

| ID | Scénario | Relié à |
|---|---|---|
| T-US04-29 | `redirigeUnVisiteurVersLaConnexion` — `GET /etudiant/offres?motCle=stock` sans compte / Alors redirection vers la connexion | EF-02 |
| T-US04-30 | `refuseTuteurEtResponsableSurLaListe` (paramétré : `tuteur.atlas`, `resp.gi`) — liste avec critères / Alors 403 et page de refus | EF-02, E11 |
| T-US04-31 | `ignoreUneFiliereFournieParLeClient` — `etu.gi1` avec `?idFiliere=2&filiere=2` / Alors la même liste que sans ces paramètres, sans O6 | E11, ENF-01 |
| T-US04-32 | `ouvreLeDetailDUneOffreDeSaFiliere` — `etu.gi1`, `GET /etudiant/offres/3` / Alors 200, titre de O3 | CA-3 (cas passant) |
| T-US04-33 | `refuseLeDetailDUneAutreFiliere` (paramétré : `etu.gi1`→O6, `etu.gind1`→O3) / Alors 403 | CA-3 |
| T-US04-34 | `refuseLeDetailDUneOffreNonPubliee` (paramétré : O1 brouillon, O2 soumise, O5 pourvue, avec `etu.gi1`) / Alors 403 | CA-3 |
| T-US04-35 | `repond404PourUneOffreInexistante` — `etu.gi1`, offre 9999 / Alors 404 | CA-3 |
| T-US04-36 | `refuseLeDetailAuTuteurEtAuResponsableEtRedirigeLeVisiteur` — O3 avec `tuteur.atlas`, `resp.gi`, sans compte / Alors 403, 403, redirection | EF-02, CA-3 |
| T-US04-37 | `laPageDeRefusNeMontrePasLaRessource` — détail interdit (`etu.gi1`→O6) / Alors le titre de O6 n'apparaît pas dans la réponse | CA-3, ENF-01 |

**Totaux : 37 tests d'intégration, 0 unitaire, 0 bout en bout, ArchUnit : 6 règles existantes à repasser.**

## 4. Données de test
- **Comptes de démonstration**, déjà chargés : `etu.gi1`, `etu.gi2`, `etu.gind1`, `tuteur.atlas`, `resp.gi`.
- **Offres de démonstration, utilisées en lecture seule :** O3 « API de gestion de stock » (Casablanca), O4 « Tableau de suivi de production » (Tanger), O7 « Portail de réservation de salles » (Rabat), O8 « Supervision de capteurs » (Tanger), O9 « Outil de gestion des tickets » (Casablanca), O10 « Tableau de bord qualité » (Kénitra), pour GI ; O6 pour GIND ; O1, O2 et O5 comme offres cachées.
- **Données créées par le test dans sa propre transaction, annulée à la fin :**
  - T-US04-13 et 14 : une offre GI publiée au titre ou au lieu de longueur exacte ;
  - T-US04-15 : une offre « Remise 100% bio » ;
  - T-US04-26 : une filière sans offre et un étudiant qui y est rattaché.
- Ces créations réutilisent les constructeurs et fabriques de tests existants (par exemple ceux de `OffreServiceTest`), sans les modifier.
- Aucun test ne dépend de l'ordre d'exécution. Les assertions sur les listes comparent les identifiants d'offres des données de démonstration, comme T-US05-13.
- **Aucun test existant n'est modifié.** Les classes de base d'US-05 (`BaseCandidatureTest`) sont étendues, pas changées.

## 5. Tests de bout en bout
Sans objet pour cette story. US-04 n'est ni le parcours « candidater » ni « accepter un stage » (`architecture.md`). Le test Playwright de candidature (US-05) part déjà de la liste des offres.

## 6. Ce qui n'est pas testé automatiquement, et pourquoi
- **Mise en forme CSS du formulaire et lisibilité :** vérification visuelle à la main.
- **Navigation au clavier (ENF-04) :** à parcourir à la main (champ mot-clé, champ lieu, « Rechercher », « Réinitialiser », liens), comme pour US-05.
- **Lien « Réinitialiser » :** seule sa destination (`/etudiant/offres`) est vérifiée à la main ; son effet est déjà couvert par T-US04-24.
- **Performance sur beaucoup d'offres :** hors besoin (pas de pagination prévue).
- **Couverture :** objectif d'au moins 60 % (ENF-02) sur `application` et `domaine`, mesuré par `.\mvnw.cmd verify` ; US-04 n'ajoute que de la logique d'application, entièrement exercée par les tests 01 à 19.
