# StageFlow Lite — spécification

## US-01 — Connexion et rôles
- Priorité : Must
- Exigences couvertes : EF-01 ; règles : —
- Dépend de : aucune

En tant qu'utilisateur, je veux me connecter avec un identifiant et un mot de passe afin d'accéder aux fonctionnalités de mon rôle.

Critères d'acceptation :
- CA-1 : Étant donné un compte de démonstration valide pour un rôle donné Quand l'utilisateur s'identifie avec cet identifiant et ce mot de passe Alors la connexion réussit et son rôle est reconnu (étudiant, tuteur entreprise ou responsable de filière)
- CA-2 : Étant donné un identifiant ou un mot de passe invalide Quand l'utilisateur tente de se connecter Alors la connexion est refusée avec un message d'erreur
- CA-3 (droits d'accès) : Étant donné qu'aucun utilisateur n'est connecté Quand une requête vise une fonctionnalité protégée Alors l'accès est refusé et l'utilisateur est redirigé vers la connexion

## US-02 — Créer et modifier une offre
- Priorité : Must
- Exigences couvertes : EF-03 ; règles : RG-01, RG-02
- Dépend de : US-01

En tant que tuteur entreprise, je veux créer et modifier une offre de stage afin de la proposer aux étudiants de ma filière.

Critères d'acceptation :
- CA-1 : Étant donné un tuteur connecté Quand il crée une offre (titre, description, filière ciblée, durée en semaines, lieu, nombre de postes) Alors l'offre est enregistrée en statut « brouillon »
- CA-2 : Étant donné une offre en brouillon de son entreprise Quand le tuteur la modifie Alors les modifications sont enregistrées ; quand il la soumet Alors l'offre passe en statut « soumise »
- CA-3 (droits d'accès ou cas limite) : Étant donné une offre d'une autre entreprise Quand le tuteur tente de la modifier ou de la soumettre Alors l'accès est refusé

## US-03 — Publier ou refuser une offre
- Priorité : Must
- Exigences couvertes : EF-04 ; règles : RG-01, RG-02
- Dépend de : US-02

En tant que responsable de filière, je veux publier ou refuser une offre soumise de ma filière afin de la rendre visible aux étudiants ou de la renvoyer au tuteur.

Critères d'acceptation :
- CA-1 : Étant donnée une offre soumise de sa filière Quand le responsable la publie Alors l'offre passe en statut « publiée »
- CA-2 : Étant donnée une offre soumise de sa filière Quand le responsable la refuse avec un motif Alors l'offre retourne en statut « brouillon » et le motif est enregistré
- CA-3 (droits d'accès ou cas limite) : Étant donnée une offre d'une autre filière Quand le responsable tente de la publier ou de la refuser Alors l'accès est refusé ; le motif est obligatoire en cas de refus

## US-04 — Consulter les offres publiées
- Priorité : Must
- Exigences couvertes : EF-05 ; règles : RG-03
- Dépend de : US-01

En tant qu'étudiant, je veux consulter les offres publiées de ma filière avec une recherche par mot-clé et par lieu afin de trouver un stage.

Critères d'acceptation :
- CA-1 : Étant donné un étudiant connecté à une filière Quand il consulte les offres Alors seules les offres publiées de sa filière sont affichées
- CA-2 : Étant donné la liste des offres publiées Quand l'étudiant recherche par mot-clé ou par lieu Alors la liste est filtrée en conséquence
- CA-3 (droits d'accès ou cas limite) : Étant donné des offres d'autres filières ou en brouillon Quand l'étudiant les consulte directement Alors l'accès est refusé

## US-05 — Gérer ses candidatures
- Priorité : Must
- Exigences couvertes : EF-06, EF-09 ; règles : RG-02, RG-03
- Dépend de : US-04

En tant qu'étudiant, je veux candidater à une offre publiée de ma filière et retirer une candidature tant qu'elle n'est pas retenue.

Critères d'acceptation :
- CA-1 : Étant donné une offre publiée de sa filière Quand l'étudiant candidate avec une lettre de motivation Alors une candidature est créée ; une seule candidature par offre est permise
- CA-2 : Étant donné que l'étudiant a déjà 5 candidatures actives (statuts soumise, en étude ou retenue) Quand il tente une nouvelle candidature Alors elle est refusée (les candidatures retirées ou refusées ne comptent pas dans les 5 actives)
- CA-3 (droits d'accès ou cas limite) : Étant donnée une candidature non retenue (soumise, en étude ou retirée) Quand l'étudiant la retire Alors elle passe en statut « retiré » ; une candidature retenue ne peut pas être retirée ; une candidature retirée peut faire l'objet d'une nouvelle candidature à la même offre si les limites d'EF-06 le permettent

## US-06 — Traiter une candidature
- Priorité : Must
- Exigences couvertes : EF-07 ; règles : RG-02
- Dépend de : US-05

En tant que tuteur entreprise, je veux faire passer une candidature de « soumise » à « en étude », puis à « retenue » ou « refusée ».

Critères d'acceptation :
- CA-1 : Étant donné une candidature « soumise » sur une offre de son entreprise Quand le tuteur l'étudie Alors la candidature passe en statut « en étude »
- CA-2 : Étant donné une candidature « en étude » Quand le tuteur la traite Alors elle passe en statut « retenue » ou « refusée »
- CA-3 (droits d'accès ou cas limite) : Étant donnée une candidature sur une offre d'une autre entreprise Quand le tuteur tente de la traiter Alors l'accès est refusé

## US-07 — Accepter une candidature retenue
- Priorité : Must
- Exigences couvertes : EF-08 ; règles : RG-01, RG-02
- Dépend de : US-06

En tant qu'étudiant, je veux accepter une candidature retenue afin d'obtenir le stage.

Critères d'acceptation :
- CA-1 : Étant donné une candidature « retenue » Quand l'étudiant l'accepte Alors ses autres candidatures actives sont retirées automatiquement, un poste de l'offre lui est attribué, et l'offre devient « pourvue » quand tous ses postes sont attribués
- CA-2 (droits d'accès ou cas limite) : Étant donnée une candidature « soumise » ou « en étude » Quand l'étudiant tente de l'accepter Alors l'acceptation est refusée (seule une candidature « retenue » peut être acceptée)

## US-08 — Tableau de bord de filière
- Priorité : Could
- Exigences couvertes : EF-10 ; règles : —
- Dépend de : US-03, US-05, US-07

En tant que responsable de filière, je veux consulter un tableau de bord : nombre d'offres par statut, nombre de candidatures et taux de placement de ma filière.

Critères d'acceptation :
- CA-1 : Étant donné un responsable connecté Quand il consulte le tableau de bord Alors il voit le nombre d'offres de sa filière par statut (brouillon, soumise, publiée, pourvue)
- CA-2 : Étant donné le tableau de bord Quand le responsable le consulte Alors il voit le nombre total de candidatures de sa filière et son taux de placement (étudiants ayant accepté un stage / étudiants de la filière)
- CA-3 (droits d'accès ou cas limite) : Étant donné un responsable d'une autre filière Quand il tente de consulter le tableau de bord d'une filière donnée Alors l'accès est refusé

## Matrice de couverture

| Exigence / règle | User story(s) |
|---|---|
| EF-01 | US-01 |
| EF-02 | US-02 à US-08 (critères de refus d'accès dans chaque story touchant des données d'autrui) |
| EF-03 | US-02 |
| EF-04 | US-03 |
| EF-05 | US-04 |
| EF-06 | US-05 |
| EF-07 | US-06 |
| EF-08 | US-07 |
| EF-09 | US-05 |
| EF-10 | US-08 |
| RG-01 | US-02, US-03, US-07 |
| RG-02 | US-02, US-03, US-05, US-06, US-07 |
| RG-03 | US-04, US-05 |

## Ordre des sprints

| Ordre | Story | Raison |
|---|---|---|
| 1 | US-01 | Connexion et comptes de démonstration : prérequis de toutes les autres stories |
| 2 | US-02 | Création d'offres par le tuteur |
| 3 | US-03 | Publication/refus par le responsable (dépend de US-02) |
| 4 | US-04 | Consultation des offres publiées (dépend de US-01) |
| 5 | US-05 | Candidatures de l'étudiant (dépend de US-04) |
| 6 | US-06 | Traitement des candidatures par le tuteur (dépend de US-05) |
| 7 | US-07 | Acceptation d'une candidature retenue (dépend de US-06) |
| 8 | US-08 | Tableau de bord (dépend de US-03, US-05, US-07) |

## Règles d'écriture
- 2 ou 3 critères par story, chacun vérifiable par un test (un résultat observable, pas une intention).
- Au moins un critère de droit d'accès (refus) dans chaque story qui touche des données d'un autre utilisateur (EF-02).
- Les cas limites chiffrés de besoin.md apparaissent explicitement (1 candidature par offre, 5 candidatures actives maximum, offre pourvue quand tous les postes sont attribués, motif obligatoire en cas de refus).
- Les changements de statut historisés (RG-02) sont mentionnés dans les stories qui changent un statut.
- Pas d'écran ni de technique dans les critères : seulement ce que l'utilisateur fait et constate.
- La première story du sprint 1 inclut la connexion, les rôles et les comptes de démonstration (EF-01), car toutes les autres en dépendent.

## Checklist
- [x] Entre 6 et 8 user stories, au format « En tant que… je veux… afin de… »
- [x] Chaque story : priorité, EF couvertes, dépendances, 2-3 critères Étant donné / Quand / Alors
- [x] Matrice : chaque EF et chaque RG a au moins une story
- [x] Ordre des sprints cohérent avec les dépendances
- [x] Rien d'inventé, rien de hors périmètre

## Questions au client (Q-5 à Q-8, numérotation poursuivie depuis projet.md)

| # | Question | Interprétation retenue par défaut (en attente de réponse du client) |
|---|---|---|
| Q-5 | Une candidature n'a pas de statut « brouillon » dans besoin.md. Quels statuts comptent dans les 5 candidatures actives ? | Soumise, en étude, retenue ; retirées et refusées ne comptent pas. |
| Q-6 | Un étudiant ayant retiré sa candidature peut-il recandidater à la même offre ? | Oui, si les limites d'EF-06 (une par offre, 5 actives max) le permettent. |
| Q-7 | Dépendances de US-08 : inclure US-07 ? | Oui, US-08 dépend de US-03, US-05 et US-07 (taux de placement dépend des stages acceptés). |
| Q-8 | Une offre « pourvue » reste-t-elle consultable ? | Oui, en lecture seule ; aucune modification n'est permise (cycle de vie RG-01 clos). |

Les réponses du client aux questions Q-n seront consignées dans la section « Réponses du client » de `projet.md` (jamais dans `besoin.md`).
