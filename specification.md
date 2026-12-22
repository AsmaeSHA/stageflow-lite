# StageFlow Lite — spécification

Sources : besoin.md (EF-01 à EF-10, RG-01 à RG-03) et la demande de changement DC-01 (projet.md, « Demandes de changement »). Les interprétations Q-6 à Q-12 et Q-21 à Q-26 sont consignées dans projet.md (« Réponses du client »).

Statuts d'une offre : brouillon, soumise, publiée, pourvue.
Statuts d'une candidature : soumise, en étude, retenue, refusée, acceptée, retirée. Une candidature est « active » si elle est soumise, en étude ou retenue (Q-6, Q-7).

## US-01 — Connexion, rôles et données de démonstration
- Priorité : Must
- Exigences couvertes : EF-01, EF-02
- Dépend de : aucune

En tant qu'utilisateur (étudiant, tuteur ou responsable de filière), je veux me connecter avec mon identifiant et mon mot de passe afin d'accéder uniquement à ce qui concerne mon rôle.

Socle fourni pour toutes les autres stories : comptes de démonstration fictifs et jeu de données de démonstration (voir CA-2). Ainsi chaque story peut être réalisée et testée sans les autres.

Critères d'acceptation :
- CA-1 : Étant donné un compte de démonstration existant
  Quand l'utilisateur saisit son identifiant et son mot de passe corrects
  Alors il est connecté et arrive sur l'accueil de son rôle ; avec un mot de passe incorrect, la connexion est refusée avec un message et aucune session n'est ouverte.
- CA-2 : Étant donné l'application démarrée avec ses données de démonstration
  Quand on consulte les données
  Alors il existe au moins 2 filières, 2 entreprises, et au moins un compte pour chaque rôle (étudiant et responsable par filière, tuteur par entreprise) ; des offres existent dans chaque statut (brouillon, soumise, publiée, pourvue) et des candidatures dans chaque statut (soumise, en étude, retenue, refusée, acceptée, retirée) ; toutes les données sont fictives.
- CA-3 (droits d'accès) : Étant donné un utilisateur non connecté, ou connecté avec un rôle donné
  Quand il demande une page réservée à un autre rôle
  Alors l'accès est refusé (redirection vers la connexion si non connecté, refus explicite sinon) et rien n'est affiché de cette page.

## US-02 — Créer, modifier et soumettre une offre
- Priorité : Must
- Exigences couvertes : EF-02, EF-03 ; règles : RG-01, RG-02
- Dépend de : US-01

En tant que tuteur entreprise, je veux créer, modifier et soumettre une offre afin de la faire valider par le responsable de la filière ciblée.

Critères d'acceptation :
- CA-1 : Étant donné un tuteur connecté
  Quand il crée une offre avec titre, description, filière ciblée, durée en semaines, lieu et nombre de postes
  Alors l'offre est enregistrée au statut « brouillon », rattachée à son entreprise, et il peut la modifier.
- CA-2 : Étant donné une offre en brouillon de son entreprise
  Quand le tuteur la soumet
  Alors elle passe à « soumise », le changement est historisé (qui, quand, brouillon → soumise) et l'offre n'est plus modifiable.
- CA-3 (droits d'accès) : Étant donné une offre d'une autre entreprise
  Quand le tuteur tente de la consulter, la modifier ou la soumettre
  Alors l'accès est refusé ; une offre qui n'est pas en brouillon ne peut être ni modifiée ni soumise.

Complété par US-09 (date limite de candidature).

## US-03 — Publier ou refuser une offre soumise
- Priorité : Must
- Exigences couvertes : EF-02, EF-04 ; règles : RG-01, RG-02
- Dépend de : US-01

En tant que responsable de filière, je veux publier ou refuser une offre soumise de ma filière afin de contrôler ce qui est proposé aux étudiants.

Critères d'acceptation :
- CA-1 : Étant donné une offre « soumise » ciblant sa filière
  Quand le responsable la publie
  Alors elle passe à « publiée » et le changement est historisé (qui, quand, soumise → publiée).
- CA-2 : Étant donné une offre « soumise » ciblant sa filière
  Quand le responsable la refuse en saisissant un motif
  Alors elle revient à « brouillon », le motif est conservé et le changement est historisé (soumise → brouillon) ; un refus sans motif est rejeté avec un message et l'offre reste « soumise ».
- CA-3 (droits d'accès) : Étant donné une offre d'une autre filière, ou une offre qui n'est pas « soumise »
  Quand le responsable tente de la publier ou de la refuser
  Alors l'action est refusée ; un étudiant ou un tuteur ne peut pas non plus publier ni refuser.

## US-04 — Consulter et rechercher les offres de sa filière
- Priorité : Must
- Exigences couvertes : EF-02, EF-05
- Dépend de : US-01

En tant qu'étudiant, je veux consulter les offres publiées de ma filière et les rechercher par mot-clé et par lieu afin de trouver un stage qui me convient.

Critères d'acceptation :
- CA-1 : Étant donné des offres de plusieurs filières et de plusieurs statuts
  Quand un étudiant ouvre la liste des offres
  Alors il ne voit que les offres « publiées » de sa filière.
- CA-2 : Étant donné la liste des offres publiées de sa filière
  Quand il saisit un mot-clé et/ou un lieu
  Alors seules les offres correspondant aux critères saisis sont affichées ; sans critère, toutes les offres publiées de sa filière sont affichées.
- CA-3 (droits d'accès) : Étant donné une offre d'une autre filière, ou une offre non publiée
  Quand l'étudiant tente d'en ouvrir le détail
  Alors l'accès est refusé.

Complété par US-09 : une offre dont la date limite est dépassée n'est plus consultable.

## US-05 — Candidater à une offre
- Priorité : Must
- Exigences couvertes : EF-02, EF-06 ; règles : RG-03
- Dépend de : US-01

En tant qu'étudiant, je veux candidater à une offre publiée de ma filière avec une lettre de motivation afin de postuler à un stage.

Critères d'acceptation :
- CA-1 : Étant donné une offre « publiée » de sa filière, et un étudiant ayant moins de 5 candidatures actives et n'ayant pas encore accepté de stage
  Quand il candidate avec une lettre de motivation
  Alors une candidature « soumise » est créée à son nom pour cette offre.
- CA-2 (cas limites) : Étant donné un étudiant ayant déjà candidaté à cette offre, ou ayant déjà 5 candidatures actives
  Quand il candidate à l'offre
  Alors la candidature est refusée avec un message (une seule candidature par offre ; au plus 5 candidatures actives).
- CA-3 (droits d'accès, RG-03) : Étant donné une offre non « publiée », ou d'une autre filière
  Quand l'étudiant tente d'y candidater
  Alors la candidature est refusée ; un tuteur ou un responsable ne peut pas candidater.
- CA-4 (Q-10) : Étant donné un étudiant qui a déjà accepté un stage
  Quand il candidate à une offre publiée de sa filière
  Alors la candidature est refusée avec un message.

Complété par US-09 : aucune candidature après la date limite.

## US-06 — Traiter les candidatures reçues
- Priorité : Must
- Exigences couvertes : EF-02, EF-07 ; règles : RG-02
- Dépend de : US-01

En tant que tuteur entreprise, je veux faire avancer les candidatures reçues sur mes offres afin de retenir ou refuser les candidats.

Critères d'acceptation :
- CA-1 : Étant donné une candidature « soumise » sur une offre de son entreprise
  Quand le tuteur la passe « en étude » puis « retenue »
  Alors chaque changement est appliqué et historisé (qui, quand, ancien et nouveau statut).
- CA-2 : Étant donné une candidature « en étude » sur une offre de son entreprise
  Quand le tuteur la refuse
  Alors elle passe à « refusée » et le changement est historisé ; un passage non prévu (par exemple « soumise » directement à « retenue ») est refusé avec un message.
- CA-3 (droits d'accès) : Étant donné une candidature reçue par une offre d'une autre entreprise
  Quand le tuteur tente de la consulter ou de la modifier
  Alors l'accès est refusé ; un étudiant ou un responsable ne peut pas modifier le statut d'une candidature.

## US-07 — Accepter ou retirer une candidature
- Priorité : Must
- Exigences couvertes : EF-02, EF-08, EF-09 ; règles : RG-01, RG-02
- Dépend de : US-01

En tant qu'étudiant, je veux accepter une candidature retenue ou retirer une candidature afin de conclure mon stage ou de renoncer à une offre.

Critères d'acceptation :
- CA-1 : Étant donné une candidature « retenue » de l'étudiant et un étudiant ayant d'autres candidatures actives
  Quand il l'accepte
  Alors elle passe à « acceptée », ses autres candidatures actives passent à « retirée », un poste de l'offre lui est attribué, et chaque changement est historisé.
- CA-2 (cas limite) : Étant donné une offre dont un seul poste reste disponible
  Quand l'étudiant accepte sa candidature retenue
  Alors l'offre passe à « pourvue » (tous les postes sont attribués) et le changement est historisé (publiée → pourvue) ; tant qu'il reste un poste, l'offre reste « publiée ».
- CA-3 (Q-9) : Étant donné une offre qui n'a plus de poste disponible
  Quand l'étudiant tente d'accepter sa candidature retenue sur cette offre
  Alors l'acceptation est refusée avec un message et la candidature reste « retenue ».
- CA-4 : Étant donné une candidature « soumise » ou « en étude » de l'étudiant
  Quand il la retire
  Alors elle passe à « retirée » et le changement est historisé ; une candidature « retenue » (ou déjà acceptée, refusée ou retirée) ne peut pas être retirée.
- CA-5 (droits d'accès) : Étant donné la candidature d'un autre étudiant
  Quand l'étudiant tente de l'accepter, la retirer ou la consulter
  Alors l'accès est refusé ; on ne peut accepter qu'une candidature « retenue ».

## US-08 — Tableau de bord du responsable de filière
- Priorité : Should
- Exigences couvertes : EF-02, EF-10
- Dépend de : US-01

En tant que responsable de filière, je veux consulter un tableau de bord de ma filière afin de suivre les offres, les candidatures et le placement.

Critères d'acceptation :
- CA-1 : Étant donné des offres et des candidatures dans plusieurs statuts
  Quand le responsable ouvre son tableau de bord
  Alors il voit le nombre d'offres de sa filière par statut et le nombre de candidatures sur ces offres.
- CA-2 (cas limite) : Étant donné une filière avec des étudiants
  Quand le tableau de bord affiche le taux de placement
  Alors il vaut (étudiants distincts ayant accepté un stage) / (étudiants de la filière) ; il vaut 0 % si la filière n'a aucun étudiant.
- CA-3 (droits d'accès) : Étant donné le tableau de bord d'une autre filière
  Quand le responsable tente d'y accéder
  Alors l'accès est refusé ; un étudiant ou un tuteur ne peut pas ouvrir de tableau de bord.

## US-09 — Date limite de candidature
- Priorité : Must
- Exigences couvertes : DC-01 (demande de changement), qui complète EF-03, EF-05 et EF-06 ; EF-02
- Dépend de : US-01, US-02, US-04, US-05

En tant que tuteur entreprise, je veux saisir une date limite de candidature sur mon offre afin de ne plus recevoir de candidatures après cette date.

Critères d'acceptation :
- CA-1 : Étant donné un tuteur connecté et une offre en brouillon de son entreprise
  Quand il saisit une date limite de candidature en créant ou en modifiant l'offre
  Alors la date est enregistrée avec l'offre et affichée ; une offre qui n'est pas en brouillon, ou d'une autre entreprise, ne peut pas recevoir ni changer de date.
- CA-2 : Étant donné une offre publiée de sa filière dont la date limite est dépassée
  Quand l'étudiant consulte la liste, fait une recherche ou tente d'ouvrir le détail de l'offre
  Alors l'offre n'apparaît ni dans la liste ni dans la recherche, et l'accès direct au détail est refusé (403) avec le message « La date limite de candidature est dépassée ».
- CA-3 : Étant donné une offre dont la date limite est dépassée
  Quand un étudiant tente d'y candidater
  Alors la candidature est refusée avec le message « La date limite de candidature est dépassée » et rien n'est enregistré.
- CA-4 (cas limites) : Étant donné une offre publiée de sa filière dont la date limite est le jour même, ou qui n'a pas de date limite
  Quand l'étudiant consulte les offres puis candidate
  Alors l'offre est visible et la candidature est possible, sous les conditions d'US-05.

## Matrice de couverture
| Exigence / règle | User story(s) |
|---|---|
| EF-01 | US-01 |
| EF-02 | US-01 à US-08 |
| EF-03 | US-02 |
| EF-04 | US-03 |
| EF-05 | US-04 |
| EF-06 | US-05 |
| EF-07 | US-06 |
| EF-08 | US-07 |
| EF-09 | US-07 |
| EF-10 | US-08 |
| RG-01 | US-02, US-03, US-07 |
| RG-02 | US-02, US-03, US-06, US-07 |
| RG-03 | US-05 |
| DC-01 | US-09 |

## Ordre des sprints
US-02 à US-08 ne dépendent que de US-01, qui fournit le socle et les données de démonstration. Les stories d'un même rang peuvent être menées dans n'importe quel ordre.

| Ordre | Story | Raison |
|---|---|---|
| 1 | US-01 | Socle : connexion, rôles, comptes et données de démonstration dont toutes les autres dépendent |
| 2 | US-02, US-03 | Cycle de vie des offres (création/soumission, publication/refus) ; testables avec les offres de démonstration |
| 3 | US-04, US-05 | Consultation des offres et candidature ; testables avec les offres publiées de démonstration |
| 4 | US-06, US-07 | Traitement des candidatures, acceptation et retrait ; testables avec les candidatures de démonstration |
| 5 | US-08 | Tableau de bord : lecture seule, agrège les données des autres stories |
| 6 | US-09 | Demande de changement DC-01 : modifie la saisie des offres (US-02), la consultation (US-04) et la candidature (US-05) |

## Contradiction signalée (Q-12)
RG-01 (« aucun autre passage n'est permis ») contredit EF-04 (une offre refusée revient en brouillon, soit soumise → brouillon). Interprétation retenue : le refus est la seule exception à RG-01, car EF-04 le demande explicitement. La liste complète des passages permis d'une offre est : brouillon → soumise, soumise → publiée, soumise → brouillon (refus), publiée → pourvue.
