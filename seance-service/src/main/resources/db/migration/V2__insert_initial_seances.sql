-- Migration V2 : Séances initiales de démonstration
INSERT INTO seance (date_seance, type_seance, statut, candidat_id, moniteur_id) VALUES
    ('2027-01-10 09:00:00', 'CONDUITE', 'PLANIFIEE', 1, 1),
    ('2027-01-10 11:00:00', 'CODE', 'PLANIFIEE', 2, 2);
