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

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

## EF-02 — Droits d'accès

### R-EF02-01 — Accès interdit aux candidatures d'un autre étudiant

**Préalable :** Deux étudiants A et B possèdent chacun un compte. L'étudiant B a déjà déposé une candidature.

**Action :** L'étudiant A tente d'accéder à la candidature de l'étudiant B.

**Attendu :** L'accès est refusé. L'étudiant A ne peut pas consulter les informations de la candidature de B.

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

## EF-03 — Création et soumission d'une offre

### R-EF03-01 — Création d'une offre

**Préalable :** Un tuteur d'entreprise est connecté à son compte.

**Action :** Le tuteur crée une offre en renseignant son titre, sa description, la filière ciblée, la durée en semaines, le lieu et le nombre de postes.

**Attendu :** L'offre est créée avec les informations saisies et possède le statut « brouillon ».

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

### R-EF03-02 — Modification et soumission d'une offre

**Préalable :** Un tuteur possède une offre au statut « brouillon ».

**Action :** Le tuteur modifie certaines informations de l'offre, puis la soumet.

**Attendu :** Les modifications sont enregistrées et l'offre passe au statut « soumise ».

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

## EF-04 — Publication ou refus d'une offre

### R-EF04-01 — Publication d'une offre

**Préalable :** Une offre soumise est destinée à une filière dont le responsable est connecté.

**Action :** Le responsable de cette filière valide et publie l'offre.

**Attendu :** L'offre passe au statut « publiée ».

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

### R-EF04-02 — Refus d'une offre

**Préalable :** Une offre soumise est destinée à la filière du responsable connecté.

**Action :** Le responsable refuse l'offre en indiquant un motif de refus.

**Attendu :** Le refus est enregistré avec son motif et l'offre revient au statut « brouillon ».

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

## EF-05 — Consultation et recherche des offres

### R-EF05-01 — Consultation des offres publiées

**Préalable :** Un étudiant est connecté et plusieurs offres publiées existent dans différentes filières.

**Action :** L'étudiant consulte les offres disponibles.

**Attendu :** Seules les offres publiées destinées à sa propre filière lui sont accessibles.

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

### R-EF05-02 — Recherche d'offres par mot-clé et lieu

**Préalable :** Plusieurs offres publiées dans la filière de l'étudiant existent avec différents titres, descriptions et lieux.

**Action :** L'étudiant recherche des offres à l'aide d'un mot-clé, puis effectue une recherche par lieu.

**Attendu :** Les résultats correspondent aux critères de recherche et restent limités aux offres publiées de sa filière.

**Résultat :** A-AS [ ] A-HA [ ] B [ ]

---

# Partie 2 — Chaymae (EF-06 à EF-10)

## EF-06 — Candidature

*Scénarios à compléter par Chaymae.*

## EF-07 — Traitement des candidatures

*Scénarios à compléter par Chaymae.*

## EF-08 — Acceptation d'un stage

*Scénarios à compléter par Chaymae.*

## EF-09 — Retrait d'une candidature

*Scénarios à compléter par Chaymae.*

## EF-10 — Tableau de bord

*Scénarios à compléter par Chaymae.*

---

# Synthèse

| Exécution | Scénarios réussis | Total des scénarios | Droits d'accès réussis |
|---|---:|---:|---:|
| A-AS | | | |
| A-HA | | | |
| B | | | |