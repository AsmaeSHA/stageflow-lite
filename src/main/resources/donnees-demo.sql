-- Données de démonstration fictives (donnees.md). Mots de passe : empreintes BCrypt uniquement.

INSERT INTO filiere (id, code, nom) VALUES
    (1, 'GI', 'Génie informatique'),
    (2, 'GIND', 'Génie industriel');

INSERT INTO entreprise (id, nom) VALUES
    (1, 'Atlas Logiciel'),
    (2, 'Rif Industrie');

INSERT INTO utilisateur (id, identifiant, mot_de_passe_hash, nom_affiche, role, filiere_id, entreprise_id) VALUES
    (1, 'etu.gi1', '$2a$10$LPxkLwIjSGiDP8ETbuRKFuh6CRE0pd7L2MHjH3K2DSJ6UMtWAMKHy', 'Étudiant GI 1', 'ETUDIANT', 1, NULL),
    (2, 'etu.gi2', '$2a$10$7POtT6pEMVZzGlKPP0IMjuKIJFUpf0viAR4CHvp4Li1ltVqtnGkzW', 'Étudiant GI 2', 'ETUDIANT', 1, NULL),
    (3, 'etu.gi3', '$2a$10$E3FD/4I1yT6WvZAk7yDPCuB4S88QDN1.MjEL3xI16LeZjV8I9irtC', 'Étudiant GI 3', 'ETUDIANT', 1, NULL),
    (4, 'etu.gind1', '$2a$10$s4LJ8eHjfj9Uh0kvUMps.O3CPrhvzDeYtkTQjKxjA9zvdAixVgPNO', 'Étudiant GIND 1', 'ETUDIANT', 2, NULL),
    (5, 'resp.gi', '$2a$10$xHGfsNhbWjSA8xB2M5YgE.bLOjS0uZPBTeLbU8jx.f0u34HINrCa6', 'Responsable GI', 'RESPONSABLE', 1, NULL),
    (6, 'resp.gind', '$2a$10$4XJz.Vg9HtVotutPh.WfEOT.oW.uffRDY.sjlOc7OmigQWGQnpeVq', 'Responsable GIND', 'RESPONSABLE', 2, NULL),
    (7, 'tuteur.atlas', '$2a$10$aSFiIT9mp2FRRjHKtI7zpekvmmuXVhImSFwyfrg5rnMKXrkbpFdg.', 'Tuteur Atlas', 'TUTEUR', NULL, 1),
    (8, 'tuteur.rif', '$2a$10$ojj2GKboriIjLJD5q1/LYeHa3uXALcVMYrXQREEVKtegRwTOeYAWO', 'Tuteur Rif', 'TUTEUR', NULL, 2);

INSERT INTO offre (id, titre, description, filiere_ciblee_id, duree_semaines, lieu, nombre_postes, postes_attribues, entreprise_id, statut, version) VALUES
    (1, 'Refonte d''un intranet', 'Moderniser l''intranet de l''entreprise.', 1, 8, 'Casablanca', 1, 0, 1, 'BROUILLON', 0),
    (2, 'Application mobile de planning', 'Développer une application de gestion des plannings.', 1, 8, 'Rabat', 1, 0, 1, 'SOUMISE', 0),
    (3, 'API de gestion de stock', 'Concevoir une API REST de suivi des stocks.', 1, 12, 'Casablanca', 2, 0, 1, 'PUBLIEE', 0),
    (4, 'Tableau de suivi de production', 'Suivre les indicateurs d''une ligne de production.', 1, 8, 'Tanger', 1, 0, 2, 'PUBLIEE', 0),
    (5, 'Automatisation des tests', 'Mettre en place des tests automatisés.', 1, 8, 'Tanger', 1, 1, 2, 'POURVUE', 0),
    (6, 'Optimisation d''un atelier', 'Étudier et améliorer les flux d''un atelier.', 2, 12, 'Kénitra', 2, 0, 2, 'PUBLIEE', 0),
    (7, 'Portail de réservation de salles', 'Créer un portail de réservation des salles.', 1, 8, 'Rabat', 1, 0, 1, 'PUBLIEE', 0),
    (8, 'Supervision de capteurs', 'Afficher les mesures de capteurs industriels.', 1, 10, 'Tanger', 1, 0, 2, 'PUBLIEE', 0),
    (9, 'Outil de gestion des tickets', 'Développer un outil de suivi des demandes.', 1, 8, 'Casablanca', 1, 0, 1, 'PUBLIEE', 0),
    (10, 'Tableau de bord qualité', 'Présenter les indicateurs de qualité.', 1, 8, 'Kénitra', 1, 0, 2, 'PUBLIEE', 0);

-- Dates limites de candidature (DC-01) : O2 passée, O9 dans 30 jours, O10 le jour du chargement
UPDATE offre SET date_limite_candidature = DATE '2026-12-15' WHERE id = 2;
UPDATE offre SET date_limite_candidature = DATEADD('DAY', 30, CURRENT_DATE) WHERE id = 9;
UPDATE offre SET date_limite_candidature = CURRENT_DATE WHERE id = 10;

INSERT INTO candidature (id, etudiant_id, offre_id, lettre_motivation, statut) VALUES
    (1, 1, 5, 'Lettre de motivation fictive pour ce stage.', 'ACCEPTEE'),
    (2, 1, 3, 'Lettre de motivation fictive pour ce stage.', 'RETIREE'),
    (3, 2, 3, 'Lettre de motivation fictive pour ce stage.', 'RETENUE'),
    (4, 2, 4, 'Lettre de motivation fictive pour ce stage.', 'SOUMISE'),
    (5, 3, 3, 'Lettre de motivation fictive pour ce stage.', 'EN_ETUDE'),
    (6, 3, 4, 'Lettre de motivation fictive pour ce stage.', 'REFUSEE'),
    (7, 4, 6, 'Lettre de motivation fictive pour ce stage.', 'SOUMISE'),
    (8, 2, 7, 'Lettre de motivation fictive pour ce stage.', 'SOUMISE'),
    (9, 2, 8, 'Lettre de motivation fictive pour ce stage.', 'EN_ETUDE');

INSERT INTO historique_statut (id, objet_type, objet_id, ancien_statut, nouveau_statut, auteur_id, date_heure, motif) VALUES
    (1, 'OFFRE', 1, NULL, 'BROUILLON', 7, '2026-11-02 09:00:00+00', NULL),
    (2, 'OFFRE', 1, 'BROUILLON', 'SOUMISE', 7, '2026-11-03 09:00:00+00', NULL),
    (3, 'OFFRE', 1, 'SOUMISE', 'BROUILLON', 5, '2026-11-05 09:00:00+00', 'Missions à préciser avant publication.'),
    (4, 'OFFRE', 2, NULL, 'BROUILLON', 7, '2026-11-02 09:00:00+00', NULL),
    (5, 'OFFRE', 2, 'BROUILLON', 'SOUMISE', 7, '2026-11-03 09:00:00+00', NULL),
    (6, 'OFFRE', 3, NULL, 'BROUILLON', 7, '2026-11-02 09:00:00+00', NULL),
    (7, 'OFFRE', 3, 'BROUILLON', 'SOUMISE', 7, '2026-11-03 09:00:00+00', NULL),
    (8, 'OFFRE', 3, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (9, 'OFFRE', 4, NULL, 'BROUILLON', 8, '2026-11-02 09:00:00+00', NULL),
    (10, 'OFFRE', 4, 'BROUILLON', 'SOUMISE', 8, '2026-11-03 09:00:00+00', NULL),
    (11, 'OFFRE', 4, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (12, 'OFFRE', 5, NULL, 'BROUILLON', 8, '2026-11-02 09:00:00+00', NULL),
    (13, 'OFFRE', 5, 'BROUILLON', 'SOUMISE', 8, '2026-11-03 09:00:00+00', NULL),
    (14, 'OFFRE', 5, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (15, 'OFFRE', 6, NULL, 'BROUILLON', 8, '2026-11-02 09:00:00+00', NULL),
    (16, 'OFFRE', 6, 'BROUILLON', 'SOUMISE', 8, '2026-11-03 09:00:00+00', NULL),
    (17, 'OFFRE', 6, 'SOUMISE', 'PUBLIEE', 6, '2026-11-05 09:00:00+00', NULL),
    (18, 'OFFRE', 7, NULL, 'BROUILLON', 7, '2026-11-02 09:00:00+00', NULL),
    (19, 'OFFRE', 7, 'BROUILLON', 'SOUMISE', 7, '2026-11-03 09:00:00+00', NULL),
    (20, 'OFFRE', 7, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (21, 'OFFRE', 8, NULL, 'BROUILLON', 8, '2026-11-02 09:00:00+00', NULL),
    (22, 'OFFRE', 8, 'BROUILLON', 'SOUMISE', 8, '2026-11-03 09:00:00+00', NULL),
    (23, 'OFFRE', 8, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (24, 'OFFRE', 9, NULL, 'BROUILLON', 7, '2026-11-02 09:00:00+00', NULL),
    (25, 'OFFRE', 9, 'BROUILLON', 'SOUMISE', 7, '2026-11-03 09:00:00+00', NULL),
    (26, 'OFFRE', 9, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (27, 'OFFRE', 10, NULL, 'BROUILLON', 8, '2026-11-02 09:00:00+00', NULL),
    (28, 'OFFRE', 10, 'BROUILLON', 'SOUMISE', 8, '2026-11-03 09:00:00+00', NULL),
    (29, 'OFFRE', 10, 'SOUMISE', 'PUBLIEE', 5, '2026-11-05 09:00:00+00', NULL),
    (30, 'OFFRE', 5, 'PUBLIEE', 'POURVUE', 1, '2026-12-01 09:00:00+00', NULL),
    (31, 'CANDIDATURE', 1, NULL, 'SOUMISE', 1, '2026-11-16 09:00:00+00', NULL),
    (32, 'CANDIDATURE', 1, 'SOUMISE', 'EN_ETUDE', 8, '2026-11-20 09:00:00+00', NULL),
    (33, 'CANDIDATURE', 1, 'EN_ETUDE', 'RETENUE', 8, '2026-11-25 09:00:00+00', NULL),
    (34, 'CANDIDATURE', 1, 'RETENUE', 'ACCEPTEE', 1, '2026-12-01 09:00:00+00', NULL),
    (35, 'CANDIDATURE', 2, NULL, 'SOUMISE', 1, '2026-11-16 09:00:00+00', NULL),
    (36, 'CANDIDATURE', 2, 'SOUMISE', 'RETIREE', 1, '2026-12-01 09:00:00+00', NULL),
    (37, 'CANDIDATURE', 3, NULL, 'SOUMISE', 2, '2026-11-16 09:00:00+00', NULL),
    (38, 'CANDIDATURE', 3, 'SOUMISE', 'EN_ETUDE', 7, '2026-11-20 09:00:00+00', NULL),
    (39, 'CANDIDATURE', 3, 'EN_ETUDE', 'RETENUE', 7, '2026-11-25 09:00:00+00', NULL),
    (40, 'CANDIDATURE', 4, NULL, 'SOUMISE', 2, '2026-11-16 09:00:00+00', NULL),
    (41, 'CANDIDATURE', 5, NULL, 'SOUMISE', 3, '2026-11-16 09:00:00+00', NULL),
    (42, 'CANDIDATURE', 5, 'SOUMISE', 'EN_ETUDE', 7, '2026-11-20 09:00:00+00', NULL),
    (43, 'CANDIDATURE', 6, NULL, 'SOUMISE', 3, '2026-11-16 09:00:00+00', NULL),
    (44, 'CANDIDATURE', 6, 'SOUMISE', 'EN_ETUDE', 8, '2026-11-20 09:00:00+00', NULL),
    (45, 'CANDIDATURE', 6, 'EN_ETUDE', 'REFUSEE', 8, '2026-11-25 09:00:00+00', NULL),
    (46, 'CANDIDATURE', 7, NULL, 'SOUMISE', 4, '2026-11-16 09:00:00+00', NULL),
    (47, 'CANDIDATURE', 8, NULL, 'SOUMISE', 2, '2026-11-16 09:00:00+00', NULL),
    (48, 'CANDIDATURE', 9, NULL, 'SOUMISE', 2, '2026-11-16 09:00:00+00', NULL),
    (49, 'CANDIDATURE', 9, 'SOUMISE', 'EN_ETUDE', 8, '2026-11-20 09:00:00+00', NULL);

-- Les identifiants générés ensuite par l'application ne doivent pas reprendre ceux ci-dessus
ALTER TABLE filiere ALTER COLUMN id RESTART WITH 100;
ALTER TABLE entreprise ALTER COLUMN id RESTART WITH 100;
ALTER TABLE utilisateur ALTER COLUMN id RESTART WITH 100;
ALTER TABLE offre ALTER COLUMN id RESTART WITH 100;
ALTER TABLE candidature ALTER COLUMN id RESTART WITH 100;
ALTER TABLE historique_statut ALTER COLUMN id RESTART WITH 100;
