# Cahier de recette — StageFlow Lite

Rédigé uniquement à partir de `besoin.md`, avant l'approche B. Ce cahier sera gelé par le tag `recette/v1` : aucune modification après sa création.

Chaque scénario décrit ce que fait l'utilisateur et ce qu'il doit constater, sans supposer d'écran particulier.

Les scénarios couvrent les dix exigences fonctionnelles (EF-01 à EF-10) et les droits d'accès (EF-02).

**Exécutions comparées :** A-AS, A-HA (approche A) et B (approche B).

**Format des résultats :**
- `[ ]` : scénario non exécuté.
- `[x]` : scénario réussi.
- `[!]` : scénario échoué.

---

# Partie 1 — Ikram (EF-01 à EF-05)

## EF-01 — Connexion

### R-EF01-01 — Connexion des différents profils

**Préalable :** Des comptes de démonstration existent pour les étudiants, les tuteurs d'entreprise et les responsables de filière, avec au moins deux filières et deux entreprises.

**Action :** Chaque utilisateur saisit son identifiant et son mot de passe corrects pour se connecter.

**Attendu :** Chaque utilisateur est authentifié avec succès et accède aux fonctionnalités correspondant à son rôle.

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-02 — Droits d'accès

### R-EF02-01 — Accès interdit aux candidatures d'un autre étudiant

**Préalable :** Deux étudiants A et B possèdent chacun un compte. L'étudiant B a déjà déposé une candidature.

**Action :** L'étudiant A tente d'accéder à la candidature de l'étudiant B.

**Attendu :** L'accès est refusé. L'étudiant A ne peut pas consulter les informations de la candidature de B.

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-03 — Création et soumission d'une offre

### R-EF03-01 — Création d'une offre

**Préalable :** Un tuteur d'entreprise est connecté à son compte.

**Action :** Le tuteur crée une offre en renseignant son titre, sa description, la filière ciblée, la durée en semaines, le lieu et le nombre de postes.

**Attendu :** L'offre est créée avec les informations saisies et possède le statut « brouillon ».

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF03-02 — Modification et soumission d'une offre

**Préalable :** Un tuteur possède une offre au statut « brouillon ».

**Action :** Le tuteur modifie certaines informations de l'offre, puis la soumet.

**Attendu :** Les modifications sont enregistrées et l'offre passe au statut « soumise ».

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-04 — Publication ou refus d'une offre

### R-EF04-01 — Publication d'une offre

**Préalable :** Une offre soumise est destinée à une filière dont le responsable est connecté.

**Action :** Le responsable de cette filière valide et publie l'offre.

**Attendu :** L'offre passe au statut « publiée ».

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF04-02 — Refus d'une offre

**Préalable :** Une offre soumise est destinée à la filière du responsable connecté.

**Action :** Le responsable refuse l'offre en indiquant un motif de refus.

**Attendu :** Le refus est enregistré avec son motif et l'offre revient au statut « brouillon ».

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-05 — Consultation et recherche des offres

### R-EF05-01 — Consultation des offres publiées

**Préalable :** Un étudiant est connecté et plusieurs offres publiées existent dans différentes filières.

**Action :** L'étudiant consulte les offres disponibles.

**Attendu :** Seules les offres publiées destinées à sa propre filière lui sont accessibles.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF05-02 — Recherche d'offres par mot-clé et lieu

**Préalable :** Plusieurs offres publiées dans la filière de l'étudiant existent avec différents titres, descriptions et lieux.

**Action :** L'étudiant recherche des offres à l'aide d'un mot-clé, puis effectue une recherche par lieu.

**Attendu :** Les résultats correspondent aux critères de recherche et restent limités aux offres publiées de sa filière.

**Résultat :** A-AS [x] A-HA [x] B [x]

---

# Partie 2 — Chaymae (EF-06 à EF-10)

## EF-06 — Candidature

### R-EF06-01 — Déposer une candidature à une offre publiée

**Préalable :** Un étudiant est connecté et une offre publiée est disponible dans sa filière.

**Action :** L'étudiant candidate à cette offre en fournissant une lettre de motivation sous forme de texte.

**Attendu :** La candidature est enregistrée avec le statut « soumise » et la lettre de motivation est associée à la candidature.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF06-02 — Refus d'une deuxième candidature à la même offre

**Préalable :** Un étudiant possède déjà une candidature pour une offre donnée.

**Action :** L'étudiant tente de déposer une deuxième candidature pour cette même offre.

**Attendu :** La deuxième candidature est refusée. Une seule candidature par offre est autorisée.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF06-03 — Respect de la limite de cinq candidatures actives

**Préalable :** Un étudiant possède déjà cinq candidatures actives pour différentes offres.

**Action :** L'étudiant tente de déposer une candidature supplémentaire à une sixième offre publiée.

**Attendu :** La nouvelle candidature est refusée. L'étudiant ne peut pas dépasser cinq candidatures actives.

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-07 — Traitement des candidatures

### R-EF07-01 — Changement du statut d'une candidature

**Préalable :** Un tuteur d'entreprise est connecté et possède une candidature reçue avec le statut « soumise ».

**Action :** Le tuteur fait passer la candidature au statut « en étude », puis décide de la faire passer au statut « retenue ».

**Attendu :** Les changements de statut sont enregistrés correctement et la candidature possède finalement le statut « retenue ».

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF07-02 — Refus d'une candidature

**Préalable :** Un tuteur possède une candidature avec le statut « en étude ».

**Action :** Le tuteur décide de refuser cette candidature.

**Attendu :** La candidature passe au statut « refusée » et le changement de statut est enregistré.

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-08 — Acceptation d'un stage

### R-EF08-01 — Acceptation d'une candidature retenue

**Préalable :** Un étudiant possède une candidature avec le statut « retenue ».

**Action :** L'étudiant accepte cette candidature.

**Attendu :** Le stage est attribué à l'étudiant et un poste de l'offre lui est affecté.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF08-02 — Retrait automatique des autres candidatures actives

**Préalable :** Un étudiant possède plusieurs candidatures actives et l'une d'elles possède le statut « retenue ».

**Action :** L'étudiant accepte la candidature retenue.

**Attendu :** Les autres candidatures actives de cet étudiant sont automatiquement retirées.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF08-03 — Passage d'une offre au statut « pourvue »

**Préalable :** Une offre publiée dispose de deux postes. Un premier étudiant a accepté un stage sur cette offre et un deuxième poste reste disponible.

**Action :** Un deuxième étudiant accepte également une candidature retenue pour cette même offre.

**Attendu :** Après attribution du dernier poste disponible, l'offre passe automatiquement au statut « pourvue ».

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-09 — Retrait d'une candidature

### R-EF09-01 — Retrait d'une candidature non retenue

**Préalable :** Un étudiant possède une candidature avec le statut « soumise ».

**Action :** L'étudiant décide de retirer sa candidature.

**Attendu :** La candidature est retirée et son statut est mis à jour.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF09-02 — Impossibilité de retirer une candidature retenue

**Préalable :** Un étudiant possède une candidature avec le statut « retenue ».

**Action :** L'étudiant tente de retirer cette candidature.

**Attendu :** Le retrait est refusé, car une candidature retenue ne peut plus être retirée par l'étudiant.

**Résultat :** A-AS [x] A-HA [x] B [x]

## EF-10 — Tableau de bord

### R-EF10-01 — Consultation des indicateurs du tableau de bord

**Préalable :** Un responsable de filière est connecté et sa filière possède plusieurs offres avec différents statuts ainsi que des candidatures et des étudiants ayant accepté un stage.

**Action :** Le responsable consulte le tableau de bord de sa filière.

**Attendu :** Le tableau de bord affiche correctement :
- Le nombre d'offres par statut.
- Le nombre de candidatures.
- Le taux de placement de la filière, calculé selon la formule : nombre d'étudiants ayant accepté un stage / nombre total d'étudiants de la filière.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF02-02 — Accès interdit aux offres d'une autre entreprise

**Préalable :** Deux tuteurs appartenant à deux entreprises différentes possèdent chacun un compte. Une offre appartient à la première entreprise.

**Action :** Le deuxième tuteur tente de consulter ou de modifier l'offre appartenant à la première entreprise.

**Attendu :** L'accès est refusé. Un tuteur ne peut accéder qu'aux offres de son entreprise.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-EF02-03 — Accès interdit aux offres d'une autre filière

**Préalable :** Deux responsables appartenant à deux filières différentes possèdent chacun un compte. Une offre est destinée à la filière du premier responsable.

**Action :** Le deuxième responsable tente d'accéder à cette offre.

**Attendu :** L'accès est refusé. Un responsable ne peut accéder qu'aux offres de sa propre filière.

**Résultat :** A-AS [x] A-HA [x] B [x]

# Synthèse

| Exécution | Scénarios réussis | Total des scénarios | Droits d'accès réussis |
|---|---:|---:|---:|
| A-AS | 23 | 24 | 3/3 |
| A-HA | 23 | 24 | 3/3 |
| B | 24 | 24 | 3/3 |

---

# Partie 3 — Demande de changement (recette/v1.1)

Demande de changement DC-01 (mot pour mot) : « le tuteur saisit une date limite de candidature sur son offre ; après cette date, l'offre n'apparaît plus dans les offres consultables par l'étudiant, et toute candidature est refusée avec un message ».

Ces scénarios sont joués sur les versions après le changement : A-AS (branche `changement-AS`), A-HA (branche `changement-HA`) et B (`main`, US-09). Les scénarios des parties 1 et 2 sont rejoués sur ces mêmes versions pour compter les scénarios cassés par le changement.

## DC-01 — Date limite de candidature

### R-CH-01 — Saisie d'une date limite de candidature

**Préalable :** Un tuteur possède une offre en brouillon.

**Action :** Le tuteur saisit une date limite de candidature sur l'offre et enregistre.

**Attendu :** La date limite est enregistrée et affichée sur l'offre.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-CH-02 — Offre expirée non visible

**Préalable :** Une offre publiée de la filière de l'étudiant a une date limite passée.

**Action :** L'étudiant consulte et recherche les offres de sa filière.

**Attendu :** L'offre expirée n'apparaît pas.

**Résultat :** A-AS [x] A-HA [x] B [x]

### R-CH-03 — Candidature refusée après la date limite

**Préalable :** Une offre publiée de la filière de l'étudiant a une date limite passée.

**Action :** L'étudiant tente de candidater à cette offre, par exemple avec l'adresse directe de l'offre.

**Attendu :** La candidature est refusée avec un message, et aucune candidature n'est créée.

**Résultat :** A-AS [!] A-HA [!] B [x]
