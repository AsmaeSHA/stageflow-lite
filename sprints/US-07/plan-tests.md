# Plan de tests — US-07 : Accepter ou retirer une candidature
> Validé le 20/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md (critères), sprints/US-07/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| E1 | L'acceptation passe la candidature à « acceptée », retire les autres actives et attribue un poste | CA-1, EF-08 | domaine, application |
| E2 | L'offre passe à « pourvue » au dernier poste seulement | CA-2 | domaine |
| E3 | Sans poste disponible, rien ne change et un message s'affiche | CA-3, Q-9 | domaine, web |
| E4 | Le retrait n'est possible que depuis « soumise » ou « en étude » | CA-4, EF-09 | domaine |
| E5 | Seul le propriétaire peut consulter, accepter ou retirer | CA-5, EF-02, ENF-01 | application, web |
| E6 | Aucune transition interdite | RG-01 | domaine |
| E7 | Chaque changement est historisé, dans la même transaction | RG-02 | application |
| E8 | Postes attribués ≤ nombre de postes, un seul stage accepté, aucune candidature active ensuite | invariants, Q-19 | domaine, application |
| E9 | Les couches sont respectées | R1 à R6 | architecture |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | transitions et invariants du domaine | JUnit 5 | aucune |
| Intégration | service, historique, droits, pages | Spring Boot Test, MockMvc, Spring Security Test | H2 en mémoire |
| Bout en bout | « accepter un stage » | Playwright for Java | H2 avec données de démo |
| Architecture | R1 à R6 | ArchUnit (`ArchitectureTest` existant) | aucune |

## 3. Liste des tests

### Unitaires : `domaine/CandidatureDecisionTest`
| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US07-01 | `accepteUneCandidatureRetenue` : retenue, offre à 2 postes → acceptée, 1 poste attribué, offre publiée | CA-1, CA-2 |
| T-US07-02 | `pourvoitLOffreAuDernierPoste` : 1 poste restant → offre pourvue | CA-2 |
| T-US07-03 | `refuseSansPosteDisponible` : offre complète → message, candidature retenue, compteur inchangé | CA-3, invariant |
| T-US07-04 | `refuseDAccepterHorsRetenue` : les 5 autres statuts → refus, offre inchangée | CA-5, RG-01 |
| T-US07-05 | `retireUneCandidatureSoumiseOuEnEtude` : → retirée | CA-4 |
| T-US07-06 | `refuseLeRetraitManuel` : retenue, acceptée, refusée, retirée → refus | CA-4, RG-01 |
| T-US07-07 | `retireAutomatiquementLesActives` : soumise, en étude, retenue → retirée | CA-1 |
| T-US07-08 | `neRetirePasAutomatiquementUnEtatFinal` : acceptée, refusée, retirée → refus | RG-01 |
| T-US07-09 | `nAttribueUnPosteQueSurUneOffrePubliee` : brouillon, soumise → refus | RG-01 |

### Intégration, service : `application/`
| ID | Classe et méthode : scénario | Relié à |
|---|---|---|
| T-US07-10 | `ServiceDecisionTest.accepteEtRetireLesAutres` : `etu.gi2` accepte C3 → C4, C8, C9 retirées ; O3 à 1 poste, publiée ; les candidatures des autres sont inchangées | CA-1 |
| T-US07-11 | `ServiceDecisionTest.historiseChaqueChangement` : 4 entrées avec ancien et nouveau statut, auteur, date ; aucune pour l'offre | CA-1, RG-02 |
| T-US07-12 | `ServiceDecisionTest.pourvoitEtHistoriseLOffre` : dernier poste → offre pourvue, entrée publiée → pourvue ; les candidatures des autres sont inchangées | CA-2, RG-02, Q-17 |
| T-US07-13 | `ServiceDecisionTest.nEcritRienSansPoste` : offre complète → refus, statuts et historique inchangés | CA-3 |
| T-US07-14 | `ServiceDecisionTest.retireEtHistorise` : C4 (soumise) et C9 (en étude) | CA-4, RG-02 |
| T-US07-15 | `ServiceDecisionTest.refuseDeRetirerUneRetenue` : C3 → refus, rien d'écrit | CA-4 |
| T-US07-16 | `ServiceDecisionTest.interditDeRecandidaterApresAcceptationOuRetrait` : nouvelle candidature refusée | invariants, EF-06 |
| T-US07-17 | `ServiceDecisionTest.refuseLaCandidatureDAutrui` : `etu.gi3` consulte, accepte, retire C3 ou C4 → accès refusé, rien d'écrit | CA-5 |
| T-US07-18 | `ServiceDecisionTest.signaleUneCandidatureInexistante` : → `CandidatureIntrouvableException` | plan §4 |
| T-US07-19 | `AcceptationAtomiciteTest.annuleToutSiLHistoriqueEchoue` : échec à la dernière écriture → statuts, poste et historique inchangés | CA-1, RG-02 |
| T-US07-20 | `AcceptationConcurrenceTest.nAttribuePasDeuxFoisLeDernierPoste` : deux étudiants en parallèle → un seul succès, 1 poste, l'autre reste retenue | CA-3, Q-19 |

### Intégration, web : `web/`
Classe `DecisionCandidatureTest`, sauf T-US07-34 (`DecisionConflitTest`).

| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US07-21 | `lieChaqueCandidatureASaPage` : liens « Consulter » dans la liste | CA-5 |
| T-US07-22 | `proposeLAccepterSurUneRetenue` : bouton « Accepter », avertissement, pas de « Retirer », jeton CSRF | CA-1, CA-4 |
| T-US07-23 | `proposeLeRetraitSurUneSoumiseOuEnEtude` : bouton « Retirer » seul | CA-4 |
| T-US07-24 | `neProposeAucuneActionSurUnEtatFinal` : C1, C2, C6 | CA-4 |
| T-US07-25 | `confirmeLAcceptation` : redirection et message | CA-1 |
| T-US07-26 | `confirmeLeRetrait` : redirection et message | CA-4 |
| T-US07-27 | `afficheLeRefusSansPoste` : retour au détail avec message | CA-3 |
| T-US07-28 | `afficheLeRefusDUneActionInterdite` : envoi forcé (accepter C4, retirer C3) → message | CA-4, CA-5 |
| T-US07-29 | `refuseUnAutreEtudiant` : les 3 routes → 403, titre de l'offre non affiché | CA-5 |
| T-US07-30 | `refuseTuteurEtResponsable` : les 3 routes → 403 | CA-5, EF-02 |
| T-US07-31 | `redirigeUnVisiteur` : les 3 routes → connexion | ENF-01 |
| T-US07-32 | `refuseSansJetonCsrf` : 403, rien de modifié | ENF-01 |
| T-US07-33 | `repond404PourUneCandidatureInexistante` | plan §4 |
| T-US07-34 | `DecisionConflitTest.signaleUnConflitDeVersion` : service simulé → message en français | Q-19 |

### Bout en bout : `web/AccepterStageE2ETest`
| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US07-35 | `accepteUnStageDepuisLaConnexion` : liste → « Consulter » → « Accepter » au clavier → « acceptée », l'autre « retirée », offre pourvue en base | CA-1, CA-2, ENF-04 |
| T-US07-36 | `voitLeRefusQuandLOffreEstComplete` : le poste est pris pendant que la page est ouverte → message, toujours « retenue » | CA-3 |

### Architecture
`ArchitectureTest` (T-US01-29 à 34) doit continuer à passer. Aucun nouveau paquet n'est créé.

## 4. Données de test
- **Unitaires :** objets construits en mémoire par chaque test.
- **Statuts « retenue » ou « en étude » :** US-06 n'existe pas encore, les tests les forcent donc avec `ReflectionTestUtils`, comme dans US-05.
- **Intégration :** données de démo, avec annulation après chaque test. T-US07-19 et 20 valident réellement en base et recréent leur contexte (`@DirtiesContext`).
- **Bout en bout :** chaque test crée son étudiant (mot de passe aléatoire) et ses offres.

## 5. Tests de bout en bout
T-US07-35 et 36, sur un port aléatoire. Ils utilisent le Chromium déjà installé (`PLAYWRIGHT_BROWSERS_PATH`), sans téléchargement.

## 6. Non testé automatiquement
- **Clavier sur toutes les pages et rendu visuel :** vérification à la main.
- **Concurrence (T-US07-20) :** il prouve qu'un seul étudiant obtient le poste, mais pas lequel des deux garde-fous a agi (règle métier ou version).
- **Traitement par le tuteur en même temps qu'un retrait :** non testé, US-06 n'existe pas.

La couverture visée est d'au moins 60 % sur le domaine et l'application (JaCoCo).
