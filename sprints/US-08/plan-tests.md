# Plan de tests — US-08 : Tableau de bord du responsable de filière
> Validé le 20/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md (critères), sprints/US-08/plan.md, architecture.md, donnees.md.

Précision validée avec le plan de tests : `ServiceTableauDeBord` vérifie aussi que l'utilisateur a le rôle RESPONSABLE (en plus de la filière), pour que le droit soit vérifié dans la couche application. Cette précision s'ajoute au plan d'implémentation `sprints/US-08/plan.md`, qui n'est pas modifié par cette étape.

Les noms de méthodes de test sont en ASCII (sans accent, apostrophe ni caractère invisible).

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche |
|---|---|---|---|
| E1 | Le nombre d'offres de la filière par statut est affiché, les statuts absents valant 0 | CA-1 | persistance, application, vue |
| E2 | Le nombre de candidatures sur les offres de la filière est affiché, en total et par statut | CA-1 | persistance, application, vue |
| E3 | Taux = étudiants distincts de la filière ayant au moins une candidature ACCEPTEE / étudiants de la filière, 0 % sans étudiant, affiché avec une décimale | CA-2, Q-11 | application, vue |
| E4 | Un étudiant n'est compté qu'une fois ; seuls les étudiants de la filière comptent ; la filière de l'offre acceptée n'a pas d'importance | CA-2, donnees.md | persistance |
| E5 | Le tableau de bord d'une autre filière est refusé (403), rien n'est affiché | CA-3, EF-02, ENF-01 | application |
| E6 | Un étudiant, un tuteur et un visiteur n'ont pas accès | CA-3, EF-02 | config, application |
| E7 | Une filière inexistante donne un 404, avant le contrôle d'appartenance ; une filière existante d'un autre responsable donne un 403 | plan §4, Q-18 | application, web |
| E8 | Les valeurs sont recalculées à chaque affichage et la lecture ne modifie rien | Q-20, plan §7 | application |
| E9 | La redirection `/responsable/tableau-de-bord` mène à la filière du responsable | plan §3 | application, web |
| E10 | Le lien « Tableau de bord » figure sur l'accueil du responsable | plan §4 | vue |
| E11 | Les règles de dépendance R1 à R6 passent toujours | architecture.md | architecture |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Calcul du taux et des totaux dans `TableauDeBord` | JUnit 5 | Aucune |
| Intégration (service) | Comptages, droits d'appartenance et de rôle, lecture seule | Spring Boot Test, `@Transactional` | H2 en mémoire, annulée après chaque test |
| Intégration (web) | Vue, redirection, 404, 403, redirection des visiteurs | MockMvc, Spring Security Test | H2 en mémoire, isolée par test |
| Bout en bout | Sans objet | — | — |
| Architecture | Règles R1 à R6 (classe existante, non modifiée) | ArchUnit | Aucune |

## 3. Liste des tests
| ID | Type | Classe de test | Scénario | Relié à |
|---|---|---|---|---|
| T-US08-01 | Unitaire | `application/TableauDeBordTest` | `calculeLeTauxPlacement` : 3 étudiants dont 1 placé, le taux vaut 1/3 (≈ 33,3 %) | CA-2 |
| T-US08-02 | Unitaire | `application/TableauDeBordTest` | `tauxNulSansEtudiant` : 0 étudiant et 0 placé, le taux vaut 0 sans division par zéro | CA-2 |
| T-US08-03 | Unitaire | `application/TableauDeBordTest` | `tauxCentPourCentQuandTousSontPlaces` : 3 sur 3, le taux vaut 100 % | CA-2 |
| T-US08-04 | Unitaire | `application/TableauDeBordTest` | `totalDesCandidaturesEgalLaSommeDesStatuts` : la ventilation par statut donne le total | CA-1 |
| T-US08-05 | Intégration | `application/ServiceTableauDeBordTest` | `compteLesOffresParStatut` : resp.gi voit 1 brouillon, 1 soumise, 6 publiées, 1 pourvue ; resp.gind voit 0, 0, 1, 0 (statuts absents à 0) | CA-1, E1 |
| T-US08-06 | Intégration | `application/ServiceTableauDeBordTest` | `compteLesCandidaturesDeSaFiliere` : GI a un total de 8 (soumise 2, en étude 2, retenue 1, refusée 1, acceptée 1, retirée 1) ; GIND a 1 (soumise 1), C7 ne compte pas pour GI | CA-1, E2 |
| T-US08-07 | Intégration | `application/ServiceTableauDeBordTest` | `calculeLeTauxDesDonneesDeDemo` : GI a 3 étudiants dont 1 placé ; GIND a 1 étudiant dont 0 placé | CA-2 |
| T-US08-08 | Intégration | `application/ServiceTableauDeBordTest` | `tauxNulPourUneFiliereSansEtudiant` : filière et responsable créés par le test, 0 étudiant et taux 0 | CA-2 (cas limite) |
| T-US08-09 | Intégration | `application/ServiceTableauDeBordTest` | `compteUnEtudiantUneSeuleFois` : etu.gi2 reçoit deux candidatures ACCEPTEE sur deux offres, le numérateur passe de 1 à 2 et non à 3. Deux candidatures ACCEPTEE pour un même étudiant est un état impossible par l'application (Q-10) ; il est construit uniquement par le test, comme garde-fou du « distinct ». | CA-2, E4 |
| T-US08-10 | Intégration | `application/ServiceTableauDeBordTest` | `ignoreLaFiliereDeLOffreAcceptee` : etu.gi2 accepte O6 (GIND), le numérateur de GI passe à 2 (2/3) ; les offres et le taux de GIND ne changent pas | CA-2, donnees.md |
| T-US08-11 | Intégration | `application/ServiceTableauDeBordTest` | `neCompteQueLesEtudiantsDeLaFiliere` : etu.gind1 accepte une offre GI, le taux de GI reste 1/3 et celui de GIND passe à 1/1 | CA-2, E4 |
| T-US08-12 | Intégration | `application/ServiceTableauDeBordTest` | `refuseUneAutreFiliere` : `consulter(2, "resp.gi")` et `consulter(1, "resp.gind")` lèvent `AccessDeniedException` | CA-3, ENF-01 |
| T-US08-13 | Intégration | `application/ServiceTableauDeBordTest` | `signaleUneFiliereInexistante` : `consulter(999, "resp.gi")` lève `FiliereIntrouvableException`, avant le contrôle d'appartenance | E7, Q-18 |
| T-US08-14 | Intégration | `application/ServiceTableauDeBordTest` | `refuseUnUtilisateurNonResponsable` : `consulter(1, "etu.gi1")` et `consulter(1, "tuteur.atlas")` lèvent `AccessDeniedException` | CA-3, EF-02 |
| T-US08-15 | Intégration | `application/ServiceTableauDeBordTest` | `neModifieRien` : le nombre d'entrées d'historique, d'offres et de candidatures et leurs statuts sont identiques avant et après `consulter` | E8, plan §7 |
| T-US08-16 | Intégration | `application/ServiceTableauDeBordTest` | `recalculeAChaqueAppel` : un statut de candidature change entre deux `consulter`, le second résultat le reflète | E8, Q-20 |
| T-US08-17 | Intégration | `application/ServiceTableauDeBordTest` | `donneLaFiliereDuResponsable` : `idFiliereDe("resp.gi")` vaut 1 et `idFiliereDe("resp.gind")` vaut 2 | E9 |
| T-US08-18 | Intégration | `web/TableauDeBordControllerTest` | `afficheLeTableauDeBordDeSaFiliere` : GET `/responsable/filieres/1/tableau-de-bord` avec resp.gi → 200, vue `responsable/tableau-de-bord`, offres par statut, 8 candidatures, « 33,3 % » | CA-1, CA-2 |
| T-US08-19 | Intégration | `web/TableauDeBordControllerTest` | `afficheZeroVirguleZeroPourcentSansPlacement` : resp.gind sur la filière 2 → la page affiche « 0,0 % » | CA-2 |
| T-US08-20 | Intégration | `web/TableauDeBordControllerTest` | `redirigeVersLaFiliereDuResponsable` : GET `/responsable/tableau-de-bord` redirige vers `/responsable/filieres/1/tableau-de-bord` pour resp.gi et vers `/responsable/filieres/2/tableau-de-bord` pour resp.gind | E9 |
| T-US08-21 | Intégration | `web/TableauDeBordControllerTest` | `repond404PourUneFiliereInexistante` : resp.gi sur la filière 999 → 404, vue `error` | E7 |
| T-US08-22 | Intégration | `web/TableauDeBordAccesTest` | `redirigeUnVisiteur` : sans connexion, les 2 URL redirigent vers `**/connexion` | CA-3 |
| T-US08-23 | Intégration | `web/TableauDeBordAccesTest` | `refuseLesAutresRoles` (paramétré) : etu.gi1 et tuteur.atlas sur les 2 URL → 403, `forwardedUrl /acces-refuse`, corps vide | CA-3, EF-02 |
| T-US08-24 | Intégration | `web/TableauDeBordAccesTest` | `refuseUneAutreFiliere` : resp.gind sur la filière 1 et resp.gi sur la filière 2 → 403, `forwardedUrl /acces-refuse`, corps vide (aucune valeur du tableau n'apparaît) | CA-3, ENF-01 |
| T-US08-25 | Intégration | `web/TableauDeBordControllerTest` | `accueilContientLeLien` : l'accueil de resp.gi contient un lien vers `/responsable/tableau-de-bord` | E10 |
| T-US08-26 | Intégration | `web/TableauDeBordAccesTest` | `neProposeAucuneRouteDEcriture` : un POST sur la route avec resp.gi et un jeton CSRF → 405, aucune donnée modifiée (lecture seule) | plan §3, E8 |

La règle ArchUnit existante (R1 à R6, `ArchitectureTest`) doit continuer à passer. Elle n'est pas modifiée et ne compte pas comme nouveau test, car la story ne crée aucun nouveau paquet (E11).

**Comptage : 26 nouveaux tests (4 unitaires, 22 d'intégration : 13 de service et 9 web) + les 6 règles ArchUnit existantes.**

Couverture des critères :
- CA-1 : T-04, 05, 06, 18.
- CA-2 : T-01 à 03, 07 à 11, 18, 19.
- CA-3 : T-12, 14, 22 à 24.

## 4. Données de test
- Chaque test d'intégration est `@Transactional`, avec les données de démonstration de `donnees-demo.sql` (filières 1 = GI et 2 = GIND, offres O1 à O10, candidatures C1 à C9). Les modifications sont annulées à la fin de chaque test.
- T-08 crée lui-même une filière et un responsable (empreinte BCrypt fictive), sans toucher aux données de démonstration.
- T-09, 10, 11, 15 et 16 ajoutent ou changent des candidatures par les repositories et le domaine, dans la transaction du test.
- Les tests unitaires (T-01 à 04) construisent `TableauDeBord` directement, sans Spring.
- Les tests web utilisent une classe de base `BaseTableauDeBordTest` calquée sur `BaseValidationOffreTest` (méthode `compte(...)`). Aucune classe de test existante n'est modifiée.
- Aucun test ne dépend de l'ordre d'exécution.

## 5. Tests de bout en bout
Sans objet pour cette story : US-08 n'est ni « candidater » ni « accepter un stage ».

## 6. Ce qui n'est pas testé automatiquement, et pourquoi
- **Essai réel en fin de sprint** (plan.md §8), fait à la main avec l'application lancée :
  - resp.gi voit le taux 33,3 % ;
  - resp.gind voit 0 % ;
  - resp.gind reçoit un 403 sur la filière 1 ;
  - etu.gi1 et tuteur.atlas reçoivent un 403.
- **Lisibilité et usage au clavier** (ENF-04) : contrôle visuel de la page, sans JavaScript.
- **Couverture** : mesurée par JaCoCo (`verify`), cible d'au moins 60 % sur `application` et `domaine` (ENF-02).
- Le comportement HTTP exact des erreurs techniques est déjà couvert par `AccesRefuseTest`.
