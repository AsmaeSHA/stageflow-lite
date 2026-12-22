# Journal des validations — approche B

Une ligne par décision du binôme (plan ou résultat). Format de l'annexe D.3.
Type : `plan` ou `résultat`. Décision : `VALIDÉ`, `VALIDÉ AVEC MODIFICATIONS`, `ACCEPTÉ`, `À REPRENDRE`.
Par : initiales de la personne qui a pris la décision (AS, HA, IK, CH).

| Date | Étape | Type | Objet | Décision | Défauts ou modifications | Par |
|---|---|---|---|---|---|---|
| 18/12 | projet.md | plan | Plan de rédaction de projet.md | VALIDÉ AVEC MODIFICATIONS | H2 mémoire pour test ; retrait dépendance bcrypt séparée ; DataInitializer BCrypt (ENF-01) ; cohérence Q-1..Q-4 et couches web/application/domaine/persistance ; vérification modèle fcc-claude | CH |
| 18/12 | projet.md | résultat | Rédaction de projet.md | ACCEPTÉ | — | CH |
| 18/12 | specification.md | plan | Plan de rédaction de specification.md | VALIDÉ AVEC MODIFICATIONS | Retrait statut brouillon sur candidature et ajout RETENUE dans actives ; US-08 dépend aussi de US-07 ; matrice RG-01/RG-02/EF-02 ; retrait/recandidature ; numérotation Q-5..Q-8 | CH |
| 18/12 | specification.md | résultat | Rédaction de specification.md | ACCEPTÉ | — | CH |
| 18/12 | donnees.md | plan | Plan de rédaction de donnees.md | VALIDÉ AVEC MODIFICATIONS | Ajout statut ACCEPTEE (EF-08/EF-10) ; Offre.motifRefus et postesAttribues ; correction EF-06 au lieu de EF-03/06 | CH |
| 18/12 | donnees.md | résultat | Rédaction de donnees.md | ACCEPTÉ | — | CH |
| 18/12 | architecture.md | plan | Plan de rédaction de architecture.md | VALIDÉ AVEC MODIFICATIONS | Règle ArchUnit pour config (aucune couche ne dépend de config) ; accès refusé → HTTP 403 (EF-02) ; alignement RG-02 avec donnees.md | CH |
| 18/12 | architecture.md | résultat | Rédaction de architecture.md | ACCEPTÉ | — | CH |
| 19/12 | Documents B | résultat | Documents rédigés avec FCC / openrouter/free (projet, specification, donnees, architecture) | À REPRENDRE | Modèle différent de l'approche A (modèle aléatoire) : documents retirés, régénération avec Claude Sonnet 5.5 | AS |
| 20/12 | projet.md | plan | Plan de rédaction de projet.md | VALIDÉ AVEC MODIFICATIONS | Mots de passe démo en empreintes BCrypt + Q-5 ; jeton Sonar non passé en paramètre ; clés SonarQube Cloud ; versions de Claude Code, effort et rôles | CH |
| 20/12 | projet.md | résultat | Rédaction de projet.md | ACCEPTÉ | Convention de nommage E2ETest ajoutée par l'agent, signalée et acceptée | CH |
| 20/12 | specification.md | plan | Plan de rédaction de specification.md | VALIDÉ AVEC MODIFICATIONS | Dépendances sur US-01 seulement (sprints en parallèle) ; US-07 acceptation refusée sans poste libre (Q-9) ; US-05 étudiant placé ne candidate plus (Q-10) ; contradiction RG-01/EF-04 signalée (Q-12) ; Q-6 à Q-12 reportées dans projet.md | IK |
| 20/12 | specification.md | résultat | Rédaction de specification.md (PR #2) | ACCEPTÉ | — | IK |
| 20/12 | donnees.md | plan | Plan de rédaction de donnees.md | VALIDÉ AVEC MODIFICATIONS | Mots de passe démo en empreintes BCrypt + liste des comptes ; création historisée (Q-14, RG-02) | IK |
| 20/12 | donnees.md | résultat | Rédaction de donnees.md | À REPRENDRE | Données de démo ne permettant pas de vérifier la limite de 5 candidatures actives (EF-06) | IK |
| 20/12 | donnees.md | plan | Plan de correction des données de démo (O7 à O10, C8, C9) | VALIDÉ | — | IK |
| 20/12 | donnees.md | résultat | Correction des données de démo | ACCEPTÉ | — | IK |
| 20/12 | architecture.md | plan | Plan de rédaction de architecture.md | VALIDÉ AVEC MODIFICATIONS | Ordre tests puis code conformément à AGENTS.md ; rappel du package ma.ensa.stageflow ; règle ArchUnit pour config et absence de cycles ; Offre.version uniquement si présent dans donnees.md ; Playwright limité aux deux parcours principaux ; Q-18 à Q-20 dans « Décisions d'architecture », sans modifier projet.md | CH |
| 20/12 | architecture.md | résultat | Rédaction de architecture.md | ACCEPTÉ | Les 5 modifications demandées sont appliquées et vérifiées avec la checklist ; 4 couches conformes ; 6 règles de dépendance liées à des tests ArchUnit ; droits vérifiés côté serveur ; aucun secret ni nouvelle dépendance. Remarque sans blocage : R6 recoupe partiellement R1, R3 et R4. | CH |
| 20/12 | US-01 plan.md | plan | Plan d'implémentation de l'US-01 | VALIDÉ AVEC MODIFICATIONS | Aucun chemin JDK absolu dans un fichier versionné ; session technique CSRF acceptée ; versions figées seulement dans « Pile technique et versions » ; Spring Boot 3.5.16 conservé avec remarque sur la fin du support ; retirer d'abord le CSS si dépassement | IK |
| 20/12 | US-01 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | IK |
| 20/12 | US-01 plan-tests.md | plan | Plan de tests de l'US-01 | VALIDÉ AVEC MODIFICATIONS | Test 20 conservé, avec une ligne stable dans le README et un message d'échec clair | IK |
| 20/12 | US-01 plan-tests.md | résultat | Rédaction du plan de tests (34 tests) | ACCEPTÉ | — | IK |
| 20/12 | US-01 tests | résultat | Écriture des tests de l'US-01 (34 tests) | ACCEPTÉ | Tests 14 et 15 : UserDetailsService au lieu de @WithUserDetails, même critère. Remarque sans blocage : plan-tests.md §4 à mettre à jour | IK |
| 20/12 | US-01 code | plan | Plan d'écriture du code de l'US-01 | VALIDÉ AVEC MODIFICATIONS | Pas de conflit d'id après les données de démo ; /acces-refuse affiché aussi après un POST refusé ; plan-tests.md §4 mis à jour | IK |
| 20/12 | US-01 tests | plan | Plan d'écriture des tests (3a) + socle Maven | VALIDÉ | — | IK |
| 20/12 | US-01 code | résultat | Code de l'US-01 | À REPRENDRE | La racine « / » affiche une page d'erreur au lieu de rediriger (connexion ou accueil du rôle) | IK |
| 20/12 | US-01 code | plan | Plan de correction de la racine « / » (tests 35-36) | VALIDÉ | — | IK |
| 20/12 | US-01 code | résultat | Correction de la racine « / » | ACCEPTÉ | — | IK |
| 20/12 | US-01 | — | PR #5 fusionnée par erreur (12:38), annulée par PR #6 (12:42), remplacée par la PR #7 | — | — | IK |
| 20/12 | US-01 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | IK |
| 20/12 | US-01 exécution | résultat | Exécution de tous les tests : 51/51, R1-R6 au vert, couverture 89,2 % | ACCEPTÉ | — | IK |
| 20/12 | US-01 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #7 (étape 5) | VALIDÉ | — | IK |
| 20/12 | US-01 Sonar | résultat | Analyse de la PR #7 : quality gate en échec (1 vulnérabilité mineure java:S3752) | ACCEPTÉ | Compte rendu exact ; 3 échecs réseau avant l'analyse | IK |
| 20/12 | US-01 Sonar | plan | Plan de correction java:S3752 (test 37, GET + POST) | VALIDÉ | — | IK |
| 20/12 | US-01 Sonar | résultat | Nouvelle analyse de la PR #7 : quality gate Passed, 0 problème | ACCEPTÉ | — | IK |
| 20/12 | US-01 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Durée et compteurs /usage ajoutés ; clavier vérifié ; échecs réseau Sonar ajoutés aux écarts | IK |
| 20/12 | US-01 bilan | résultat | Bilan du sprint (bilan.md) | ACCEPTÉ | Durée : 2 h 19 dans le bilan, 2 h 22 réelles (sans blocage) | IK |
| 20/12 | US-02 | plan | Plan d'implémentation US-02 | VALIDÉ AVEC MODIFICATIONS | RegleMetierException au lieu de TransitionInterditeException ; AccessDeniedException au lieu de AccesInterditException ; OffreIntrouvableException ; GestionErreurs sans AccessDeniedException ni Exception ; ajouts seulement dans les fichiers partagés avec US-03 | CH |
| 20/12 | US-02 | résultat | sprints/US-02/plan.md | ACCEPTÉ | — | CH |
| 20/12 | US-02 | plan | Plan de tests US-02 | VALIDÉ AVEC MODIFICATIONS | T-19 : RegleMetierException ; T-27/28 : 200 avec message ; T-33 : 404 ; couverture ≥ 60 % sur domaine et application | CH |
| 20/12 | US-02 | résultat | sprints/US-02/plan-tests.md | ACCEPTÉ | — | CH |
| 20/12 | US-02 | plan | Plan d'écriture des tests US-02 | VALIDÉ AVEC MODIFICATIONS | Signatures alignées sur ServiceValidationOffre ; FiliereVue accepté ; exceptions et constructeur de HistoriqueStatut repris d'US-03 | CH |
| 20/12 | US-02 | résultat | Tests US-02 (3 classes, 35 tests) | À REPRENDRE | Tests non exécutés : échec Maven (certificat TLS de l'antivirus) ; relancer .\mvnw.cmd test sans modifier pom.xml | CH |
| 20/12 | US-02 | plan | Plan de reprise des tests US-02 | VALIDÉ | Relancer .\mvnw.cmd test après remplissage du dépôt Maven local | CH |
| 20/12 | US-02 | résultat | Tests US-02 (exécution) | ACCEPTÉ | Échec de compilation attendu (25 symboles manquants) avant le code | CH |
| 20/12 | US-02 | plan | Plan du code US-02 | VALIDÉ AVEC MODIFICATIONS | Écarts acceptés (pas de GestionErreurs, FiliereVue, /tuteur/offres/nouvelle) ; vérifier les identifiants O1 à O9 | CH |
| 20/12 | US-02 | résultat | Code US-02 | À REPRENDRE | 4 échecs de T-US02-23 dus au test (paramètre ajouté au lieu de remplacé) ; correction du seul test T-23 autorisée | CH |
| 20/12 | US-02 | plan | Plan de correction de T-US02-23 | VALIDÉ | Correction limitée au test T-23, sans changer scénario ni assertion | CH |
| 20/12 | US-02 | résultat | Code US-02 + correction T-23 | ACCEPTÉ | 138 tests réussis, ArchitectureTest 6/6 | CH |
| 20/12 | US-02 | plan | Plan d'exécution des tests US-02 (verify, JaCoCo, ArchUnit) | VALIDÉ | — | CH |
| 20/12 | US-02 | résultat | Exécution des tests US-02 | ACCEPTÉ | 138 tests réussis (92 d'US-02 et ArchUnit, 46 d'US-01), ArchitectureTest 6/6, couverture domaine + application 98 % | CH |
| 20/12 | US-02 | résultat | Fusion de main (US-03) dans us-02 | ACCEPTÉ | Conflits OffreRepository (2 méthodes conservées) et style.css (version US-02, qui inclut les règles d'US-03) résolus à la main ; 174 tests réussis | CH |
| 20/12 | US-02 | plan | Plan d'analyse SonarQube US-02 (PR #9) | VALIDÉ | Numéro de PR fourni : 9 | CH |
| 20/12 | US-02 | résultat | Analyse SonarQube US-02 (PR #9) | À REPRENDRE | 174 tests réussis, mais analyse refusée (« Not authorized ») : permission Execute Analysis manquante pour le compte de Hasnae | CH |
| 20/12 | US-02 | résultat | Analyse SonarQube US-02 (PR #9) | ACCEPTÉ | Quality gate Passed ; 0 bug, 0 vulnérabilité, 0 code smell, couverture 95,7 %, duplication 0 % ; analyse relancée avec skipJreProvisioning (antivirus du poste) | CH |
| 20/12 | US-02 | plan | Plan du bilan US-02 | VALIDÉ AVEC MODIFICATIONS | Pilote HA, validatrice CH ; durée, messages, requêtes et coût fournis ; défauts interceptés ajoutés ; 92 tests au lieu de 106 | CH |
| 20/12 | US-02 | résultat | sprints/US-02/bilan.md | ACCEPTÉ | — | CH |
| 20/12 | US-02 | résultat | Fusion de main (US-05) dans us-02 | ACCEPTÉ | Conflit style.css résolu à la main ; 231/232 tests, seul CandidaterE2ETest non exécuté (navigateur Playwright absent sur le poste de HA) | CH |
| 20/12 | US-03 plan.md | plan | Plan d'implémentation de l'US-03 | VALIDÉ AVEC MODIFICATIONS | Record OffreAValider accepté ; détail d'une offre non soumise en lecture seule, autre filière en 403 ; RegleMetierException commune avec US-02 | IK |
| 20/12 | US-03 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | IK |
| 20/12 | US-03 plan-tests.md | plan | Plan de tests de l'US-03 | VALIDÉ AVEC MODIFICATIONS | Précision T-US03-19 (CRLF = 1 caractère) acceptée, notée comme écart au plan | IK |
| 20/12 | US-03 plan-tests.md | résultat | Rédaction du plan de tests (27 tests) | ACCEPTÉ | — | IK |
| 20/12 | US-03 tests | plan | Plan d'écriture des tests (3a, 27 tests) | VALIDÉ | — | IK |
| 20/12 | US-03 tests | résultat | Écriture des tests de l'US-03 (27 tests) | ACCEPTÉ | Échec de compilation attendu (16 symboles manquants, tous de l'US-03) | IK |
| 20/12 | US-03 code | plan | Plan d'écriture du code de l'US-03 | VALIDÉ AVEC MODIFICATIONS | @GetMapping/@PostMapping seulement (S3752) ; 404 dans le contrôleur, sans @ControllerAdvice ; essai réel ; HistoriqueStatut sans setter | IK |
| 20/12 | US-03 code | résultat | Code de l'US-03 (88 exécutions réussies) | ACCEPTÉ | Violation web → Offre corrigée par l'agent, non détectée par ArchUnit (remarque pour le bilan) ; essai agent sur base en mémoire | IK |
| 20/12 | US-03 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | IK |
| 20/12 | US-03 exécution | résultat | Exécution de tous les tests : 88/88, R1-R6 au vert, couverture 96,7 % | ACCEPTÉ | — | IK |
| 20/12 | US-03 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #8 (étape 5) | VALIDÉ | — | IK |
| 20/12 | US-03 Sonar | résultat | Analyse de la PR #8 : quality gate Passed dès la première analyse, 0 problème | ACCEPTÉ | — | IK |
| 20/12 | US-03 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Durée et compteurs /usage ajoutés ; clavier vérifié par AS ; trou d'ArchUnit (web → Offre) ajouté pour la suite | IK |
| 20/12 | US-03 bilan | résultat | Bilan du sprint (bilan.md) | ACCEPTÉ | — | IK |
| 20/12 | US-04 | plan | Plan d'implémentation US-04 | VALIDÉ AVEC MODIFICATIONS | listerOffres(identifiant) conservée ; mot-clé sur titre et description ; casse sans accents ; troncature 150/100 ; chaîne contiguë ; tests de lecture pour CA-3 | IK |
| 20/12 | US-04 | résultat | sprints/US-04/plan.md | ACCEPTÉ | — | IK |
| 20/12 | US-04 | plan | Plan de tests US-04 | VALIDÉ AVEC MODIFICATIONS | Noms de méthodes en ASCII (accent dans T-15, caractère invisible dans T-31) | IK |
| 20/12 | US-04 | résultat | sprints/US-04/plan-tests.md | ACCEPTÉ | — | IK |
| 20/12 | US-04 | plan | Plan d'écriture des tests US-04 (3a) | VALIDÉ | — | IK |
| 20/12 | US-04 | résultat | Tests US-04 (3a) | ACCEPTÉ | 4 erreurs de compilation attendues avant le code | IK |
| 20/12 | US-04 | plan | Plan du code US-04 (3b) | VALIDÉ AVEC MODIFICATIONS | Échec Playwright connu sur le poste, ne pas installer | IK |
| 20/12 | US-04 | résultat | Code US-04 (3b) | ACCEPTÉ | 41/41 pour la story, 272/273 pour le projet (Playwright absent du poste), ArchUnit 6/6 | IK |
| 20/12 | US-04 | plan | Plan d'exécution des tests US-04 | VALIDÉ AVEC MODIFICATIONS | Une seule exécution verify avec maven.test.failure.ignore (échec Playwright connu) | IK |
| 20/12 | US-04 | résultat | Exécution des tests US-04 | ACCEPTÉ | 272/273 (Playwright absent), ArchUnit 6/6, couverture 98,8 % ; parcours « candidater » et recherche vérifiés à la main (etu.gi1 refusé car déjà placé : Q-10 ; candidature d'etu.gi2 créée) | IK |
| 20/12 | US-04 | plan | Plan d'analyse SonarQube US-04 (PR #11) | VALIDÉ | Option maven.test.failure.ignore acceptée (échec Playwright connu) | IK |
| 20/12 | US-04 | résultat | Analyse SonarQube US-04 (PR #11) | ACCEPTÉ | Quality gate Passed ; couverture nouveau code 100 % ; 0 problème | IK |
| 20/12 | US-04 | plan | Plan du bilan US-04 | VALIDÉ AVEC MODIFICATIONS | Pilote, validatrice, durée, messages, requêtes, coût fournis ; vérification manuelle ajoutée | IK |
| 20/12 | US-04 | résultat | sprints/US-04/bilan.md | ACCEPTÉ | — | IK |
| 20/12 | US-05 plan.md | plan | Plan d'implémentation de l'US-05 | VALIDÉ AVEC MODIFICATIONS | Liste minimale des offres (complétée par US-04) ; « Mes candidatures » en lecture seule ; 403 (Q-18) ; Playwright « candidater » obligatoire ; réconciliation par la branche fusionnée en second | IK |
| 20/12 | US-05 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | IK |
| 20/12 | US-05 plan-tests.md | plan | Plan de tests de l'US-05 | VALIDÉ AVEC MODIFICATIONS | Chromium de Playwright au lieu d'Edge (portable, y compris WSL), hors du dépôt ; commandes dans le README ; limite du T-20 notée | IK |
| 20/12 | US-05 plan-tests.md | résultat | Rédaction du plan de tests (39 tests) | ACCEPTÉ | — | IK |
| 20/12 | US-05 tests | plan | Plan d'écriture des tests (3a, 39 tests) | VALIDÉ | — | IK |
| 20/12 | US-05 tests | résultat | Écriture des tests de l'US-05 (39 tests) | ACCEPTÉ | Échec de compilation attendu (28 symboles, tous de l'US-05) ; Chromium non installé (disque C: plein), bout en bout non vérifiés, installation sur D: en 3b | IK |
| 20/12 | US-05 code | plan | Plan d'écriture du code de l'US-05 | VALIDÉ AVEC MODIFICATIONS | @GetMapping/@PostMapping seulement (S3752) ; 404 dans le contrôleur, sans @ControllerAdvice ; aucune entité du domaine dans web ; essai réel | IK |
| 20/12 | US-05 code | résultat | Code de l'US-05 (147 exécutions réussies, dont 2 de bout en bout) | ACCEPTÉ | Clavier vérifié par AS ; bout en bout vérifiés sur le poste de la pilote | IK |
| 20/12 | US-05 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | IK |
| 20/12 | US-05 exécution | résultat | Exécution de tous les tests : 147/147, R1-R6 au vert, couverture 96,9 % | ACCEPTÉ | CandidatureDeposee à 70 % (sans blocage) | IK |
| 20/12 | US-05 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #10 (étape 5) | VALIDÉ | — | IK |
| 20/12 | US-05 Sonar | résultat | Analyse de la PR #10 : quality gate Passed dès la première analyse, 0 problème | ACCEPTÉ | — | IK |
| 20/12 | US-05 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Durée et compteurs /usage ajoutés ; clavier vérifié par AS ; effet de bord Playwright et dossier temporaire ajoutés aux écarts | IK |
| 20/12 | US-05 bilan | résultat | Bilan du sprint (bilan.md) | À REPRENDRE | Compteurs /usage de fin, coût et temps de calcul manquants (oubli de la pilote) | IK |
| 20/12 | US-05 bilan | plan | Plan de correction du bilan (section « Temps et coût ») | VALIDÉ | — | IK |
| 20/12 | US-05 bilan | résultat | Bilan du sprint corrigé | ACCEPTÉ | — | IK |
| 20/12 | US-06 | plan | Plan d'implémentation US-06 | VALIDÉ AVEC MODIFICATIONS | Pas de verrou (risque noté) ; réutiliser l'exception 404 d'US-07 ; @GetMapping/@PostMapping ; 404 dans le contrôleur ; pas d'entité du domaine dans web ; essai réel | CH |
| 20/12 | US-06 | résultat | sprints/US-06/plan.md | ACCEPTÉ | — | CH |
| 20/12 | US-06 | Plan de tests | HA | VALIDÉ AVEC MODIFICATIONS (liste T-20 alignée sur T-08, 2 points tranchés, noms ASCII) | CH | ACCEPTÉ |
| 20/12 | US-06 | Tests (3a) | HA | VALIDÉ AVEC MODIFICATIONS (CandidatureRecue dans application, types simples) | CH | ACCEPTÉ |
| 20/12 | US-06 | Code (3b) | HA | VALIDÉ (écarts acceptés : libellés, tri historique, pas de verrou) | CH | ACCEPTÉ |
| 20/12 | US-06 | Exécution (4) | HA | VALIDÉ (essai complémentaire C4 ajouté) | CH | ACCEPTÉ |
| 20/12 | US-06 | SonarQube (5) | HA | VALIDÉ AVEC MODIFICATIONS (numéro de PR, option TLS Windows-ROOT) | CH | ACCEPTÉ |
| 20/12 | US-06 | Bilan (6) | HA | VALIDÉ (réponses : initiales, heures, messages, usage) | CH | ACCEPTÉ |
| 20/12 | US-07 plan.md | plan | Plan d'implémentation de l'US-07 | VALIDÉ AVEC MODIFICATIONS | CA-2 et CA-3 par tests automatisés seulement ; page de détail, liste sans bouton (T-US05-24 inchangé) ; nom ServiceCandidature conservé ; absence de verrou sur Candidature signalée pour US-06 ; Playwright « accepter un stage » obligatoire | CH |
| 20/12 | US-07 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | CH |
| 20/12 | US-07 plan-tests.md | plan | Plan de tests de l'US-07 | VALIDÉ AVEC MODIFICATIONS | Caractère invisible (U+200B) dans le nom du T-US07-24, à supprimer | CH |
| 20/12 | US-07 plan-tests.md | résultat | Rédaction du plan de tests (36 tests) | ACCEPTÉ | — | CH |
| 20/12 | US-07 tests | plan | Plan d'écriture des tests (3a, 36 tests) | VALIDÉ | — | CH |
| 20/12 | US-07 tests | résultat | Écriture des tests de l'US-07 (36 tests) | À REPRENDRE | T-US07-24 interdisait tout bouton, y compris « Se déconnecter » ; à limiter aux actions Accepter et Retirer | CH |
| 20/12 | US-07 tests | plan | Plan de correction du T-US07-24 | VALIDÉ AVEC MODIFICATIONS | Seules les actions Accepter et Retirer sont vérifiées ; pas d'exigence sur « Se déconnecter » | CH |
| 20/12 | US-07 tests | résultat | Tests de l'US-07 corrigés (T-US07-24) | ACCEPTÉ | Échec de compilation attendu (éléments de l'US-07 seulement) | CH |
| 20/12 | US-07 code | plan | Plan d'écriture du code de l'US-07 | VALIDÉ AVEC MODIFICATIONS | @GetMapping/@PostMapping (S3752) ; 404 dans le contrôleur, sans @ControllerAdvice ; aucune entité du domaine dans web ; écart estRetirable() accepté ; essai réel ; recherche de caractères invisibles | CH |
| 20/12 | US-07 code | résultat | Code de l'US-07 (323 exécutions réussies) | ACCEPTÉ | Écarts : estRetirable() dans StatutCandidature, idOffre conservé dans CandidatureDeposee ; clavier vérifié par AS | CH |
| 20/12 | US-07 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | CH |
| 20/12 | US-07 exécution | résultat | Exécution de tous les tests : 323/323, R1-R6 au vert, couverture 100 % des lignes | ACCEPTÉ | — | CH |
| 20/12 | US-07 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #12 (étape 5) | VALIDÉ | — | CH |
| 20/12 | US-07 Sonar | résultat | Analyse de la PR #12 : quality gate Passed dès la première analyse, 0 problème, couverture 100 % | ACCEPTÉ | — | CH |
| 20/12 | US-07 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Pilote et validatrice, durée et compteurs /usage ajoutés ; vérification au clavier précisée | CH |
| 20/12 | US-07 bilan | résultat | Bilan du sprint (bilan.md) | ACCEPTÉ | — | CH |
| 20/12 | US-08 | Plan d'implémentation | HA | VALIDÉ AVEC MODIFICATIONS (points ouverts tranchés, numérateur du taux, leçons Sonar/404, essai réel) | CH | ACCEPTÉ |
| 20/12 | US-08 | Plan de tests | HA | VALIDÉ AVEC MODIFICATIONS (points A-B-C tranchés, nom T-26 en ASCII, T-09 précisé, comptage 26) | CH | ACCEPTÉ |
| 20/12 | US-08 | Tests (3a) | HA | VALIDÉ AVEC MODIFICATIONS (exécution sous PowerShell) | CH | ACCEPTÉ |
| 20/12 | US-08 | Code (3b) | HA | VALIDÉ AVEC MODIFICATIONS (format « 33,3 % », suite complète, contrôle du rôle accepté) | CH | ACCEPTÉ |
| 20/12 | US-08 | Exécution (4) | HA | VALIDÉ | CH | ACCEPTÉ |
| 20/12 | US-08 | SonarQube (5) | HA | VALIDÉ AVEC MODIFICATIONS (numéro de PR corrigé, commande sur une ligne) | CH | ACCEPTÉ |
| 20/12 | US-08 | Bilan (6) | HA | VALIDÉ AVEC MODIFICATIONS (libellé « Numérateur du taux ») | CH | ACCEPTÉ |
| 22/12 | US-09 documents | plan | Plan de mise à jour de projet.md, specification.md et donnees.md (DC-01) | VALIDÉ AVEC MODIFICATIONS | Texte du client repris mot pour mot ; date du jour par horloge injectable (Clock) ; accès direct à une offre expirée : même page 403 que Q-18 | CH |
| 22/12 | US-09 documents | résultat | Rédaction de la demande de changement dans les 3 documents | ACCEPTÉ | — | CH |
| 22/12 | US-09 plan.md | plan | Plan d'implémentation de l'US-09 | VALIDÉ AVEC MODIFICATIONS | Anciennes signatures creer/modifier déléguant aux nouvelles ; @ExceptionHandler limité à DateLimiteDepasseeException ; un seul Clock figé dans les tests ; pas de date affichée à l'étudiant | CH |
| 22/12 | US-09 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | CH |
| 22/12 | US-09 plan-tests.md | plan | Plan de tests de l'US-09 | VALIDÉ AVEC MODIFICATIONS | T-US09-24 vérifie aussi les dates d'O9 et O10 (écart de 30 jours) ; HorlogeFigee importée seulement par les tests d'US-09 | CH |
| 22/12 | US-09 plan-tests.md | résultat | Rédaction du plan de tests (24 tests) | ACCEPTÉ | — | CH |
| 22/12 | US-09 tests | plan | Plan d'écriture des tests (3a, 24 tests) | VALIDÉ AVEC MODIFICATIONS | Utilitaire OffresDeTest accepté, écart à noter au bilan ; HorlogeFigee en @TestConfiguration de premier niveau, importée seulement par les tests d'US-09 | CH |
| 22/12 | US-09 tests | résultat | Écriture des tests de l'US-09 (24 tests) | ACCEPTÉ | Échec de compilation attendu (éléments de l'US-09 seulement) | CH |
| 22/12 | US-09 code | plan | Plan d'écriture du code de l'US-09 | VALIDÉ AVEC MODIFICATIONS | Logique de creer/modifier dans des méthodes privées (pas d'appel interne @Transactional) ; tests avec JDK 21 et PLAYWRIGHT_BROWSERS_PATH ; @GetMapping/@PostMapping, 404 dans le contrôleur, aucune entité dans web, essai réel, caractères invisibles | CH |
| 22/12 | US-09 code | résultat | Code de l'US-09 (essai réel 14/14) | À REPRENDRE | T-US09-22 en échec : assertion de modèle impossible sur un refus transféré par Spring Security (faute du test) ; remplacer la ligne par « aucun ModelAndView », sans la supprimer | CH |
| 22/12 | US-09 code | plan | Plan de correction du T-US09-22 (une ligne, suite complète relancée) | VALIDÉ | — | CH |
| 22/12 | US-09 code | résultat | Correction du T-US09-22 (432 exécutions réussies) | ACCEPTÉ | Écarts au bilan : OffresDeTest, T-US09-22 corrigé après le code, lettre perdue après la date | CH |
| 22/12 | US-09 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | CH |
| 22/12 | US-09 exécution | résultat | Exécution de tous les tests : 432/432, R1-R6 au vert, couverture 99,8 % des lignes | ACCEPTÉ | OffreController à 82,6 % des lignes (sans blocage) | CH |
| 22/12 | US-09 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #15 (étape 5) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | résultat | Analyse de la PR #15 : quality gate Passed, 1 code smell Blocker (java:S2187 sur OffresDeTest) | À REPRENDRE | Utilitaire de test pris pour une classe de tests vide ; renommer en FabriqueOffres | CH |
| 22/12 | US-09 Sonar | plan | Plan de correction java:S2187 (renommage en FabriqueOffres, 4 fichiers de test) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | résultat | Correction java:S2187 (renommage en FabriqueOffres, 432 tests réussis) | ACCEPTÉ | — | CH |
| 22/12 | US-09 Sonar | plan | Relance de l'analyse avec le dossier temporaire sur D: (disque C: plein, 2 tests de bout en bout non démarrés) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | résultat | Nouvelle analyse de la PR #15 : quality gate Passed, 0 problème, couverture 100 % | ACCEPTÉ | Première relance échouée (disque C: plein), refaite avec TEMP sur D: | CH |
| 22/12 | US-09 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Heure de fin et durée ajoutées ; requêtes « non mesuré » ; lignes de validations.md et AI_LOG.md ajoutées sur main après la fusion | CH |
| 22/12 | US-09 bilan | résultat | Bilan du sprint (bilan.md) | ACCEPTÉ | — | CH |
| 22/12 | US-09 documents | résultat | Rédaction de la demande de changement dans les 3 documents | ACCEPTÉ | — | CH |
| 22/12 | US-09 plan.md | plan | Plan d'implémentation de l'US-09 | VALIDÉ AVEC MODIFICATIONS | Anciennes signatures creer/modifier déléguant aux nouvelles ; @ExceptionHandler limité à DateLimiteDepasseeException ; un seul Clock figé dans les tests ; pas de date affichée à l'étudiant | CH |
| 22/12 | US-09 plan.md | résultat | Rédaction du plan d'implémentation | ACCEPTÉ | — | CH |
| 22/12 | US-09 plan-tests.md | plan | Plan de tests de l'US-09 | VALIDÉ AVEC MODIFICATIONS | T-US09-24 vérifie aussi les dates d'O9 et O10 (écart de 30 jours) ; HorlogeFigee importée seulement par les tests d'US-09 | CH |
| 22/12 | US-09 plan-tests.md | résultat | Rédaction du plan de tests (24 tests) | ACCEPTÉ | — | CH |
| 22/12 | US-09 tests | plan | Plan d'écriture des tests (3a, 24 tests) | VALIDÉ AVEC MODIFICATIONS | Utilitaire OffresDeTest accepté, écart à noter au bilan ; HorlogeFigee en @TestConfiguration de premier niveau, importée seulement par les tests d'US-09 | CH |
| 22/12 | US-09 tests | plan | Plan d'écriture des tests (3a, 24 tests) | VALIDÉ AVEC MODIFICATIONS | Utilitaire OffresDeTest accepté, écart à noter au bilan ; HorlogeFigee en @TestConfiguration de premier niveau, importée seulement par les tests d'US-09 | CH |
| 22/12 | US-09 tests | résultat | Écriture des tests de l'US-09 (24 tests) | ACCEPTÉ | Échec de compilation attendu (éléments de l'US-09 seulement) | CH |
| 22/12 | US-09 code | plan | Plan d'écriture du code de l'US-09 | VALIDÉ AVEC MODIFICATIONS | Logique de creer/modifier dans des méthodes privées (pas d'appel interne @Transactional) ; tests avec JDK 21 et PLAYWRIGHT_BROWSERS_PATH ; @GetMapping/@PostMapping, 404 dans le contrôleur, aucune entité dans web, essai réel, caractères invisibles | CH |
| 22/12 | US-09 code | résultat | Code de l'US-09 (essai réel 14/14) | À REPRENDRE | T-US09-22 en échec : assertion de modèle impossible sur un refus transféré par Spring Security (faute du test) ; remplacer la ligne par « aucun ModelAndView », sans la supprimer | CH |
| 22/12 | US-09 code | plan | Plan de correction du T-US09-22 (une ligne, suite complète relancée) | VALIDÉ | — | CH |
| 22/12 | US-09 code | résultat | Correction du T-US09-22 (432 exécutions réussies) | ACCEPTÉ | Écarts au bilan : OffresDeTest, T-US09-22 corrigé après le code, lettre perdue après la date | CH |
| 22/12 | US-09 exécution | plan | Plan d'exécution de tous les tests et de la couverture (étape 4) | VALIDÉ | — | CH |
Étape 4 — exécution de tous les tests
Plan : VALIDÉ — clean verify avec JDK 21 et PLAYWRIGHT_BROWSERS_PATH.
Résultat : ACCEPTÉ — 432/432 tests (132 unitaires, 290 intégration, 4 bout en bout, 6 ArchUnit), R1 à R6 au vert ; couverture domaine + application : 99,8 % des lignes, 97,2 % des branches. Remarque sans blocage : OffreController à 82,6 % des lignes, à suivre dans SonarQube.
| 22/12 | US-09 Sonar | plan | Plan d'analyse SonarQube Cloud de la PR #15 (étape 5) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | résultat | Analyse de la PR #15 : quality gate Passed, 1 code smell Blocker (java:S2187 sur OffresDeTest) | À REPRENDRE | Utilitaire de test pris pour une classe de tests vide ; renommer en FabriqueOffres | CH |
| 22/12 | US-09 Sonar | plan | Plan de correction java:S2187 (renommage en FabriqueOffres, 4 fichiers de test) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | plan | Relance de l'analyse avec le dossier temporaire sur D: (disque C: plein, 2 tests de bout en bout non démarrés) | VALIDÉ | — | CH |
| 22/12 | US-09 Sonar | résultat | Nouvelle analyse de la PR #15 : quality gate Passed, 0 problème, couverture 100 % | ACCEPTÉ | Première relance échouée (disque C: plein), refaite avec TEMP sur D: | CH |
| 22/12 | US-09 bilan | plan | Plan du bilan du sprint (étape 6) | VALIDÉ AVEC MODIFICATIONS | Heure de fin et durée ajoutées ; requêtes « non mesuré » ; lignes de validations.md et AI_LOG.md ajoutées sur main après la fusion | CH |

