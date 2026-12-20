# Plan de tests — US-05 : Candidater à une offre
> Validé le 20/12/2026, avec modifications. Sources : specification.md (critères), sprints/US-05/plan.md, architecture.md, donnees.md.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| P1 | Une candidature « soumise » est créée au nom de l'étudiant | CA-1, EF-06 | domaine, application, web |
| P2 | Une seule candidature par offre | CA-2, invariant | domaine |
| P3 | Au plus 5 candidatures actives, même avec deux envois simultanés | CA-2, Q-6, invariant | domaine, application |
| P4 | Offre publiée et de sa filière seulement | CA-3, RG-03 | application, domaine |
| P5 | Seul un étudiant candidate, et il ne voit que ses candidatures | CA-3, EF-02 | config, application |
| P6 | Aucune candidature après un stage accepté | CA-4, Q-10 | domaine |
| P7 | Lettre non vide, 4000 caractères au plus | EF-06, Q-16 | web, domaine |
| P8 | La création est historisée, avec le changement ou pas du tout | RG-02, Q-14 | application |
| P9 | Interface en français, utilisable au clavier | ENF-04 | web, vues |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | règles de `Candidature.soumettre` | JUnit 5 | aucune |
| Intégration | service, contrôleur, sécurité, transaction | Spring Boot Test, MockMvc, Spring Security Test | H2 en mémoire |
| Bout en bout | parcours « candidater » | Playwright for Java (Chromium) | application démarrée avec les données de démo |
| Architecture | R1 à R6, inchangées (aucun nouveau paquet) | ArchUnit | aucune |

Couverture visée sur `domaine` et `application` : au moins 60 % (ENF-02).

## 3. Liste des tests

### Unitaires — `domaine/CandidatureSoumissionTest`
| ID | Méthode et scénario | Relié à |
|---|---|---|
| T-US05-01 | `creeUneCandidatureSoumise` : offre publiée de sa filière → SOUMISE, à son nom | CA-1 |
| T-US05-02 | `refuseUneOffreNonPubliee` : BROUILLON, SOUMISE, POURVUE → refus | CA-3, RG-03 |
| T-US05-03 | `refuseUneOffreDUneAutreFiliere` : offre publiée d'une autre filière → refus | CA-3, RG-03 |
| T-US05-04 | `refuseUnAuteurNonEtudiant` : tuteur, responsable → refus | CA-3 |
| T-US05-05 | `exigeUneLettre` : absente, vide, espaces → refus | EF-06 |
| T-US05-06 | `limiteLaLettreA4000Caracteres` : 4000 accepté, 4001 refusé | Q-16 |
| T-US05-07 | `refuseUneSecondeCandidatureALaMemeOffre` : quel que soit le statut non accepté → message | CA-2 |
| T-US05-08 | `refuseUneSixiemeCandidatureActive` : 5 actives de statuts mêlés → message | CA-2 |
| T-US05-09 | `ignoreLesCandidaturesInactives` : 4 actives, plus des refusées et retirées → acceptée | Q-6 |
| T-US05-10 | `refuseApresUnStageAccepte` : une candidature ACCEPTEE → message | CA-4 |
| T-US05-11 | `qualifieChaqueStatut` : `estActive()` sur les 6 statuts | Q-6 |
| T-US05-12 | `signaleDAbordLeStageAccepte` : stage accepté et doublon → message du stage accepté | plan §5 |

### Intégration, service — `application/`
| ID | Classe et méthode : scénario | Relié à |
|---|---|---|
| T-US05-13 | `ServiceCandidatureTest.listeLesOffresPublieesDeSaFiliere` : `etu.gi1` → O3, O4, O7 à O10 ; `etu.gind1` → O6 | CA-3, EF-02 |
| T-US05-14 | `ServiceCandidatureTest.enregistreLaCandidatureEtSonHistorique` : `etu.gi2` sur O9 → SOUMISE ; historique (vide) → SOUMISE, auteur et date | CA-1, RG-02 |
| T-US05-15 | `ServiceCandidatureTest.nEcritRienEnCasDeRefus` : `etu.gi2` sur O3 → nombre de candidatures et d'historiques inchangé | CA-2, RG-02 |
| T-US05-16 | `ServiceCandidatureTest.appliqueLaLimiteSurLesDonneesDeDemo` : `etu.gi2`, O9 acceptée puis O10 refusée | CA-2 |
| T-US05-17 | `ServiceCandidatureTest.neListeQueSesCandidatures` : un étudiant ne reçoit que les siennes | EF-02 |
| T-US05-18 | `ServiceCandidatureTest.signaleUneOffreInexistante` : identifiant inconnu → `OffreIntrouvableException` | plan §6 |
| T-US05-19 | `CandidatureAtomiciteTest.annuleLaCandidatureSiLHistoriqueEchoue` : l'écriture de l'historique échoue → aucune candidature | RG-02 |
| T-US05-20 | `CandidatureConcurrenceTest.neDepassePasCinqAvecDeuxEnvoisSimultanes` : `etu.gi2` sur O9 et O10 en parallèle → un seul succès, 5 actives | invariant |

### Intégration, web — `web/CandidatureControllerTest`
| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US05-21 | `afficheLesOffresOuvertes` : titres de sa filière seulement, avec liens | CA-3, EF-02 |
| T-US05-22 | `afficheLOffreAvecLeFormulaire` : libellé lié au champ, bouton, jeton CSRF | CA-1, ENF-04 |
| T-US05-23 | `confirmeLaCandidature` : envoi → redirection vers « Mes candidatures », message | CA-1 |
| T-US05-24 | `afficheMesCandidatures` : les siennes avec leur statut, sans bouton d'action | EF-02 |
| T-US05-25 | `afficheLeRefusDUnDoublon` : retour à l'offre avec message | CA-2 |
| T-US05-26 | `afficheLeRefusDeLaSixieme` : retour à l'offre avec message | CA-2 |
| T-US05-27 | `afficheLeRefusApresUnStageAccepte` : `etu.gi1` sur O4 → message | CA-4 |
| T-US05-28 | `reafficheLeFormulaireSiLaLettreEstInvalide` : vide, espaces, 4001 → message, rien de créé | EF-06, Q-16 |
| T-US05-29 | `compteUnRetourALaLignePourUnCaractere` : 4000 caractères avec CRLF → accepté | Q-16 |
| T-US05-30 | `proposeLesLiensDepuisLAccueil` : liens vers les offres et « Mes candidatures » | plan §3 |

### Intégration, droits — `web/CandidatureAccesTest`
| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US05-31 | `redirigeUnVisiteur` : les 4 routes → connexion, rien de créé | CA-3 |
| T-US05-32 | `refuseTuteurEtResponsable` : les 4 routes → 403 | CA-3, EF-02 |
| T-US05-33 | `refuseUneOffreDUneAutreFiliere` : `etu.gind1` sur O3, `etu.gi1` sur O6, lecture et envoi → 403 | CA-3, RG-03 |
| T-US05-34 | `refuseUneOffreNonPubliee` : O1, O2, O5, lecture et envoi → 403, titre non affiché | CA-3, Q-18 |
| T-US05-35 | `refuseUnEnvoiSansJetonCsrf` : 403, rien de créé | ENF-01 |
| T-US05-36 | `repond404PourUneOffreInexistante` : lecture et envoi → 404 | plan §6 |
| T-US05-37 | `prendLEtudiantDeLaSession` : un paramètre désignant un autre étudiant est ignoré | EF-02, ENF-01 |

### Bout en bout — `web/CandidaterE2ETest`
| ID | Méthode : scénario | Relié à |
|---|---|---|
| T-US05-38 | `candidateDepuisLaConnexion` : connexion → offres → offre → lettre → envoi au clavier → la candidature « soumise » est dans « Mes candidatures » | CA-1, ENF-04 |
| T-US05-39 | `voitLeRefusDUneSecondeCandidature` : même offre envoyée deux fois → message | CA-2 |

## 4. Données de test
- **Unitaires :** chaque test construit sa filière, son utilisateur, ses offres et ses candidatures en mémoire.
- **Intégration :** données de démonstration, avec annulation de la transaction après chaque test. T-US05-19 n'écrit rien et T-US05-20 recrée son contexte après exécution.
- **Bout en bout :** chaque test crée son propre étudiant GI, avec un identifiant unique et un mot de passe aléatoire haché. Aucun mot de passe n'est écrit dans le code.

## 5. Tests de bout en bout
T-US05-38 et T-US05-39, sur un port aléatoire, avec une base H2 en mémoire. Ils s'exécutent aussi avec la commande de tous les tests.

**Navigateur :** Chromium de Playwright, pour que toute l'équipe puisse lancer les tests sous Windows, WSL ou Linux. Il est téléchargé une seule fois par poste, dans le cache utilisateur de Playwright, hors du dépôt. Aucun binaire n'est versionné. Les tests désactivent le téléchargement automatique (qui prendrait aussi Firefox et WebKit).

**README** (mis à jour à l'étape des tests, après vérification des commandes) :
- installation du navigateur : `.\mvnw.cmd org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=com.microsoft.playwright.CLI" "-Dexec.args=install chromium" "-Dexec.classpathScope=test"` ; sous Linux ou WSL, `install --with-deps chromium` installe aussi les bibliothèques système (droits administrateur) ;
- tests de bout en bout : `.\mvnw.cmd test "-Dtest=*E2ETest"`.

`exec-maven-plugin` est appelé en ligne de commande seulement ; il n'est pas ajouté à `pom.xml`.

## 6. Non testé automatiquement
- **Navigation au clavier sur toutes les pages (ENF-04) :** T-US05-38 ne couvre que l'envoi ; une vérification manuelle avec Tab reste à faire.
- **Rendu visuel :** vérification manuelle.
- **Offre pourvue entre l'affichage et l'envoi :** pas de test de ce moment précis ; T-US05-34 vérifie le 403 à l'envoi sur une offre déjà pourvue.
- **Transitions interdites et postes attribués :** US-05 ne fait que créer une candidature SOUMISE et ne modifie ni offre ni poste.
- **Limite de T-US05-20 :** il prouve que la limite tient avec le verrou, mais sans le verrou il pourrait passer par chance. **À noter aussi dans le bilan.**
