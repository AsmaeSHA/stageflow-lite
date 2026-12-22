# Plan de tests — US-09 : Date limite de candidature
> Validé le 22/12/2026 (VALIDÉ AVEC MODIFICATIONS). Sources : specification.md (critères), sprints/US-09/plan.md, architecture.md, donnees.md.

Notation : `D` = date limite de candidature ; `J` = date figée du test, le 15/06/2020.

## 1. Ce qu'il faut prouver
| # | Exigence | Source | Couche responsable |
|---|---|---|---|
| P1 | La date se saisit et s'affiche, sur un brouillon de son entreprise seulement | CA-1, EF-02, Q-21, Q-25 | domaine, application, web |
| P2 | Après la date, l'offre disparaît de la liste, de la recherche et du détail | CA-2, Q-26 | persistance, application, web |
| P3 | Après la date, la candidature est refusée et rien n'est écrit | CA-3 | application, web |
| P4 | Le jour même et sans date, l'offre reste ouverte | CA-4, Q-22 | domaine, application |
| P5 | Les candidatures déjà déposées et les statuts ne changent pas | Q-24, RG-02 | application |
| P6 | Le message n'est donné qu'à un étudiant qui aurait eu accès à l'offre | EF-02, RG-03 | application, web |

## 2. Stratégie par type de test
| Type | Ce qu'il vérifie | Outil | Base de données |
|---|---|---|---|
| Unitaire | Règle de date et saisie en brouillon | JUnit 5 | Aucune |
| Intégration | Services, requête, droits d'accès, pages | Spring Boot Test, MockMvc, Spring Security Test | H2 en mémoire, transaction annulée après chaque test |
| Bout en bout | Aucun nouveau test | — | — |
| Architecture | Règles R1 à R6 existantes | ArchUnit | Aucune |

## 3. Liste des tests

### Unitaires — `domaine/OffreDateLimiteTest`
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-01 | Unitaire | `D` = veille, jour même, lendemain : dépassée seulement pour la veille | CA-2, CA-4 |
| T-US09-02 | Unitaire | Sans date : jamais dépassée | CA-4 |
| T-US09-03 | Unitaire | Sur un brouillon, la date se fixe, se change et se vide ; une date passée est acceptée | CA-1, Q-23 |
| T-US09-04 | Unitaire | Offre soumise, publiée ou pourvue : fixer la date est refusé et la date reste inchangée | CA-1, RG-01 |

### Service tuteur — `application/OffreDateLimiteServiceTest`
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-05 | Intégration | `creer` puis `modifier` avec une date : elle est enregistrée et renvoyée | CA-1 |
| T-US09-06 | Intégration | Anciennes signatures : `creer` donne une date vide, `modifier` vide la date existante | plan.md §4 |
| T-US09-07 | Intégration | Tuteur d'une autre entreprise : modification refusée, date inchangée | CA-1, EF-02 |

### Service étudiant — `application/ServiceCandidatureDateLimiteTest` (`Clock` figé)
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-08 | Intégration | Liste : `D` = veille absente ; jour même, lendemain et sans date présentes | CA-2, CA-4 |
| T-US09-09 | Intégration | Recherche par mot-clé et lieu : une offre expirée qui correspond est absente | CA-2 |
| T-US09-10 | Intégration | Détail d'une offre expirée : `DateLimiteDepasseeException` avec le message | CA-2 |
| T-US09-11 | Intégration | Candidature après la date : même exception, ni candidature ni historique | CA-3 |
| T-US09-12 | Intégration | Jour même et sans date : détail ouvert, candidature `SOUMISE` historisée | CA-4, RG-02 |
| T-US09-13 | Intégration | Étudiant d'une autre filière sur une offre expirée : refus ordinaire, sans le message | EF-02, RG-03 |
| T-US09-14 | Intégration | Candidature retenue sur une offre expirée : elle reste visible et peut être acceptée ; l'expiration n'ajoute aucun historique | Q-24 |

### Web tuteur — `web/OffreDateLimiteControllerTest`
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-15 | Intégration | Créer avec une date : enregistrée et affichée sur le détail | CA-1 |
| T-US09-16 | Intégration | Le formulaire de modification est prérempli avec la date | CA-1 |
| T-US09-17 | Intégration | Date illisible : formulaire réaffiché avec une erreur en français, rien n'est enregistré | CA-1 |
| T-US09-18 | Intégration | Envoi d'une date par un étudiant, un responsable ou le tuteur d'une autre entreprise : 403, rien ne change | CA-1, EF-02 |

### Web étudiant — `web/CandidatureDateLimiteTest` (`Clock` figé)
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-19 | Intégration | La page de liste n'affiche pas l'offre expirée | CA-2 |
| T-US09-20 | Intégration | Détail expiré : 403, vue `acces-refuse` avec le message | CA-2, Q-26 |
| T-US09-21 | Intégration | Envoi après la date, avec ou sans lettre : 403 avec le message, rien n'est écrit | CA-3 |
| T-US09-22 | Intégration | Autre filière : 403 sans le message (le gestionnaire ne capte pas les autres refus) | plan.md §4, EF-02 |
| T-US09-23 | Intégration | Tuteur ou responsable sur le détail et l'envoi d'une offre expirée : 403 | EF-02 |

### Données de démonstration — `config/DonneesDemoDateLimiteTest`
| ID | Type | Scénario | Relié à |
|---|---|---|---|
| T-US09-24 | Intégration | O2 a la date du 15/12/2026 ; O1 et O3 à O8 n'en ont pas ; O9 et O10 en ont une, celle d'O9 étant 30 jours après celle d'O10 (sans valeur fixe) | donnees.md |

## 4. Données de test
- Une configuration de test `HorlogeFigee` fournit un `Clock.fixed` au 15/06/2020, prioritaire sur celui de l'application. Elle n'est importée (`@Import`) que par les classes de test d'US-09 ; les tests existants restent inchangés.
- Cette date est volontairement passée : une offre avec `D` = `J` n'est ouverte que si le code lit bien ce `Clock`, pour la liste, le détail et la candidature.
- Chaque test crée ses offres et leurs dates, et utilise les comptes de démonstration. Aucun test de comportement ne s'appuie sur O9 ni O10 ; seul T-US09-24 vérifie leurs données.

## 5. Tests de bout en bout
Sans objet pour cette story : aucun nouveau test. Les deux parcours existants, « candidater » et « accepter un stage », doivent continuer à passer.

## 6. Ce qui n'est pas testé automatiquement
- **Valeur des dates d'O9 et O10 :** vérification à la main après suppression de `data/`.
- **Parcours O2 :** `resp.gi` la publie, puis `etu.gi3` ne la voit pas. Vérification à la main.
- **Calendrier du navigateur et saisie au clavier :** vérification à la main (ENF-04).
- **Fuseau du bean `Clock` réel :** une ligne de configuration, relue à la main.

La couverture d'au moins 60 % sur `domaine` et `application` (ENF-02) sera mesurée par JaCoCo à l'exécution.
