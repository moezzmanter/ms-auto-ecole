-- Migration V2 : Données initiales de démonstration
INSERT INTO vehicule_ecole (matricule, marque, modele, boite_vitesse) VALUES
    ('210 TU 4512', 'Peugeot', '208', 'MANUELLE'),
    ('225 TU 7890', 'Renault', 'Clio 5', 'AUTOMATIQUE'),
    ('198 TU 1234', 'Volkswagen', 'Polo', 'MANUELLE');

INSERT INTO moniteur (nom, prenom, telephone, email, specialite, vehicule_id) VALUES
    ('Mansouri', 'Karim', '22111333', 'karim.mansouri@autoecole.tn', 'CONDUITE', 1),
    ('Gharbi', 'Nadia', '24555666', 'nadia.gharbi@autoecole.tn', 'CODE', NULL),
    ('Jebali', 'Walid', '29777888', 'walid.jebali@autoecole.tn', 'CONDUITE', 2);
