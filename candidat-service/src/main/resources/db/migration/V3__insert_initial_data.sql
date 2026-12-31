-- Migration V3 : Données initiales de démonstration
INSERT INTO categorie_permis (code, description) VALUES
    ('A', 'Motocyclette'),
    ('B', 'Voiture particulière'),
    ('C', 'Poids lourd');

INSERT INTO candidat (cin, nom, prenom, email, telephone, date_naissance) VALUES
    ('09123456', 'Ben Ali', 'Sami', 'sami.benali@autoecole.tn', '50111222', '2001-04-12'),
    ('09654321', 'Trabelsi', 'Amira', 'amira.trabelsi@autoecole.tn', '52333444', '2002-09-23'),
    ('09789456', 'Khelifi', 'Youssef', 'youssef.khelifi@autoecole.tn', '55666777', '1999-11-05');

INSERT INTO candidat_categories (candidat_id, categorie_id) VALUES
    (1, 2),
    (2, 2),
    (2, 1),
    (3, 3);
